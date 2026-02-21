import client from '../client'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { UserInfo, CreditRecord } from '../types/user'

export function getUserList(params: PageParams & { keyword?: string; role?: string }) {
  return client.get<PageResponse<UserInfo>>('/users', { params })
}

export function getUser(id: number) {
  return client.get<ApiResponse<UserInfo>>(`/users/${id}`)
}

export function updateUser(id: number, params: Partial<UserInfo>) {
  return client.put<ApiResponse<UserInfo>>(`/users/${id}`, params)
}

export function updateProfile(params: { realName?: string; email?: string; phone?: string }) {
  return client.put<ApiResponse<UserInfo>>('/users/profile', params)
}

export function changePassword(params: { oldPassword: string; newPassword: string }) {
  return client.put<ApiResponse<void>>('/users/password', params)
}

export function getCreditRecords(userId: number, params: PageParams) {
  return client.get<PageResponse<CreditRecord>>(`/users/${userId}/credits`, { params })
}

export function adjustCredit(userId: number, params: { change: number; reason: string }) {
  return client.post<ApiResponse<void>>(`/users/${userId}/credits`, params)
}
