import client from '../client'
import type { ApiResponse, PageResponse } from '../types/common'
import type { Equipment, EquipmentCreateParams, EquipmentQuery } from '../types/equipment'

export function getEquipmentList(params: EquipmentQuery) {
  return client.get<PageResponse<Equipment>>('/equipment', { params })
}

export function getEquipmentDetail(id: number) {
  return client.get<ApiResponse<Equipment>>(`/equipment/${id}`)
}

export function createEquipment(params: EquipmentCreateParams) {
  return client.post<ApiResponse<Equipment>>('/equipment', params)
}

export function updateEquipment(id: number, params: Partial<EquipmentCreateParams>) {
  return client.put<ApiResponse<Equipment>>(`/equipment/${id}`, params)
}

export function deleteEquipment(id: number) {
  return client.delete<ApiResponse<void>>(`/equipment/${id}`)
}

export function uploadEquipmentImage(id: number, file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return client.post<ApiResponse<{ url: string }>>(`/equipment/${id}/image`, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
