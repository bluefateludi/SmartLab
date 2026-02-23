import client from '../client'
import { RESERVATION_API_PATHS } from '../paths'
import type { ApiResponse, PageResponse } from '../types/common'
import type {
  Reservation,
  ReservationCreateParams,
  ReservationQuery,
  TimeSlot,
} from '../types/reservation'

export function getReservationList(params: ReservationQuery) {
  return client.get<PageResponse<Reservation>>(RESERVATION_API_PATHS.list, { params })
}

export function getReservation(id: number) {
  return client.get<ApiResponse<Reservation>>(RESERVATION_API_PATHS.detail(id))
}

export function createReservation(params: ReservationCreateParams) {
  return client.post<ApiResponse<Reservation>>(RESERVATION_API_PATHS.list, params)
}

export function updateReservation(id: number, params: Partial<ReservationCreateParams>) {
  return client.put<ApiResponse<Reservation>>(RESERVATION_API_PATHS.detail(id), params)
}

export function cancelReservation(id: number) {
  return client.post<ApiResponse<void>>(RESERVATION_API_PATHS.cancel(id))
}

export function getTimeSlots(equipmentId: number, date: string) {
  return client.get<ApiResponse<TimeSlot[]>>(RESERVATION_API_PATHS.equipmentSlots(equipmentId), {
    params: { date },
  })
}
