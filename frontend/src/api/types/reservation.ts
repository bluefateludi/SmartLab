export type ReservationStatus = 'pending' | 'approved' | 'rejected' | 'cancelled' | 'completed' | 'in-use'

export interface Reservation {
  id: number
  userId: number
  userName: string
  equipmentId: number
  equipmentName: string
  labName: string
  date: string
  startTime: string
  endTime: string
  purpose: string
  participants: number
  remark?: string
  status: ReservationStatus
  reviewerId?: number
  reviewerName?: string
  reviewComment?: string
  createdAt: string
  updatedAt: string
}

export interface ReservationCreateParams {
  equipmentId: number
  date: string
  startTime: string
  endTime: string
  purpose: string
  participants: number
  remark?: string
}

export interface ReservationQuery {
  equipmentId?: number
  userId?: number
  status?: ReservationStatus
  dateFrom?: string
  dateTo?: string
  page: number
  size: number
}

export interface TimeSlot {
  startTime: string
  endTime: string
  available: boolean
  reservationId?: number
}
