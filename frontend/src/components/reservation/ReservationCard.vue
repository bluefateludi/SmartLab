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
  pending: 'bg-[#ffbe0b] text-black border-4 border-black',
  approved: 'bg-[#06d6a0] text-black border-4 border-black',
  rejected: 'bg-[#ff006e] text-white border-4 border-black',
  cancelled: 'bg-white text-black border-4 border-black',
  completed: 'bg-[#00b4d8] text-white border-4 border-black',
  'in-use': 'bg-[#8338ec] text-white border-4 border-black',
}

const canCancel = computed(() => ['pending', 'approved'].includes(props.reservation.status))
</script>

<template>
  <div class="border-4 border-black bg-white rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all p-4">
    <div class="space-y-3">
      <div class="flex items-start justify-between gap-2">
        <h4 class="font-black font-mono text-black truncate uppercase">{{ reservation.equipmentName }}</h4>
        <span class="inline-block px-2 py-1 text-xs font-black font-mono rounded-none whitespace-nowrap" :class="statusTagColors[reservation.status]">
          {{ RESERVATION_STATUS_LABELS[reservation.status] }}
        </span>
      </div>

      <div class="space-y-1 font-mono font-black text-black text-sm">
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><CalendarOutline /></NIcon>
          {{ reservation.date }}
        </div>
        <div class="flex items-center gap-1.5">
          <NIcon size="14"><TimeOutline /></NIcon>
          {{ reservation.startTime }} - {{ reservation.endTime }}
        </div>
      </div>

      <p class="text-xs font-mono text-black truncate border-t-4 border-black pt-2">{{ reservation.purpose }}</p>

      <div class="flex gap-2 pt-1">
        <button
          class="inline-flex items-center gap-1 border-4 border-black bg-[#00b4d8] text-white px-3 py-1 text-xs font-black uppercase font-mono rounded-none shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click="emit('detail', reservation.id)"
        >
          <NIcon size="14"><EyeOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.detail }}
        </button>
        <button
          v-if="canCancel"
          class="inline-flex items-center gap-1 border-4 border-black bg-[#ff006e] text-white px-3 py-1 text-xs font-black uppercase font-mono rounded-none shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click="emit('cancel', reservation.id)"
        >
          <NIcon size="14"><CloseCircleOutline /></NIcon>
          {{ RESERVATION_CARD_TEXT.cancel }}
        </button>
      </div>
    </div>
  </div>
</template>
