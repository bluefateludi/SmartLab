<script setup lang="ts">
import { computed } from 'vue'
import { NCard, NTag, NButton, NIcon } from 'naive-ui'
import { CalendarOutline, TimeOutline, CloseCircleOutline, EyeOutline } from '@vicons/ionicons5'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'

const props = defineProps<{
  reservation: Reservation
}>()

const emit = defineEmits<{
  cancel: [id: number]
  detail: [id: number]
}>()

const statusTagType: Record<ReservationStatus, 'default' | 'info' | 'success' | 'warning' | 'error'> = {
  pending: 'warning',
  approved: 'success',
  rejected: 'error',
  cancelled: 'default',
  completed: 'info',
  'in-use': 'success',
}

const statusLabel: Record<ReservationStatus, string> = {
  pending: '待审核',
  approved: '已通过',
  rejected: '已拒绝',
  cancelled: '已取消',
  completed: '已完成',
  'in-use': '使用中',
}

const canCancel = computed(() => ['pending', 'approved'].includes(props.reservation.status))
</script>

<template>
  <NCard hoverable size="small" class="transition-all hover:shadow-xl hover:shadow-green-300/50 rounded-2xl">
    <div class="space-y-3">
      <div class="flex items-start justify-between">
        <h4 class="font-semibold text-gray-900 truncate">{{ reservation.equipmentName }}</h4>
        <NTag :type="statusTagType[reservation.status]" size="small" round :bordered="false">
          {{ statusLabel[reservation.status] }}
        </NTag>
      </div>

      <div class="space-y-1 text-sm text-gray-500">
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><CalendarOutline /></NIcon>
          {{ reservation.date }}
        </div>
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><TimeOutline /></NIcon>
          {{ reservation.startTime }} - {{ reservation.endTime }}
        </div>
      </div>

      <p class="text-xs text-gray-400 truncate">{{ reservation.purpose }}</p>

      <div class="flex gap-2 pt-1">
        <NButton size="tiny" @click="emit('detail', reservation.id)">
          <template #icon><NIcon><EyeOutline /></NIcon></template>
          详情
        </NButton>
        <NButton v-if="canCancel" size="tiny" type="error" ghost @click="emit('cancel', reservation.id)">
          <template #icon><NIcon><CloseCircleOutline /></NIcon></template>
          取消
        </NButton>
      </div>
    </div>
  </NCard>
</template>
