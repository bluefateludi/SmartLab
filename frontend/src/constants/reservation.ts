import type { ReservationStatus } from '@/api/types/reservation'

export const RESERVATION_STATUS_LABELS: Record<ReservationStatus, string> = {
  pending: '待审核',
  approved: '已通过',
  rejected: '已拒绝',
  cancelled: '已取消',
  completed: '已完成',
  'in-use': '使用中',
}

export const RESERVATION_SLOT_LEGEND_TEXT = {
  available: '可预约',
  selected: '已选择',
  occupied: '已占用',
} as const

export const RESERVATION_CARD_TEXT = {
  detail: '详情',
  cancel: '取消',
} as const

export const RESERVATION_COMPOSABLE_TEXT = {
  submitSuccess: '预约提交成功，请等待审核',
  submitFailed: '预约失败',
} as const

export const RESERVATION_CALENDAR_TEXT = {
  selectTimeSlotWarning: '请选择预约时段',
  selectContinuousSlotError: '请选择连续的预约时段',
  back: '返回',
  loadFailedTitle: '加载失败',
  loadFailedDescription: '无法获取预约信息，请稍后重试',
  titlePrefix: '预约：',
  selectDateAndSlotTitle: '选择预约日期与时段',
  continuousSlotHint: '请仅选择连续时段，避免跨空档提交。',
  selectedSlotLabel: '已选时段',
  nextStepButton: '下一步：填写用途',
} as const

export const RESERVATION_FORM_TEXT = {
  purposeRequired: '请输入使用目的',
  participantsRequired: '请输入参与人数',
  noSelectedPeriod: '未选择，请返回上一步选择时段',
  missingParamsWarning: '缺少必要参数，请从设备预约页面进入',
  back: '返回',
  cardTitle: '提交预约',
  selectedSlotLabel: '已选时段',
  purposeLabel: '使用目的',
  purposePlaceholder: '请描述预约用途',
  participantsLabel: '参与人数',
  remarkLabel: '备注',
  remarkPlaceholder: '可选备注',
  submitButton: '提交预约',
  cancelButton: '取消',
} as const

export const MY_RESERVATIONS_TEXT = {
  cancelSuccess: '预约已取消',
  cancelFailed: '取消失败',
  title: '我的预约',
  statusPlaceholder: '全部状态',
  totalPrefix: '共',
  totalSuffix: '条记录',
  loadFailedTitle: '加载失败',
  loadFailedDescription: '无法获取预约列表，请稍后重试',
  emptyText: '暂无预约记录',
  toReservationButton: '去预约设备',
} as const

export const RESERVATION_CONFLICT_ALERT_TEXT = {
  title: '预约时段冲突',
  reservedText: '已预约',
} as const
