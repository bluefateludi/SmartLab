import client from '../client'
import type { ApiResponse } from '../types/common'
import type { LoginParams, LoginResult, RegisterParams, UserInfo } from '../types/user'

export function login(params: LoginParams) {
  return client.post<ApiResponse<LoginResult>>('/auth/login', params)
}

export function register(params: RegisterParams) {
  return client.post<ApiResponse<void>>('/auth/register', params)
}

export function refreshToken(token: string) {
  return client.post<ApiResponse<{ accessToken: string }>>('/auth/refresh', { refreshToken: token })
}

export function getCurrentUser() {
  return client.get<ApiResponse<UserInfo>>('/auth/me')
}

export function logout() {
  return client.post<ApiResponse<void>>('/auth/logout')
}
