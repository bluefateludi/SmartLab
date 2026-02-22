<script setup lang="ts">
import { computed } from 'vue'
import type { EquipmentRealtimeStatus } from '@/api/types/usage'

const props = defineProps<{
  items: EquipmentRealtimeStatus[]
}>()

const statusConfig: Record<string, { dot: string; bg: string; label: string }> = {
  available: { dot: 'bg-emerald-500', bg: 'bg-emerald-50', label: '空闲' },
  'in-use': { dot: 'bg-rose-500', bg: 'bg-rose-50', label: '使用中' },
  locked: { dot: 'bg-amber-500', bg: 'bg-amber-50', label: '已锁定' },
  maintenance: { dot: 'bg-amber-500', bg: 'bg-amber-50', label: '维护中' },
  scrapped: { dot: 'bg-gray-400', bg: 'bg-gray-50', label: '已报废' },
}

function getConfig(status: string) {
  return statusConfig[status] ?? statusConfig.scrapped
}
</script>

<template>
  <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4">
    <div
      v-for="item in items"
      :key="item.equipmentId"
      class="rounded-2xl border border-green-200 p-4 transition-all hover:shadow-lg hover:shadow-green-200/40"
      :class="getConfig(item.status).bg"
    >
      <div class="flex items-center gap-2 mb-2">
        <span class="relative flex h-2.5 w-2.5">
          <span
            v-if="item.status === 'available'"
            class="animate-ping absolute inline-flex h-full w-full rounded-full opacity-75"
            :class="getConfig(item.status).dot"
          />
          <span class="relative inline-flex rounded-full h-2.5 w-2.5" :class="getConfig(item.status).dot" />
        </span>
        <span class="text-xs font-medium text-gray-500">{{ getConfig(item.status).label }}</span>
      </div>
      <h4 class="font-medium text-sm text-gray-900 truncate">{{ item.equipmentName }}</h4>
      <div v-if="item.currentUser" class="mt-1 text-xs text-gray-500 truncate">
        {{ item.currentUser }}
      </div>
      <div v-if="item.estimatedEndTime" class="mt-0.5 text-xs text-gray-400">
        预计 {{ item.estimatedEndTime }} 结束
      </div>
    </div>
  </div>
</template>
