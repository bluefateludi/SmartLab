<script setup lang="ts">
import { computed } from 'vue'
import { NIcon } from 'naive-ui'
import { TimeOutline } from '@vicons/ionicons5'
import type { EquipmentRealtimeStatus } from '@/api/types/usage'

const props = defineProps<{
  items: EquipmentRealtimeStatus[]
}>()

const statusConfig: Record<string, {
  dot: string
  border: string
  text: string
  accent: string
  hoverShadow: string
  label: string
}> = {
  available: {
    dot: 'bg-emerald-500',
    border: 'border-emerald-100',
    text: 'text-emerald-600',
    accent: 'bg-emerald-500',
    hoverShadow: 'hover:shadow-emerald-200/50',
    label: '空闲',
  },
  'in-use': {
    dot: 'bg-rose-500',
    border: 'border-rose-100',
    text: 'text-rose-600',
    accent: 'bg-rose-500',
    hoverShadow: 'hover:shadow-rose-200/50',
    label: '使用中',
  },
  locked: {
    dot: 'bg-amber-500',
    border: 'border-amber-100',
    text: 'text-amber-600',
    accent: 'bg-amber-500',
    hoverShadow: 'hover:shadow-amber-200/50',
    label: '已锁定',
  },
  maintenance: {
    dot: 'bg-amber-500',
    border: 'border-amber-100',
    text: 'text-amber-600',
    accent: 'bg-amber-500',
    hoverShadow: 'hover:shadow-amber-200/50',
    label: '维护中',
  },
  scrapped: {
    dot: 'bg-gray-400',
    border: 'border-gray-100',
    text: 'text-gray-500',
    accent: 'bg-gray-400',
    hoverShadow: 'hover:shadow-gray-200/50',
    label: '已报废',
  },
}

function getConfig(status: string) {
  return statusConfig[status] ?? statusConfig.scrapped
}

function getUserInitial(name: string): string {
  return name ? name.charAt(0) : '?'
}

function getEntryDelay(index: number): string {
  return `${Math.min(index, 20) * 40}ms`
}
</script>

<template>
  <TransitionGroup
    name="grid-item"
    tag="div"
    class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5 gap-4"
  >
    <div
      v-for="(item, index) in items"
      :key="item.equipmentId"
      class="bg-white/70 backdrop-blur-xl border rounded-2xl p-5 card-hover-lift cursor-default animate-fade-in-up"
      :class="[
        getConfig(item.status).border,
        getConfig(item.status).hoverShadow,
        item.status === 'available' ? 'animate-pulse-glow' : '',
      ]"
      :style="{ animationDelay: getEntryDelay(index) }"
    >
      <!-- Status indicator -->
      <div class="flex items-center gap-2 mb-3">
        <span class="relative flex h-2.5 w-2.5">
          <span
            v-if="item.status === 'available'"
            class="animate-ping absolute inline-flex h-full w-full rounded-full opacity-75"
            :class="getConfig(item.status).dot"
          />
          <span
            class="relative inline-flex rounded-full h-2.5 w-2.5"
            :class="getConfig(item.status).dot"
          />
        </span>
        <span class="text-xs font-medium" :class="getConfig(item.status).text">
          {{ getConfig(item.status).label }}
        </span>
      </div>

      <!-- Equipment name -->
      <h4 class="text-sm font-semibold text-gray-900 truncate mb-3">
        {{ item.equipmentName }}
      </h4>

      <!-- Current user -->
      <div v-if="item.currentUser" class="flex items-center gap-2 mb-1.5">
        <div class="w-6 h-6 rounded-full bg-gradient-to-br from-emerald-400 to-emerald-600 flex items-center justify-center flex-shrink-0">
          <span class="text-[10px] font-semibold text-white">{{ getUserInitial(item.currentUser) }}</span>
        </div>
        <span class="text-xs text-gray-500 truncate">{{ item.currentUser }}</span>
      </div>

      <!-- Estimated end time -->
      <div v-if="item.estimatedEndTime" class="flex items-center gap-1.5 text-xs text-gray-400">
        <NIcon :size="12"><TimeOutline /></NIcon>
        <span>预计 {{ item.estimatedEndTime }} 结束</span>
      </div>

      <!-- Bottom accent bar -->
      <div class="mt-3">
        <div class="h-[3px] rounded-full" :class="getConfig(item.status).accent" />
      </div>
    </div>
  </TransitionGroup>
</template>
