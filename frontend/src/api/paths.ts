export const AUTH_API_PATHS = {
  login: '/auth/login',
  register: '/auth/register',
  refresh: '/auth/refresh',
  me: '/auth/me',
  logout: '/auth/logout',
} as const

export const AUTH_NON_REFRESH_PATHS = [
  AUTH_API_PATHS.login,
  AUTH_API_PATHS.register,
  AUTH_API_PATHS.refresh,
  AUTH_API_PATHS.logout,
] as const

export const USER_API_PATHS = {
  list: '/users',
  detail: (id: number) => `/users/${id}`,
  profile: '/users/profile',
  password: '/users/password',
  adminPassword: (id: number) => `/users/${id}/password`,
  avatar: '/users/avatar',
  credits: (userId: number) => `/users/${userId}/credits`,
  myStats: '/users/my-stats',
} as const

export const USER_REVIEW_API_PATHS = {
  pending: '/user-reviews/pending',
  submit: '/user-reviews',
} as const

export const LAB_API_PATHS = {
  list: '/labs',
  detail: (id: number) => `/labs/${id}`,
} as const

export const EQUIPMENT_API_PATHS = {
  list: '/equipment',
  detail: (id: number) => `/equipment/${id}`,
  image: (id: number) => `/equipment/${id}/image`,
} as const

export const RESERVATION_API_PATHS = {
  list: '/reservations',
  detail: (id: number) => `/reservations/${id}`,
  cancel: (id: number) => `/reservations/${id}/cancel`,
  orderByReservation: (reservationId: number) => `/reservations/${reservationId}/order`,
  equipmentSlots: (equipmentId: number) => `/equipment/${equipmentId}/slots`,
} as const

export const REVIEW_API_PATHS = {
  pending: '/reviews/pending',
  completed: '/reviews/completed',
  submit: '/reviews',
  order: (id: number) => `/orders/${id}`,
} as const

export const RULE_API_PATHS = {
  list: '/rules',
  detail: (id: number) => `/rules/${id}`,
  toggle: (id: number) => `/rules/${id}/toggle`,
} as const

export const USAGE_API_PATHS = {
  list: '/usage',
  action: '/usage/action',
  realtime: '/usage/realtime',
} as const

export const DASHBOARD_API_PATHS = {
  statistics: '/dashboard/statistics',
} as const

export const NOTIFICATION_API_PATHS = {
  list: '/notifications',
  unreadCount: '/notifications/unread-count',
  markRead: (id: number) => `/notifications/${id}/read`,
  markAllRead: '/notifications/read-all',
  subscriptions: '/notification-subscriptions',
  stream: '/notifications/stream',
} as const
