export interface ReservationRule {
  id: number
  name: string
  equipmentId?: number
  labId?: number
  targetRole: 'all' | 'teacher' | 'student'
  maxDuration: number
  maxAdvanceDays: number
  minCancelHours: number
  maxActiveReservations: number
  priority: number
  minCreditScore: number
  enabled: boolean
  createdAt: string
}

export interface RuleCreateParams {
  name: string
  equipmentId?: number
  labId?: number
  targetRole: 'all' | 'teacher' | 'student'
  maxDuration: number
  maxAdvanceDays: number
  minCancelHours: number
  maxActiveReservations: number
  priority: number
  minCreditScore: number
}
