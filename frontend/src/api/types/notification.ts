export interface Notification {
  id: number
  title: string
  content: string
  type: 'reservation' | 'review' | 'system'
  read: boolean
  reservationId: number | null
  createdAt: string
}
