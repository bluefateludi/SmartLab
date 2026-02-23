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
  <div v-if="conflicts.length > 0" class="mb-4 bg-[#ffbe0b] border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] p-4">
    <div class="flex items-center gap-2 mb-2">
      <span class="text-2xl">&#9888;</span>
      <h3 class="font-black uppercase font-mono text-black text-lg">{{ RESERVATION_CONFLICT_ALERT_TEXT.title }}</h3>
    </div>
    <ul class="list-none pl-0 font-mono font-black text-black text-sm space-y-2">
      <li v-for="(c, i) in conflicts" :key="i" class="border-4 border-black bg-white px-3 py-2 rounded-none shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]">
        {{
          `${c.equipmentName} - ${c.date} ${c.startTime}~${c.endTime} (${c.userName} ${RESERVATION_CONFLICT_ALERT_TEXT.reservedText})`
        }}
      </li>
    </ul>
  </div>
</template>
