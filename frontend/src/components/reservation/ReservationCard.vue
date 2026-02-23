<script setup lang="ts">
import { computed } from 'vue'
import { NCard, NTag, NButton, NIcon } from 'naive-ui'
import { CalendarOutline, TimeOutline, CloseCircleOutline, EyeOutline } from '@vicons/ionicons5'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import { RESERVATION_CARD_TEXT, RESERVATION_STATUS_LABELS } from '@/constants/reservation'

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

const canCancel = computed(() => ['pending', 'approved'].includes(props.reservation.status))
</script>

<template>
  <NCard hoverable size="small" class="card-hover-lift rounded-2xl">
    <div class="space-y-3">
      <div class="flex items-start justify-between">
        <h4 class="font-semibold text-gray-900 truncate">{{ reservation.equipmentName }}</h4>
        <NTag :type="statusTagType[reservation.status]" size="small" round :bordered="false">
          {{ RESERVATION_STATUS_LABELS[reservation.status] }}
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
          {{ RESERVATION_CARD_TEXT.detail }}
        </NButton>
        <NButton v-if="canCancel" size="tiny" type="error" ghost @click="emit('cancel', reservation.id)">
          <template #icon><NIcon><CloseCircleOutline /></NIcon></template>
          {{ RESERVATION_CARD_TEXT.cancel }}
        </NButton>
      </div>
    </div>
  </NCard>
</template>
