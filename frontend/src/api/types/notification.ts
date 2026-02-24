export interface Notification {
  id: number
  title: string
  content: string
  type: 'reservation' | 'review' | 'system' | 'usage'
  read: boolean
  reservationId: number | null
  createdAt: string
}
