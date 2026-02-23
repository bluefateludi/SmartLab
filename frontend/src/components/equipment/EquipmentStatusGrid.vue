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
  bg: string
  label: string
}> = {
  available: {
    dot: 'bg-[#06d6a0]',
    border: 'border-black',
    text: 'text-black',
    accent: 'bg-[#06d6a0]',
    bg: 'bg-[#06d6a0]/20',
    label: '空闲',
  },
  'in-use': {
    dot: 'bg-[#ff006e]',
    border: 'border-black',
    text: 'text-[#ff006e]',
    accent: 'bg-[#ff006e]',
    bg: 'bg-[#ff006e]/10',
    label: '使用中',
  },
  locked: {
    dot: 'bg-[#ffbe0b]',
    border: 'border-black',
    text: 'text-black',
    accent: 'bg-[#ffbe0b]',
    bg: 'bg-[#ffbe0b]/20',
    label: '已锁定',
  },
  maintenance: {
    dot: 'bg-[#ffbe0b]',
    border: 'border-black',
    text: 'text-black',
    accent: 'bg-[#ffbe0b]',
    bg: 'bg-[#ffbe0b]/20',
    label: '维护中',
  },
  scrapped: {
    dot: 'bg-black',
    border: 'border-black',
    text: 'text-white',
    accent: 'bg-black',
    bg: 'bg-black/10',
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
      class="border-4 border-black rounded-none p-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-default font-mono"
      :class="getConfig(item.status).bg"
      :style="{ animationDelay: getEntryDelay(index) }"
    >
      <!-- Status indicator -->
      <div class="flex items-center gap-2 mb-3">
        <span class="relative flex h-3 w-3">
          <span
            v-if="item.status === 'available'"
            class="animate-ping absolute inline-flex h-full w-full rounded-none opacity-75"
            :class="getConfig(item.status).dot"
          />
          <span
            class="relative inline-flex h-3 w-3 rounded-none border-2 border-black"
            :class="getConfig(item.status).dot"
          />
        </span>
        <span
          class="text-xs font-black uppercase"
          :class="getConfig(item.status).text"
        >
          {{ getConfig(item.status).label }}
        </span>
      </div>

      <!-- Equipment name -->
      <h4 class="text-sm font-black text-black truncate mb-3 uppercase">
        {{ item.equipmentName }}
      </h4>

      <!-- Current user -->
      <div v-if="item.currentUser" class="flex items-center gap-2 mb-1.5">
        <div class="w-6 h-6 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
          <span class="text-[10px] font-black text-black">{{ getUserInitial(item.currentUser) }}</span>
        </div>
        <span class="text-xs text-black/70 font-bold truncate">{{ item.currentUser }}</span>
      </div>

      <!-- Estimated end time -->
      <div v-if="item.estimatedEndTime" class="flex items-center gap-1.5 text-xs font-bold text-black/60">
        <NIcon :size="12"><TimeOutline /></NIcon>
        <span>预计 {{ item.estimatedEndTime }} 结束</span>
      </div>

      <!-- Bottom accent bar -->
      <div class="mt-3">
        <div class="h-1 rounded-none" :class="getConfig(item.status).accent" />
      </div>
    </div>
  </TransitionGroup>
</template>
