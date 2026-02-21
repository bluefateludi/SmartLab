import client from '../client'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { UsageRecord, UsageActionParams, EquipmentRealtimeStatus } from '../types/usage'

export function getUsageRecords(params: PageParams & { equipmentId?: number }) {
  return client.get<PageResponse<UsageRecord>>('/usage', { params })
}

export function submitUsageAction(params: UsageActionParams) {
  return client.post<ApiResponse<void>>('/usage/action', params)
}

export function getRealtimeStatus(labId?: number) {
  return client.get<ApiResponse<EquipmentRealtimeStatus[]>>('/usage/realtime', {
    params: { labId },
  })
}
