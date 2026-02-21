<script setup lang="ts">
import { NAlert } from 'naive-ui'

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
  <NAlert v-if="conflicts.length > 0" type="warning" title="预约时段冲突" class="mb-4">
    <ul class="list-disc pl-4 text-sm space-y-1">
      <li v-for="(c, i) in conflicts" :key="i">
        {{ c.equipmentName }} - {{ c.date }} {{ c.startTime }}~{{ c.endTime }}（{{ c.userName }} 已预约）
      </li>
    </ul>
  </NAlert>
</template>
