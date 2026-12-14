<script setup lang="ts">
import EquipmentPlaceholder from '@/components/equipment/EquipmentPlaceholder.vue'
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

const categoryColor = computed(() =>
  categoryColorMap[props.equipment.category] ?? 'bg-[#00b4d8] text-white'
)
</script>

<template>
  <div
    class="bg-surface border border-nb rounded-xl hover:border-primary transition-colors overflow-hidden cursor-pointer"
    @click="emit('detail', equipment.id)"
  >
    <!-- Image area -->
    <div class="aspect-[16/9] overflow-hidden relative">
      <img
        v-if="equipment.image"
        :src="equipment.image"
        :alt="equipment.name"
        loading="lazy"
        class="w-full h-full object-cover"
      />
      <EquipmentPlaceholder v-else :category="equipment.category" />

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
          class="px-2.5 py-1 text-xs font-bold rounded-md"
          :class="categoryColor"
        >
          {{ categoryLabel }}
        </span>
        <span class="text-xs font-mono text-nb-muted">{{ equipment.labName }}</span>
      </div>

      <div class="border-t border-nb" />

      <div class="flex items-center justify-center">
        <button
          v-if="canBook && equipment.status === 'available'"
          class="bg-primary hover:bg-primary-hover text-white rounded-lg px-4 py-2 text-sm font-semibold w-full cursor-pointer"
          @click.stop="emit('book', equipment.id)"
        >
          立即预约
        </button>
        <button
          v-else-if="!canBook"
          class="bg-primary hover:bg-primary-hover text-white rounded-lg px-4 py-2 text-sm font-semibold w-full cursor-pointer"
          @click.stop="emit('detail', equipment.id)"
        >
          管理设备
        </button>
        <span v-else class="text-sm font-mono font-bold text-nb-muted uppercase">暂不可预约</span>
      </div>
    </div>
  </div>
</template>
