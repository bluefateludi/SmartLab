export interface Lab {
  id: number
  name: string
  location: string
  building: string
  floor: number
  roomNumber: string
  manager: string
  managerId: number
  capacity: number
  openTime: string
  closeTime: string
  description?: string
  image?: string
  status: 'open' | 'closed' | 'maintenance'
  equipmentCount: number
  createdAt: string
}

export interface LabCreateParams {
  name: string
  location: string
  building: string
  floor: number
  roomNumber: string
  managerId: number
  capacity: number
  openTime: string
  closeTime: string
  description?: string
}
