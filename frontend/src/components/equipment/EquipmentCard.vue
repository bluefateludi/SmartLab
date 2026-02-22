<script setup lang="ts">
import { computed } from 'vue'
import { NCard, NButton, NTag, NIcon } from 'naive-ui'
import { ArrowForwardOutline } from '@vicons/ionicons5'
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
</script>

<template>
  <NCard
    hoverable
    class="group cursor-pointer transition-all duration-300 hover:-translate-y-1 hover:shadow-lg hover:shadow-green-200/40"
    @click="emit('detail', equipment.id)"
  >
    <div class="aspect-video bg-gradient-to-br from-green-50 to-green-100/30 rounded-2xl mb-4 flex items-center justify-center overflow-hidden">
      <img
        v-if="equipment.image"
        :src="equipment.image"
        :alt="equipment.name"
        class="w-full h-full object-cover"
      />
      <div v-else class="text-4xl text-gray-300">
        <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
          <rect x="2" y="6" width="20" height="12" rx="2" />
          <circle cx="12" cy="12" r="3" />
        </svg>
      </div>
    </div>

    <div class="space-y-2">
      <div class="flex items-start justify-between gap-2">
        <h3 class="font-semibold text-gray-900 truncate">{{ equipment.name }}</h3>
        <StatusBadge :status="equipment.status" />
      </div>

      <p class="text-sm text-gray-500 truncate">{{ equipment.model }}</p>

      <div class="flex items-center gap-2 flex-wrap">
        <NTag size="small" :bordered="false" type="info">{{ categoryLabel }}</NTag>
        <span class="text-xs text-gray-400">{{ equipment.labName }}</span>
      </div>

      <div class="pt-2">
        <NButton
          v-if="equipment.status === 'available'"
          type="primary"
          size="small"
          block
          @click.stop="emit('book', equipment.id)"
        >
          <template #icon><NIcon><ArrowForwardOutline /></NIcon></template>
          立即预约
        </NButton>
        <NButton v-else size="small" block disabled>
          不可预约
        </NButton>
      </div>
    </div>
  </NCard>
</template>
