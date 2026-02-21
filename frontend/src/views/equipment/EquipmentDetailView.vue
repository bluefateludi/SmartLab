<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NDescriptions,
  NDescriptionsItem,
  NButton,
  NIcon,
  NSpin,
  NImage,
} from 'naive-ui'
import { ArrowBackOutline, CalendarOutline, CreateOutline } from '@vicons/ionicons5'
import { getEquipmentDetail } from '@/api/modules/equipment'
import type { Equipment } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import StatusBadge from '@/components/common/StatusBadge.vue'
import { formatDate } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const loading = ref(true)
const equipment = ref<Equipment | null>(null)

onMounted(async () => {
  try {
    const { data } = await getEquipmentDetail(Number(route.params.id))
    equipment.value = data.data
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <template v-if="equipment">
        <NCard>
          <div class="flex flex-col lg:flex-row gap-6">
            <div class="w-full lg:w-80 aspect-video bg-gray-100 rounded-xl overflow-hidden flex-shrink-0">
              <NImage
                v-if="equipment.image"
                :src="equipment.image"
                :alt="equipment.name"
                object-fit="cover"
                class="w-full h-full"
              />
              <div v-else class="w-full h-full flex items-center justify-center text-gray-300">
                <svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <rect x="2" y="6" width="20" height="12" rx="2" />
                  <circle cx="12" cy="12" r="3" />
                </svg>
              </div>
            </div>

            <div class="flex-1 space-y-4">
              <div class="flex items-start justify-between">
                <div>
                  <h1 class="text-2xl font-bold text-gray-900">{{ equipment.name }}</h1>
                  <p class="text-gray-500 mt-1">{{ equipment.model }}</p>
                </div>
                <StatusBadge :status="equipment.status" />
              </div>

              <NDescriptions :column="2" label-placement="left">
                <NDescriptionsItem label="序列号">{{ equipment.serialNumber }}</NDescriptionsItem>
                <NDescriptionsItem label="设备类型">{{ dictStore.getDictLabel('equipmentCategory', equipment.category) }}</NDescriptionsItem>
                <NDescriptionsItem label="所属实验室">{{ equipment.labName }}</NDescriptionsItem>
                <NDescriptionsItem label="制造商">{{ equipment.manufacturer ?? '-' }}</NDescriptionsItem>
                <NDescriptionsItem label="购入日期">{{ equipment.purchaseDate ? formatDate(equipment.purchaseDate) : '-' }}</NDescriptionsItem>
                <NDescriptionsItem label="设备价值">{{ equipment.value ? `￥${equipment.value.toLocaleString()}` : '-' }}</NDescriptionsItem>
              </NDescriptions>

              <p v-if="equipment.description" class="text-sm text-gray-600">{{ equipment.description }}</p>

              <div class="flex gap-3 pt-2">
                <NButton
                  v-if="equipment.status === 'available'"
                  type="primary"
                  @click="router.push(`/reservation/${equipment.id}`)"
                >
                  <template #icon><NIcon><CalendarOutline /></NIcon></template>
                  预约此设备
                </NButton>
                <NButton
                  v-if="hasRole('admin')"
                  @click="router.push(`/admin/equipment/${equipment.id}/edit`)"
                >
                  <template #icon><NIcon><CreateOutline /></NIcon></template>
                  编辑
                </NButton>
              </div>
            </div>
          </div>
        </NCard>
      </template>
    </NSpin>
  </div>
</template>
