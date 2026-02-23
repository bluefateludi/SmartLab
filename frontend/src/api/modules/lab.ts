import client from '../client'
import { LAB_API_PATHS } from '../paths'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { Lab, LabCreateParams } from '../types/lab'

export function getLabList(params: PageParams) {
  return client.get<PageResponse<Lab>>(LAB_API_PATHS.list, { params })
}

export function getLabDetail(id: number) {
  return client.get<ApiResponse<Lab>>(LAB_API_PATHS.detail(id))
}

export function createLab(params: LabCreateParams) {
  return client.post<ApiResponse<Lab>>(LAB_API_PATHS.list, params)
}

export function updateLab(id: number, params: Partial<LabCreateParams>) {
  return client.put<ApiResponse<Lab>>(LAB_API_PATHS.detail(id), params)
}

export function deleteLab(id: number) {
  return client.delete<ApiResponse<void>>(LAB_API_PATHS.detail(id))
}
