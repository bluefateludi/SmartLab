<script setup lang="ts">
import { NAlert } from 'naive-ui'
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
  <NAlert v-if="conflicts.length > 0" type="warning" :title="RESERVATION_CONFLICT_ALERT_TEXT.title" class="mb-4">
    <ul class="list-disc pl-4 text-sm space-y-1">
      <li v-for="(c, i) in conflicts" :key="i">
        {{
          `${c.equipmentName} - ${c.date} ${c.startTime}~${c.endTime}（${c.userName} ${RESERVATION_CONFLICT_ALERT_TEXT.reservedText}）`
        }}
      </li>
    </ul>
  </NAlert>
</template>
