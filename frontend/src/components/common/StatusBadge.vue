<script setup lang="ts">
import { computed } from 'vue'
import { NTag } from 'naive-ui'

type EquipmentStatus = 'available' | 'in-use' | 'maintenance' | 'scrapped'

const props = defineProps<{
  status: EquipmentStatus
}>()

const statusMap: Record<EquipmentStatus, { type: 'success' | 'error' | 'warning' | 'default'; text: string; dotClass: string; pulse: boolean }> = {
  'available': { type: 'success', text: '空闲可用', dotClass: 'bg-emerald-500', pulse: true },
  'in-use': { type: 'error', text: '使用中', dotClass: 'bg-rose-500', pulse: false },
  'maintenance': { type: 'warning', text: '维护中', dotClass: 'bg-amber-500', pulse: false },
  'scrapped': { type: 'default', text: '已报废', dotClass: 'bg-gray-400', pulse: false },
}

const config = computed(() => statusMap[props.status] ?? statusMap.scrapped)
</script>

<template>
  <NTag :type="config.type" round :bordered="false" size="small">
    <template #icon>
      <span class="relative flex h-2 w-2 mr-1">
        <span
          v-if="config.pulse"
          class="animate-ping absolute inline-flex h-full w-full rounded-full opacity-75"
          :class="config.dotClass"
        />
        <span
          class="relative inline-flex rounded-full h-2 w-2"
          :class="config.dotClass"
        />
      </span>
    </template>
    {{ config.text }}
  </NTag>
</template>
