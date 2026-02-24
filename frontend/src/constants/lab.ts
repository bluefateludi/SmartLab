export const LAB_STATUS_FILTERS = [
  { label: '全部', value: null },
  { label: '开放中', value: 'open' },
  { label: '已关闭', value: 'closed' },
  { label: '维护中', value: 'maintenance' },
] as const

export const LAB_STATUS_BADGE: Record<string, { text: string; cls: string; dot: string }> = {
  open: { text: '开放中', cls: 'bg-[#06d6a0] text-black border-2 border-nb font-black', dot: 'bg-[var(--nb-border)]' },
  closed: { text: '已关闭', cls: 'bg-[#ff006e] text-white border-2 border-nb font-black', dot: 'bg-white' },
  maintenance: { text: '维护中', cls: 'bg-[#ffbe0b] text-black border-2 border-nb font-black', dot: 'bg-[var(--nb-border)]' },
}

export const LAB_MESSAGE = {
  updateSuccess: '更新成功',
  createSuccess: '创建成功',
  operationFailed: '操作失败，请重试',
} as const

export const LAB_FORM_RULES_MESSAGE = {
  nameRequired: '请输入实验室名称',
  buildingRequired: '请输入楼栋',
  roomNumberRequired: '请输入房间号',
  capacityRequired: '请输入容纳人数',
  openTimeRequired: '请输入开放时间',
  closeTimeRequired: '请输入关闭时间',
} as const
