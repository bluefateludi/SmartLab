<script setup lang="ts">
import { computed } from 'vue'
import { NCard, NButton, NIcon, NProgress, NEmpty, NSpin, NResult } from 'naive-ui'
import { AddOutline, CalendarOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { useAuthStore } from '@/stores/auth'
import { getReservationList } from '@/api/modules/reservation'
import { getEquipmentList } from '@/api/modules/equipment'
import type { Reservation } from '@/api/types/reservation'
import type { Equipment } from '@/api/types/equipment'
import ReservationCard from '@/components/reservation/ReservationCard.vue'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'

const router = useRouter()
const authStore = useAuthStore()

const currentUserId = computed(() => authStore.user?.id)

const { data: reserveData, isLoading: resLoading, isError: resError } = useQuery({
  queryKey: ['dashboard', 'student', currentUserId],
  queryFn: () => getReservationList({ userId: currentUserId.value!, page: 1, size: 4 }).then(r => r.data.data),
  enabled: computed(() => !!currentUserId.value),
})

const { data: equipData, isLoading: equipLoading, isError: equipError } = useQuery({
  queryKey: ['equipment', 'list', { status: 'available', page: 1, size: 4 }],
  queryFn: () => getEquipmentList({ status: 'available', page: 1, size: 4 }).then(r => r.data.data),
})

const loading = computed(() => resLoading.value || equipLoading.value)
const hasError = computed(() => resError.value || equipError.value)
const myReservations = computed(() => reserveData.value?.records ?? [])
const availableEquipment = computed(() => equipData.value?.records ?? [])

function handleBookEquipment(id: number) {
  router.push(`/reservation/${id}`)
}

function handleReservationDetail(id: number) {
  router.push(`/my-reservations/${id}`)
}
</script>

<template>
  <div class="space-y-8">
    <div class="bg-gradient-to-r from-green-400 to-emerald-600 rounded-3xl p-6 text-white">
      <div class="flex items-center justify-between flex-wrap gap-4">
        <div>
          <h1 class="text-2xl font-bold">
            {{ authStore.user?.realName ?? '同学' }}，你好！
          </h1>
          <p class="text-green-100 mt-1">欢迎使用校园实验室设备预约系统</p>
        </div>
        <div class="flex items-center gap-6">
          <div class="text-center">
            <NProgress
              type="circle"
              :percentage="authStore.user?.creditScore ?? 100"
              :stroke-width="6"
              rail-color="rgba(255,255,255,0.2)"
              :color="'#fff'"
              :indicator-text-color="'#fff'"
              :offset-degree="0"
              role="meter"
              :aria-valuenow="authStore.user?.creditScore ?? 100"
              :aria-valuemin="0"
              :aria-valuemax="100"
              aria-label="信用积分"
            >
              {{ authStore.user?.creditScore ?? 100 }}
            </NProgress>
            <p class="text-xs text-green-200 mt-1">信用积分</p>
          </div>
          <NButton type="primary" ghost class="!text-white !border-white/50" @click="router.push('/equipment')">
            <template #icon><NIcon><AddOutline /></NIcon></template>
            预约设备
          </NButton>
        </div>
      </div>
    </div>

    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取数据，请稍后重试" />
      <section v-else>
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-lg font-semibold text-gray-900">
            <NIcon class="align-middle mr-1"><CalendarOutline /></NIcon>
            我的近期预约
          </h2>
          <NButton text type="primary" @click="router.push('/my-reservations')">查看全部</NButton>
        </div>
        <div v-if="myReservations.length" class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <ReservationCard
            v-for="r in myReservations"
            :key="r.id"
            :reservation="r"
            @detail="handleReservationDetail"
          />
        </div>
        <NEmpty v-else description="暂无预约记录" />
      </section>

      <section class="mt-8">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-lg font-semibold text-gray-900">推荐可用设备</h2>
          <NButton text type="primary" @click="router.push('/equipment')">浏览全部</NButton>
        </div>
        <div v-if="availableEquipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <EquipmentCard
            v-for="e in availableEquipment"
            :key="e.id"
            :equipment="e"
            @book="handleBookEquipment"
            @detail="(id) => router.push(`/equipment/${id}`)"
          />
        </div>
        <NEmpty v-else description="暂无可用设备" />
      </section>
    </NSpin>
  </div>
</template>
