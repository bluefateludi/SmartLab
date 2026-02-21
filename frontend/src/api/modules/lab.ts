import client from '../client'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { Lab, LabCreateParams } from '../types/lab'

export function getLabList(params: PageParams) {
  return client.get<PageResponse<Lab>>('/labs', { params })
}

export function getLabDetail(id: number) {
  return client.get<ApiResponse<Lab>>(`/labs/${id}`)
}

export function createLab(params: LabCreateParams) {
  return client.post<ApiResponse<Lab>>('/labs', params)
}

export function updateLab(id: number, params: Partial<LabCreateParams>) {
  return client.put<ApiResponse<Lab>>(`/labs/${id}`, params)
}

export function deleteLab(id: number) {
  return client.delete<ApiResponse<void>>(`/labs/${id}`)
}
