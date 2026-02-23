<script setup lang="ts">
import type { TimeSlot } from '@/api/types/reservation'
import { RESERVATION_SLOT_LEGEND_TEXT } from '@/constants/reservation'

const props = defineProps<{
  slots: TimeSlot[]
  selectedSlots: string[]
}>()

const emit = defineEmits<{
  'update:selectedSlots': [value: string[]]
}>()

function slotKey(slot: TimeSlot) {
  return `${slot.startTime}-${slot.endTime}`
}

function isSelected(slot: TimeSlot) {
  return props.selectedSlots.includes(slotKey(slot))
}

function toggleSlot(slot: TimeSlot) {
  if (!slot.available) return
  const key = slotKey(slot)
  const current = [...props.selectedSlots]
  const idx = current.indexOf(key)
  if (idx >= 0) {
    current.splice(idx, 1)
  } else {
    current.push(key)
  }
  emit('update:selectedSlots', current)
}

function slotClass(slot: TimeSlot) {
  if (!slot.available) return 'bg-black text-white cursor-not-allowed border-4 border-black'
  if (isSelected(slot)) return 'bg-[#00b4d8] text-white border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
  return 'bg-white text-black border-4 border-black hover:bg-[#ffbe0b] cursor-pointer shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all'
}
</script>

<template>
  <div class="space-y-2">
    <div class="flex items-center gap-4 font-mono font-black text-black text-xs mb-3">
      <span class="flex items-center gap-1">
        <span class="w-4 h-4 rounded-none bg-white border-4 border-black" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.available }}
      </span>
      <span class="flex items-center gap-1">
        <span class="w-4 h-4 rounded-none bg-[#00b4d8] border-4 border-black" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.selected }}
      </span>
      <span class="flex items-center gap-1">
        <span class="w-4 h-4 rounded-none bg-black border-4 border-black" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.occupied }}
      </span>
    </div>
    <div class="grid grid-cols-4 sm:grid-cols-7 gap-3">
      <button
        v-for="slot in slots"
        :key="slotKey(slot)"
        :data-testid="`slot-${slot.startTime}-${slot.endTime}`"
        class="rounded-none px-2 py-3 text-center text-xs font-black font-mono"
        :class="slotClass(slot)"
        :disabled="!slot.available"
        @click="toggleSlot(slot)"
      >
        <div>{{ slot.startTime }}</div>
        <div class="text-[10px] opacity-80">{{ slot.endTime }}</div>
      </button>
    </div>
  </div>
</template>
