<script setup lang="ts">
import { computed } from 'vue'
import { NButton, NIcon, NSpin, NResult } from 'naive-ui'
import { AddOutline, CalendarOutline, TimeOutline, CheckmarkCircleOutline, HardwareChipOutline, InformationCircleOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { useAuthStore } from '@/stores/auth'
import { getReservationList } from '@/api/modules/reservation'
import { getEquipmentList } from '@/api/modules/equipment'
import type { Reservation } from '@/api/types/reservation'
import type { Equipment } from '@/api/types/equipment'
import ReservationCard from '@/components/reservation/ReservationCard.vue'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'

const title = import.meta.env.VITE_APP_TITLE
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

const pendingCount = computed(() => myReservations.value.filter(r => r.status === 'pending').length)
const approvedCount = computed(() => myReservations.value.filter(r => ['approved', 'in-use'].includes(r.status)).length)

function handleBookEquipment(id: number) {
  router.push(`/reservation/${id}`)
}

function handleReservationDetail(id: number) {
  router.push(`/my-reservations/${id}`)
}
</script>

<template>
  <div class="space-y-5 font-mono">
    <header class="dashboard-banner">
      <div>
        <p class="mb-2 text-sm text-blue-100">{{ title }} · 预约中心</p>
        <h1 class="text-2xl md:text-3xl font-bold">{{ authStore.user?.realName ?? '同学' }}，你好！</h1>
      </div>
      <div class="flex items-center gap-6">
        <div class="text-sm text-blue-100">
          信用积分 <strong class="text-2xl text-white ml-1">{{ authStore.user?.creditScore ?? 100 }}</strong>
        </div>
        <button class="flex items-center gap-2 rounded-lg bg-[#ffce60] text-[#142c5e] px-4 py-3 font-bold hover:bg-[#ffdf90] cursor-pointer" @click="router.push('/equipment')">
          <NIcon><AddOutline /></NIcon>预约设备
        </button>
      </div>
    </header>

    <div class="grid grid-cols-3 gap-2 md:gap-4">
      <div class="dashboard-stat">
        <NIcon size="24" class="hidden sm:block"><CalendarOutline /></NIcon>
        <div><p>总预约数</p><strong>{{ reserveData?.total ?? 0 }}</strong></div>
      </div>
      <div class="dashboard-stat">
        <NIcon size="24" class="hidden sm:block"><TimeOutline /></NIcon>
        <div><p>近期待审核</p><strong>{{ pendingCount }}</strong></div>
      </div>
      <div class="dashboard-stat">
        <NIcon size="24" class="hidden sm:block"><CheckmarkCircleOutline /></NIcon>
        <div><p>近期已通过</p><strong>{{ approvedCount }}</strong></div>
      </div>
    </div>

    <!-- Main Content -->
    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取数据，请稍后重试" />
      <section v-else>
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-base md:text-lg font-black text-nb uppercase">
            <NIcon class="align-middle mr-1"><CalendarOutline /></NIcon>
            我的近期预约
          </h2>
          <NButton text type="primary" @click="router.push('/my-reservations')">查看全部</NButton>
        </div>
        <div v-if="myReservations.length" class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div v-for="(r, i) in myReservations" :key="r.id" class="animate-fade-in-up" :style="{ animationDelay: `${(i + 1) * 50}ms` }">
            <ReservationCard hide-cancel :reservation="r" @detail="handleReservationDetail" />
          </div>
        </div>
        <div v-else class="flex flex-col items-center py-8 border border-nb rounded-xl bg-surface">
          <div class="w-14 h-14 rounded-none bg-[#ffbe0b] border-2 border-nb flex items-center justify-center mb-3">
            <NIcon size="28" color="#000"><CalendarOutline /></NIcon>
          </div>
          <p class="text-sm font-bold text-nb mb-3">暂无预约记录</p>
          <NButton type="primary" size="small" @click="router.push('/equipment')">去预约设备</NButton>
        </div>
      </section>

      <section class="mt-5">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-base md:text-lg font-black text-nb uppercase">推荐可用设备</h2>
          <NButton text type="primary" @click="router.push('/equipment')">浏览全部</NButton>
        </div>
        <div v-if="availableEquipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div v-for="(e, i) in availableEquipment" :key="e.id" class="animate-fade-in-up" :style="{ animationDelay: `${(i + 1) * 50}ms` }">
            <EquipmentCard :equipment="e" @book="handleBookEquipment" @detail="(id) => router.push(`/equipment/${id}`)" />
          </div>
        </div>
        <div v-else class="flex flex-col items-center py-8 border border-nb rounded-xl bg-surface">
          <div class="w-14 h-14 rounded-none bg-[#06d6a0] border-2 border-nb flex items-center justify-center mb-3">
            <NIcon size="28" color="#000"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-sm font-bold text-nb mb-3">暂无可用设备</p>
          <NButton type="primary" size="small" @click="router.push('/labs')">浏览实验室</NButton>
        </div>
      </section>
    </NSpin>

    <aside class="flex items-center gap-3 rounded-xl bg-surface-alt p-4 text-sm text-nb-secondary">
      <NIcon size="20"><InformationCircleOutline /></NIcon>
      请按时使用和归还设备。如需取消预约，请先确认该设备的取消时限。
    </aside>
  </div>
</template>
