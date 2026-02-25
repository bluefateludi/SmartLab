<script setup lang="ts">
import { computed } from 'vue'
import StatusBadge from '@/components/common/StatusBadge.vue'
import type { Equipment } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'

const props = withDefaults(defineProps<{
  equipment: Equipment
  allowBooking?: boolean
}>(), {
  allowBooking: true,
})

const emit = defineEmits<{
  book: [id: number]
  detail: [id: number]
}>()

const dictStore = useDictStore()
const canBook = computed(() => props.allowBooking)
const categoryLabel = computed(() => dictStore.getDictLabel('equipmentCategory', props.equipment.category))

const categoryColorMap: Record<string, string> = {
  'optical': 'bg-[#8338ec] text-white',
  'electronic': 'bg-[#00b4d8] text-white',
  'chemical': 'bg-[#ffbe0b] text-black',
  'mechanical': 'bg-[#6B7280] text-white',
  'computing': 'bg-[#06d6a0] text-black',
}

const placeholderBg = computed(() => {
  const map: Record<string, string> = {
    'optical': 'bg-[#8338ec]',
    'electronic': 'bg-[#00b4d8]',
    'chemical': 'bg-[#ffbe0b]',
    'mechanical': 'bg-[#6B7280]',
    'computing': 'bg-[#06d6a0]',
  }
  return map[props.equipment.category] ?? 'bg-[#00b4d8]'
})

const categoryColor = computed(() =>
  categoryColorMap[props.equipment.category] ?? 'bg-[#00b4d8] text-white'
)
</script>

<template>
  <div
    class="bg-surface border-2 md:border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all overflow-hidden cursor-pointer"
    @click="emit('detail', equipment.id)"
  >
    <!-- Image area -->
    <div class="aspect-[4/3] overflow-hidden relative border-b-2 md:border-b-4 border-nb">
      <img
        v-if="equipment.image"
        :src="equipment.image"
        :alt="equipment.name"
        class="w-full h-full object-cover"
      />
      <div
        v-else
        class="w-full h-full flex items-center justify-center"
        :class="placeholderBg"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="text-black/30">
          <rect x="2" y="6" width="20" height="12" rx="0" />
          <circle cx="12" cy="12" r="3" />
        </svg>
      </div>

      <!-- Status badge overlaid top-right -->
      <div class="absolute top-3 right-3">
        <StatusBadge :status="equipment.status" />
      </div>
    </div>

    <!-- Content -->
    <div class="p-4 space-y-3">
      <h3 class="text-base font-black uppercase font-mono text-nb truncate">{{ equipment.name }}</h3>
      <p class="text-sm font-mono text-nb-secondary truncate">{{ equipment.model }}</p>

      <div class="flex items-center gap-2">
        <span
          class="px-2.5 py-1 border-2 border-nb text-xs font-bold font-mono uppercase rounded-none"
          :class="categoryColor"
        >
          {{ categoryLabel }}
        </span>
        <span class="text-xs font-mono text-nb-muted">{{ equipment.labName }}</span>
      </div>

      <div class="border-t-2 border-nb/20" />

      <div class="flex items-center justify-center">
        <button
          v-if="canBook && equipment.status === 'available'"
          class="bg-[#ff006e] text-white border-2 md:border-4 border-nb rounded-none px-4 py-2 text-sm font-black uppercase font-mono w-full nb-shadow-3 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click.stop="emit('book', equipment.id)"
        >
          立即预约
        </button>
        <button
          v-else-if="!canBook"
          class="bg-[#ffbe0b] text-black border-2 md:border-4 border-nb rounded-none px-4 py-2 text-sm font-black uppercase font-mono w-full nb-shadow-3 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click.stop="emit('detail', equipment.id)"
        >
          管理设备
        </button>
        <span v-else class="text-sm font-mono font-bold text-nb-muted uppercase">暂不可预约</span>
      </div>
    </div>
  </div>
</template>
