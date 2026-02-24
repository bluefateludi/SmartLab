<script setup lang="ts">
import { RESERVATION_CONFLICT_ALERT_TEXT } from '@/constants/reservation'

export interface ConflictInfo {
  equipmentName: string
  date: string
  startTime: string
  endTime: string
  userName: string
}

defineProps<{
  conflicts: ConflictInfo[]
}>()
</script>

<template>
  <div v-if="conflicts.length > 0" class="mb-4 bg-[#ffbe0b] border-4 border-nb rounded-none nb-shadow-6 p-4">
    <div class="flex items-center gap-2 mb-2">
      <span class="text-2xl">&#9888;</span>
      <h3 class="font-black uppercase font-mono text-black text-lg">{{ RESERVATION_CONFLICT_ALERT_TEXT.title }}</h3>
    </div>
    <ul class="list-none pl-0 font-mono font-black text-nb text-sm space-y-2">
      <li v-for="(c, i) in conflicts" :key="i" class="border-4 border-nb bg-surface px-3 py-2 rounded-none nb-shadow-3">
        {{
          `${c.equipmentName} - ${c.date} ${c.startTime}~${c.endTime} (${c.userName} ${RESERVATION_CONFLICT_ALERT_TEXT.reservedText})`
        }}
      </li>
    </ul>
  </div>
</template>
