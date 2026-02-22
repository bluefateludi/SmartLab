<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NDescriptions,
  NDescriptionsItem,
  NButton,
  NIcon,
  NSpin,
  NImage,
  NResult,
} from 'naive-ui'
import { ArrowBackOutline, CalendarOutline, CreateOutline } from '@vicons/ionicons5'
import { getEquipmentDetail } from '@/api/modules/equipment'
import { useQuery } from '@tanstack/vue-query'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import StatusBadge from '@/components/common/StatusBadge.vue'
import { formatDate } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const equipmentId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})
const { data: equipment, isLoading: loading, isError } = useQuery({
  queryKey: ['equipment', 'detail', equipmentId],
  queryFn: () => getEquipmentDetail(equipmentId.value).then(r => r.data.data),
})
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取设备详情，请稍后重试" />
      <template v-else-if="equipment">
        <NCard>
          <div class="flex flex-col lg:flex-row gap-6">
            <div class="w-full lg:w-80 aspect-video bg-green-50 rounded-2xl overflow-hidden flex-shrink-0">
              <NImage
                v-if="equipment.image"
                :src="equipment.image"
                :alt="equipment.name"
                object-fit="cover"
                class="w-full h-full"
              />
              <div v-else class="w-full h-full flex items-center justify-center text-green-300">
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
