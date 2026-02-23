<script setup lang="ts">
import { computed } from 'vue'

type EquipmentStatus = 'available' | 'in-use' | 'maintenance' | 'scrapped'

const props = defineProps<{
  status: EquipmentStatus
}>()

const statusMap: Record<EquipmentStatus, { text: string; pulse: boolean }> = {
  'available': { text: '空闲可用', pulse: true },
  'in-use': { text: '使用中', pulse: false },
  'maintenance': { text: '维护中', pulse: false },
  'scrapped': { text: '已报废', pulse: false },
}

const config = computed(() => statusMap[props.status] ?? statusMap.scrapped)
</script>

<template>
  <span
    class="inline-flex items-center gap-1.5 px-3 py-1 rounded-none border-2 border-black font-black uppercase text-xs tracking-wide"
    :class="{
      'bg-[#06d6a0] text-black': status === 'available',
      'bg-[#ff006e] text-white': status === 'in-use',
      'bg-[#ffbe0b] text-black': status === 'maintenance',
      'bg-gray-400 text-white': status === 'scrapped',
    }"
  >
    <span class="relative flex h-2 w-2">
      <span
        v-if="config.pulse"
        class="animate-ping absolute inline-flex h-full w-full rounded-none opacity-75 bg-black"
      />
      <span class="relative inline-flex h-2 w-2 rounded-none bg-black" />
    </span>
    {{ config.text }}
  </span>
</template>
