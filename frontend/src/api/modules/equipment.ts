import client from '../client'
import { EQUIPMENT_API_PATHS } from '../paths'
import type { ApiResponse, PageResponse } from '../types/common'
import type { Equipment, EquipmentCreateParams, EquipmentQuery } from '../types/equipment'

export function getEquipmentList(params: EquipmentQuery) {
  return client.get<PageResponse<Equipment>>(EQUIPMENT_API_PATHS.list, { params })
}

export function getEquipmentDetail(id: number) {
  return client.get<ApiResponse<Equipment>>(EQUIPMENT_API_PATHS.detail(id))
}

export function createEquipment(params: EquipmentCreateParams) {
  return client.post<ApiResponse<Equipment>>(EQUIPMENT_API_PATHS.list, params)
}

export function updateEquipment(id: number, params: Partial<EquipmentCreateParams>) {
  return client.put<ApiResponse<Equipment>>(EQUIPMENT_API_PATHS.detail(id), params)
}

export function deleteEquipment(id: number) {
  return client.delete<ApiResponse<void>>(EQUIPMENT_API_PATHS.detail(id))
}

export function uploadEquipmentImage(id: number, file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return client.post<ApiResponse<{ url: string }>>(EQUIPMENT_API_PATHS.image(id), formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
