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
  if (!slot.available) return 'bg-rose-100 text-rose-400 cursor-not-allowed border-rose-200'
  if (isSelected(slot)) return 'bg-green-500 text-white border-green-500 shadow-md shadow-green-200'
  return 'bg-emerald-50 text-emerald-700 border-emerald-200 hover:bg-emerald-100 cursor-pointer'
}
</script>

<template>
  <div class="space-y-2">
    <div class="flex items-center gap-4 text-xs text-gray-500 mb-3">
      <span class="flex items-center gap-1">
        <span class="w-3 h-3 rounded bg-emerald-50 border border-emerald-200" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.available }}
      </span>
      <span class="flex items-center gap-1">
        <span class="w-3 h-3 rounded bg-green-500" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.selected }}
      </span>
      <span class="flex items-center gap-1">
        <span class="w-3 h-3 rounded bg-rose-100 border border-rose-200" />
        {{ RESERVATION_SLOT_LEGEND_TEXT.occupied }}
      </span>
    </div>
    <div class="grid grid-cols-4 sm:grid-cols-7 gap-2">
      <button
        v-for="slot in slots"
        :key="slotKey(slot)"
        :data-testid="`slot-${slot.startTime}-${slot.endTime}`"
        class="rounded-xl border px-2 py-3 text-center text-xs font-medium transition-all"
        :class="slotClass(slot)"
        :disabled="!slot.available"
        @click="toggleSlot(slot)"
      >
        <div>{{ slot.startTime }}</div>
        <div class="text-[10px] opacity-70">{{ slot.endTime }}</div>
      </button>
    </div>
  </div>
</template>
