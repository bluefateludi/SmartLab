<script setup lang="ts">
import { computed } from 'vue'
import { NIcon } from 'naive-ui'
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

const statusTagColors: Record<ReservationStatus, string> = {
  pending: 'bg-[#ffbe0b] text-black border-4 border-nb',
  approved: 'bg-[#06d6a0] text-black border-4 border-nb',
  rejected: 'bg-[#ff006e] text-white border-4 border-nb',
  cancelled: 'bg-surface text-nb border-4 border-nb',
  completed: 'bg-[#00b4d8] text-white border-4 border-nb',
  'in-use': 'bg-[#8338ec] text-white border-4 border-nb',
}

const canCancel = computed(() => ['pending', 'approved'].includes(props.reservation.status))
</script>

<template>
  <div class="border-4 border-nb bg-surface rounded-none nb-shadow-6 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all p-4">
    <div class="space-y-3">
      <div class="flex items-start justify-between gap-2">
        <h4 class="font-black font-mono text-nb truncate uppercase">{{ reservation.equipmentName }}</h4>
        <span class="inline-block px-2 py-1 text-xs font-black font-mono rounded-none whitespace-nowrap" :class="statusTagColors[reservation.status]">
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

      <p class="text-xs font-mono text-nb truncate border-t-4 border-nb pt-2">{{ reservation.purpose }}</p>

      <div class="flex gap-2 pt-1">
        <button
          class="inline-flex items-center gap-1 border-4 border-nb bg-[#00b4d8] text-white px-3 py-1 text-xs font-black uppercase font-mono rounded-none nb-shadow-3 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click="emit('detail', reservation.id)"
        >
          <NIcon size="14"><EyeOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.detail }}
        </button>
        <button
          v-if="canCancel"
          class="inline-flex items-center gap-1 border-4 border-nb bg-[#ff006e] text-white px-3 py-1 text-xs font-black uppercase font-mono rounded-none nb-shadow-3 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click="emit('cancel', reservation.id)"
        >
          <NIcon size="14"><CloseCircleOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.cancel }}
        </button>
      </div>
    </div>
  </div>
</template>
