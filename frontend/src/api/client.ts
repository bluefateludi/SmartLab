import axios, { AxiosError, type AxiosInstance, type InternalAxiosRequestConfig } from 'axios'
import type { ApiResponse } from './types/common'
import { getErrorMessage } from '@/utils/error-codes'
import { useAuthStore } from '@/stores/auth'

interface RetryableRequestConfig extends InternalAxiosRequestConfig {
  _retried?: boolean
  _skipRefresh?: boolean
}

const AUTH_PATHS = ['/auth/login', '/auth/register', '/auth/refresh', '/auth/logout']

const client: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

let refreshPromise: Promise<string> | null = null

function getFreshAccessToken(): Promise<string> {
  if (!refreshPromise) {
    const authStore = useAuthStore()
    refreshPromise = authStore.refreshAccessToken().finally(() => {
      refreshPromise = null
    })
  }
  return refreshPromise
}

client.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const req = config as RetryableRequestConfig
  req._skipRefresh = AUTH_PATHS.some((p) => req.url?.includes(p))
  const authStore = useAuthStore()
  if (authStore.accessToken) {
    req.headers.Authorization = `Bearer ${authStore.accessToken}`
  }
  return req
})

client.interceptors.response.use(
  (response) => {
    const data = response.data as ApiResponse
    if (data.code !== undefined && data.code !== 0 && data.code !== 200) {
      return Promise.reject(new Error(data.message || getErrorMessage(data.code)))
    }
    return response
  },
  async (error: AxiosError<ApiResponse>) => {
    const originalRequest = error.config as RetryableRequestConfig | undefined
    const shouldRefresh =
      error.response?.status === 401 &&
      originalRequest &&
      !originalRequest._retried &&
      !originalRequest._skipRefresh

    if (shouldRefresh && originalRequest) {
      originalRequest._retried = true

      try {
        const newToken = await getFreshAccessToken()
        originalRequest.headers.Authorization = `Bearer ${newToken}`
        return client(originalRequest)
      } catch (refreshError) {
        const authStore = useAuthStore()
        authStore.logout({ redirect: true })
        return Promise.reject(refreshError)
      }
    }
    return Promise.reject(error)
  },
)

export default client
