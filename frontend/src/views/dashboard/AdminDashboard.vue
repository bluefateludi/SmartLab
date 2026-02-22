<script setup lang="ts">
import { computed, ref } from 'vue'
import { NCard, NStatistic, NIcon, NTimeline, NTimelineItem, NButton, NTag, NSpin, NResult } from 'naive-ui'
import {
  CheckmarkDoneOutline,
  HardwareChipOutline,
  CalendarOutline,
  PeopleOutline,
  AddOutline,
} from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { getPendingReviews } from '@/api/modules/review'
import { getEquipmentList } from '@/api/modules/equipment'
import { getReservationList } from '@/api/modules/reservation'
import type { Reservation } from '@/api/types/reservation'
import StatusBadge from '@/components/common/StatusBadge.vue'

const router = useRouter()

const today = new Date().toISOString().slice(0, 10)

const { data: reviewData, isLoading: reviewLoading, isError: reviewError } = useQuery({
  queryKey: ['dashboard', 'admin', 'pending-reviews'],
  queryFn: () => getPendingReviews({ page: 1, size: 1 }).then(r => r.data.data),
})

const { data: equipData, isLoading: equipLoading, isError: equipError } = useQuery({
  queryKey: ['dashboard', 'admin', 'equipment-count'],
  queryFn: () => getEquipmentList({ page: 1, size: 1 }).then(r => r.data.data),
})

const { data: reserveData, isLoading: reserveLoading, isError: reserveError } = useQuery({
  queryKey: ['dashboard', 'admin', 'today-reservations'],
  queryFn: () => getReservationList({
    dateFrom: today,
    dateTo: today,
    page: 1,
    size: 10,
  }).then(r => r.data.data),
})

const loading = computed(() => reviewLoading.value || equipLoading.value || reserveLoading.value)
const hasError = computed(() => reviewError.value || equipError.value || reserveError.value)

const stats = computed(() => ({
  pendingReviews: reviewData.value?.total ?? 0,
  totalEquipment: equipData.value?.total ?? 0,
  todayReservations: reserveData.value?.total ?? 0,
  activeUsers: 0,
}))

const todayReservations = computed(() => reserveData.value?.records ?? [])

const equipmentStatusDist = ref<{ available: number; inUse: number; maintenance: number }>({
  available: 0, inUse: 0, maintenance: 0,
})

const statCards = [
  { key: 'pendingReviews', label: '待审核预约', icon: CheckmarkDoneOutline, color: 'border-amber-400', textColor: 'text-amber-600' },
  { key: 'totalEquipment', label: '设备总数', icon: HardwareChipOutline, color: 'border-green-400', textColor: 'text-green-600' },
  { key: 'todayReservations', label: '今日预约', icon: CalendarOutline, color: 'border-emerald-400', textColor: 'text-emerald-600' },
  { key: 'activeUsers', label: '活跃用户', icon: PeopleOutline, color: 'border-rose-400', textColor: 'text-rose-600' },
] as const
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-900">管理面板</h1>
      <div class="flex gap-2">
        <NButton type="primary" size="small" @click="router.push('/admin/reviews')">
          <template #icon><NIcon><CheckmarkDoneOutline /></NIcon></template>
          审核预约
        </NButton>
        <NButton size="small" @click="router.push('/admin/equipment/create')">
          <template #icon><NIcon><AddOutline /></NIcon></template>
          添加设备
        </NButton>
      </div>
    </div>

    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取仪表盘数据，请稍后重试" />
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <NCard v-for="card in statCards" :key="card.key" class="border-l-4 bg-white/80 border border-green-200 rounded-2xl shadow-md shadow-green-100/40" :class="card.color">
          <div class="flex items-center gap-3">
            <div class="w-10 h-10 rounded-xl bg-green-50 flex items-center justify-center" :class="card.textColor">
              <NIcon size="24"><component :is="card.icon" /></NIcon>
            </div>
            <NStatistic :value="stats[card.key]" :label="card.label" />
          </div>
        </NCard>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
        <NCard title="设备状态分布">
          <div class="flex gap-3 flex-wrap">
            <NTag type="success" size="medium" round :bordered="false">
              空闲可用
            </NTag>
            <NTag type="error" size="medium" round :bordered="false">
              使用中
            </NTag>
            <NTag type="warning" size="medium" round :bordered="false">
              维护中
            </NTag>
          </div>
          <div class="mt-4 h-4 bg-gray-100 rounded-full overflow-hidden flex">
            <div class="bg-emerald-500 h-full" style="width: 60%" />
            <div class="bg-rose-500 h-full" style="width: 25%" />
            <div class="bg-amber-500 h-full" style="width: 15%" />
          </div>
          <div class="flex justify-between text-xs text-gray-400 mt-1">
            <span>60% 空闲</span>
            <span>25% 使用中</span>
            <span>15% 维护</span>
          </div>
        </NCard>

        <NCard title="今日预约时间线">
          <NTimeline v-if="todayReservations.length">
            <NTimelineItem
              v-for="r in todayReservations"
              :key="r.id"
              :type="r.status === 'approved' ? 'success' : r.status === 'pending' ? 'warning' : 'default'"
            >
              <template #header>
                <span class="font-medium">{{ r.equipmentName }}</span>
                <span class="text-xs text-gray-400 ml-2">{{ r.startTime }} - {{ r.endTime }}</span>
              </template>
              <span class="text-sm text-gray-500">{{ r.userName }} · {{ r.purpose }}</span>
            </NTimelineItem>
          </NTimeline>
          <div v-else class="py-8 text-center text-gray-400 text-sm">
            今日暂无预约
          </div>
        </NCard>
      </div>
    </NSpin>
  </div>
</template>
