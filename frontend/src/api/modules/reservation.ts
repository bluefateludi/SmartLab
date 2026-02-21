import client from '../client'
import type { ApiResponse, PageResponse } from '../types/common'
import type {
  Reservation,
  ReservationCreateParams,
  ReservationQuery,
  TimeSlot,
} from '../types/reservation'

export function getReservationList(params: ReservationQuery) {
  return client.get<PageResponse<Reservation>>('/reservations', { params })
}

export function getReservation(id: number) {
  return client.get<ApiResponse<Reservation>>(`/reservations/${id}`)
}

export function createReservation(params: ReservationCreateParams) {
  return client.post<ApiResponse<Reservation>>('/reservations', params)
}

export function updateReservation(id: number, params: Partial<ReservationCreateParams>) {
  return client.put<ApiResponse<Reservation>>(`/reservations/${id}`, params)
}

export function cancelReservation(id: number) {
  return client.post<ApiResponse<void>>(`/reservations/${id}/cancel`)
}

export function getTimeSlots(equipmentId: number, date: string) {
  return client.get<ApiResponse<TimeSlot[]>>(`/equipment/${equipmentId}/slots`, {
    params: { date },
  })
}
