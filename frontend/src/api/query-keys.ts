export const reviewKeys = {
  root: ['reviews'] as const,
}

export const reservationKeys = {
  root: ['reservations'] as const,
}

export const orderKeys = {
  root: ['order'] as const,
}

export const dashboardKeys = {
  root: ['dashboard'] as const,
}

export const notificationKeys = {
  root: (userId: number | null) => ['notifications', userId] as const,
  list: (userId: number | null) => [...notificationKeys.root(userId), 'list'] as const,
  unreadCount: (userId: number | null) =>
    [...notificationKeys.root(userId), 'unreadCount'] as const,
  page: (userId: number | null, params: Record<string, unknown>) =>
    [...notificationKeys.root(userId), 'page', params] as const,
  subscriptions: (userId: number | null) =>
    [...notificationKeys.root(userId), 'subscriptions'] as const,
}
