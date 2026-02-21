import client from '../client'
import type { ApiResponse, PageParams, PageResponse } from '../types/common'
import type { ReviewParams, Order } from '../types/review'
import type { Reservation } from '../types/reservation'

export function getPendingReviews(params: PageParams) {
  return client.get<PageResponse<Reservation>>('/reviews/pending', { params })
}

export function getReviewedList(params: PageParams) {
  return client.get<PageResponse<Reservation>>('/reviews/completed', { params })
}

export function submitReview(params: ReviewParams) {
  return client.post<ApiResponse<void>>('/reviews', params)
}

export function getOrder(id: number) {
  return client.get<ApiResponse<Order>>(`/orders/${id}`)
}

export function getOrderByReservation(reservationId: number) {
  return client.get<ApiResponse<Order>>(`/reservations/${reservationId}/order`)
}
