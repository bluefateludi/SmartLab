import type { Notification } from '@/api/types/notification'

export type NotificationType = Notification['type']

export const NOTIFICATION_TYPE_LABELS: Record<NotificationType, string> = {
  reservation: '预约',
  review: '审核',
  system: '系统',
  usage: '设备',
} as const

export const NOTIFICATION_TYPE_OPTIONS: { label: string; value: NotificationType }[] = [
  { label: '预约通知', value: 'reservation' },
  { label: '审核通知', value: 'review' },
  { label: '系统通知', value: 'system' },
  { label: '设备通知', value: 'usage' },
]

export const NOTIFICATION_TYPE_COLORS: Record<NotificationType, { bg: string; text: string }> = {
  reservation: { bg: 'bg-[#00b4d8]', text: 'text-black' },
  review: { bg: 'bg-[#06d6a0]', text: 'text-black' },
  system: { bg: 'bg-[#8338ec]', text: 'text-white' },
  usage: { bg: 'bg-[#ffbe0b]', text: 'text-black' },
}

export const NOTIFICATION_TEXT = {
  title: '消息通知',
  subtitle: '查看系统推送的预约、审核、设备和系统通知',
  filter: {
    allTypes: '全部类型',
    allStatus: '全部',
    unread: '未读',
    read: '已读',
  },
  summary: {
    totalPrefix: '共',
    totalSuffix: '条通知',
  },
  actions: {
    markAllRead: '全部已读',
    markRead: '标记已读',
  },
  empty: {
    title: '暂无通知',
    description: '没有找到符合条件的通知',
    allRead: '所有消息都已读',
  },
  result: {
    loadFailedTitle: '加载失败',
    loadFailedDescription: '无法获取通知列表，请稍后重试',
  },
  bell: {
    title: '消息通知',
    markAllRead: '全部已读',
    empty: '暂无新消息',
    viewAll: '全部通知',
  },
} as const
