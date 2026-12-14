<script setup lang="ts">
import { computed } from 'vue'
import { NIcon } from 'naive-ui'
import { CalendarOutline, TimeOutline, CloseCircleOutline, EyeOutline } from '@vicons/ionicons5'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import { RESERVATION_CARD_TEXT, RESERVATION_STATUS_LABELS } from '@/constants/reservation'

const props = defineProps<{
  reservation: Reservation
  hideCancel?: boolean
}>()

const emit = defineEmits<{
  cancel: [id: number]
  detail: [id: number]
}>()

const statusTagColors: Record<ReservationStatus, string> = {
  pending: 'bg-[#ffbe0b] text-black',
  approved: 'bg-[#06d6a0] text-black',
  rejected: 'bg-[#ff006e] text-white',
  cancelled: 'bg-surface text-nb',
  completed: 'bg-[#00b4d8] text-white',
  'in-use': 'bg-[#8338ec] text-white',
}

const canCancel = computed(() => ['pending', 'approved'].includes(props.reservation.status))
</script>

<template>
  <div class="border border-nb bg-surface rounded-xl p-5">
    <div class="space-y-3">
      <div class="flex items-start justify-between gap-2">
        <h4 class="font-black font-mono text-nb truncate uppercase">{{ reservation.equipmentName }}</h4>
        <span class="inline-block px-2 py-1 text-xs font-black font-mono rounded-md whitespace-nowrap" :class="statusTagColors[reservation.status]">
          {{ RESERVATION_STATUS_LABELS[reservation.status] }}
        </span>
      </div>

      <div class="space-y-1 font-mono font-black text-nb text-sm">
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><CalendarOutline /></NIcon>
          {{ reservation.date }}
        </div>
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><TimeOutline /></NIcon>
          {{ reservation.startTime }} - {{ reservation.endTime }}
        </div>
      </div>

      <p class="text-xs font-mono text-nb truncate border-t border-nb pt-2">{{ reservation.purpose }}</p>

      <div class="flex gap-2 pt-1">
        <button
          class="inline-flex items-center gap-1 px-3 py-2 text-xs font-semibold rounded-lg cursor-pointer bg-primary text-white"
          @click="emit('detail', reservation.id)"
        >
          <NIcon size="14"><EyeOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.detail }}
        </button>
        <button
          v-if="canCancel && !hideCancel"
          class="inline-flex items-center gap-1 px-3 py-2 text-xs font-semibold rounded-lg cursor-pointer bg-surface-alt text-nb"
          @click="emit('cancel', reservation.id)"
        >
          <NIcon size="14"><CloseCircleOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.cancel }}
        </button>
      </div>
    </div>
  </div>
</template>
