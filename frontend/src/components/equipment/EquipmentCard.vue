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

const categoryGradientMap: Record<string, string> = {
  'optical': 'from-violet-50 to-violet-100/50',
  'electronic': 'from-blue-50 to-blue-100/50',
  'chemical': 'from-amber-50 to-amber-100/50',
  'mechanical': 'from-slate-50 to-slate-100/50',
  'computing': 'from-cyan-50 to-cyan-100/50',
}

const placeholderGradient = computed(() =>
  categoryGradientMap[props.equipment.category] ?? 'from-green-50 to-green-100/30'
)
</script>

<template>
  <div
    class="bg-white/70 backdrop-blur-xl border border-gray-100/80 rounded-3xl card-hover-lift hover-glow-green btn-press overflow-hidden group cursor-pointer"
    @click="emit('detail', equipment.id)"
  >
    <!-- Image area -->
    <div class="aspect-[4/3] overflow-hidden relative">
      <img
        v-if="equipment.image"
        :src="equipment.image"
        :alt="equipment.name"
        class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105"
      />
      <div
        v-else
        class="w-full h-full bg-gradient-to-br flex items-center justify-center transition-transform duration-500 group-hover:scale-105"
        :class="placeholderGradient"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="text-gray-300">
          <rect x="2" y="6" width="20" height="12" rx="2" />
          <circle cx="12" cy="12" r="3" />
        </svg>
      </div>

      <!-- Status badge overlaid top-right -->
      <div class="absolute top-3 right-3">
        <StatusBadge :status="equipment.status" />
      </div>
    </div>

    <!-- Content -->
    <div class="p-5 space-y-3">
      <h3 class="text-[15px] font-semibold text-gray-900 truncate">{{ equipment.name }}</h3>
      <p class="text-[13px] text-gray-500 truncate">{{ equipment.model }}</p>

      <div class="flex items-center gap-2">
        <span class="px-2.5 py-1 rounded-full bg-emerald-50 text-emerald-700 text-[11px] font-medium">
          {{ categoryLabel }}
        </span>
        <span class="text-xs text-gray-400">{{ equipment.labName }}</span>
      </div>

      <div class="border-t border-gray-100" />

      <div class="flex items-center justify-center">
        <button
          v-if="equipment.status === 'available'"
          class="bg-emerald-500 hover:bg-emerald-600 text-white rounded-xl px-4 py-2 text-sm font-medium w-full transition-colors"
          @click.stop="emit('book', equipment.id)"
        >
          立即预约
        </button>
        <span v-else class="text-sm text-gray-400">暂不可预约</span>
      </div>
    </div>
  </div>
</template>
