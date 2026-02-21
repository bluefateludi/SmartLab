export type EquipmentStatus = 'available' | 'in-use' | 'maintenance' | 'scrapped'

export interface Equipment {
  id: number
  name: string
  model: string
  serialNumber: string
  category: string
  labId: number
  labName: string
  status: EquipmentStatus
  description?: string
  image?: string
  manufacturer?: string
  purchaseDate?: string
  value?: number
  manualUrl?: string
  createdAt: string
}

export interface EquipmentCreateParams {
  name: string
  model: string
  serialNumber: string
  category: string
  labId: number
  description?: string
  manufacturer?: string
  purchaseDate?: string
  value?: number
}

export interface EquipmentQuery {
  keyword?: string
  category?: string
  labId?: number
  status?: EquipmentStatus
  page: number
  size: number
}
