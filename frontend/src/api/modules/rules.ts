import client from '../client'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { ReservationRule, RuleCreateParams } from '../types/rules'

export function getRuleList(params: PageParams) {
  return client.get<PageResponse<ReservationRule>>('/rules', { params })
}

export function getRule(id: number) {
  return client.get<ApiResponse<ReservationRule>>(`/rules/${id}`)
}

export function createRule(params: RuleCreateParams) {
  return client.post<ApiResponse<ReservationRule>>('/rules', params)
}

export function updateRule(id: number, params: Partial<RuleCreateParams>) {
  return client.put<ApiResponse<ReservationRule>>(`/rules/${id}`, params)
}

export function deleteRule(id: number) {
  return client.delete<ApiResponse<void>>(`/rules/${id}`)
}

export function toggleRule(id: number, enabled: boolean) {
  return client.patch<ApiResponse<void>>(`/rules/${id}/toggle`, { enabled })
}
