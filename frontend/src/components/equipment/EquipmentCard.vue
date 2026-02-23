<script setup lang="ts">
import { computed } from 'vue'
import StatusBadge from '@/components/common/StatusBadge.vue'
import type { Equipment } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'

const props = defineProps<{
  equipment: Equipment
}>()

const emit = defineEmits<{
  book: [id: number]
  detail: [id: number]
}>()

const dictStore = useDictStore()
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
    class="bg-white border-2 md:border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all overflow-hidden cursor-pointer"
    @click="emit('detail', equipment.id)"
  >
    <!-- Image area -->
    <div class="aspect-[4/3] overflow-hidden relative border-b-2 md:border-b-4 border-black">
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
      <h3 class="text-base font-black uppercase font-mono text-black truncate">{{ equipment.name }}</h3>
      <p class="text-sm font-mono text-black/60 truncate">{{ equipment.model }}</p>

      <div class="flex items-center gap-2">
        <span
          class="px-2.5 py-1 border-2 border-black text-xs font-bold font-mono uppercase rounded-none"
          :class="categoryColor"
        >
          {{ categoryLabel }}
        </span>
        <span class="text-xs font-mono text-black/50">{{ equipment.labName }}</span>
      </div>

      <div class="border-t-2 border-black/20" />

      <div class="flex items-center justify-center">
        <button
          v-if="equipment.status === 'available'"
          class="bg-[#ff006e] text-white border-2 md:border-4 border-black rounded-none px-4 py-2 text-sm font-black uppercase font-mono w-full shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          @click.stop="emit('book', equipment.id)"
        >
          立即预约
        </button>
        <span v-else class="text-sm font-mono font-bold text-black/40 uppercase">暂不可预约</span>
      </div>
    </div>
  </div>
</template>
