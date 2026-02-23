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
    <!-- Hero / Welcome Section -->
    <div class="bg-[#00b4d8] border-2 md:border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] md:shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] rounded-none p-4 md:p-6">
      <div class="flex items-center justify-between flex-wrap gap-4">
        <div>
          <h1 class="text-2xl md:text-4xl font-black uppercase text-black">
            {{ authStore.user?.realName ?? '同学' }}，你好！
          </h1>
          <p class="text-black/70 mt-1 font-mono text-sm md:text-base">欢迎使用校园实验室设备预约系统</p>
        </div>
        <div class="flex items-center gap-6">
          <div class="text-center">
            <div class="w-16 h-16 md:w-20 md:h-20 rounded-none border-2 md:border-4 border-black bg-white flex flex-col items-center justify-center">
              <span class="text-2xl md:text-3xl font-black text-black">{{ authStore.user?.creditScore ?? 100 }}</span>
              <span class="text-[10px] font-bold text-black/60 uppercase">积分</span>
            </div>
            <p class="text-xs text-black/70 mt-1 font-bold">信用积分</p>
          </div>
          <NButton type="primary" ghost class="!text-black !border-black !border-2 !rounded-none !font-black !uppercase !bg-[#ffbe0b] hover:!translate-x-[2px] hover:!translate-y-[2px] !transition-all !shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none" @click="router.push('/equipment')">
            <template #icon><NIcon><AddOutline /></NIcon></template>
            预约设备
          </NButton>
        </div>
      </div>
    </div>

    <!-- Stat Cards Row -->
    <div class="grid grid-cols-3 gap-4">
      <div class="animate-fade-in-up stagger-1 bg-[#ffbe0b] border-2 md:border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] md:shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] rounded-none p-3 md:p-4 flex items-center gap-3 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[-1deg]">
        <div class="w-10 h-10 rounded-none bg-black flex items-center justify-center text-[#ffbe0b]">
          <NIcon size="22"><CalendarOutline /></NIcon>
        </div>
        <div>
          <div class="text-2xl md:text-3xl font-black text-black">{{ reserveData?.total ?? 0 }}</div>
          <div class="text-xs font-bold text-black/70 uppercase">总预约数</div>
        </div>
      </div>
      <div class="animate-fade-in-up stagger-2 bg-[#ff006e] border-2 md:border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] md:shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] rounded-none p-3 md:p-4 flex items-center gap-3 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[1deg]">
        <div class="w-10 h-10 rounded-none bg-black flex items-center justify-center text-[#ff006e]">
          <NIcon size="22"><TimeOutline /></NIcon>
        </div>
        <div>
          <div class="text-2xl md:text-3xl font-black text-black">{{ pendingCount }}</div>
          <div class="text-xs font-bold text-black/70 uppercase">待审核</div>
        </div>
      </div>
      <div class="animate-fade-in-up stagger-3 bg-[#06d6a0] border-2 md:border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] md:shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] rounded-none p-3 md:p-4 flex items-center gap-3 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[-1deg]">
        <div class="w-10 h-10 rounded-none bg-black flex items-center justify-center text-[#06d6a0]">
          <NIcon size="22"><CheckmarkCircleOutline /></NIcon>
        </div>
        <div>
          <div class="text-2xl md:text-3xl font-black text-black">{{ approvedCount }}</div>
          <div class="text-xs font-bold text-black/70 uppercase">已通过</div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取数据，请稍后重试" />
      <section v-else>
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-base md:text-lg font-black text-black uppercase">
            <NIcon class="align-middle mr-1"><CalendarOutline /></NIcon>
            我的近期预约
          </h2>
          <NButton text type="primary" @click="router.push('/my-reservations')">查看全部</NButton>
        </div>
        <div v-if="myReservations.length" class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div v-for="(r, i) in myReservations" :key="r.id" class="animate-fade-in-up" :style="{ animationDelay: `${(i + 1) * 50}ms` }">
            <ReservationCard :reservation="r" @detail="handleReservationDetail" />
          </div>
        </div>
        <div v-else class="flex flex-col items-center py-8 border-2 md:border-4 border-black rounded-none bg-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-14 h-14 rounded-none bg-[#ffbe0b] border-2 border-black flex items-center justify-center mb-3">
            <NIcon size="28" color="#000"><CalendarOutline /></NIcon>
          </div>
          <p class="text-sm font-bold text-black mb-3">暂无预约记录</p>
          <NButton type="primary" size="small" @click="router.push('/equipment')">去预约设备</NButton>
        </div>
      </section>

      <section class="mt-5">
        <div class="flex items-center justify-between mb-4">
          <h2 class="text-base md:text-lg font-black text-black uppercase">推荐可用设备</h2>
          <NButton text type="primary" @click="router.push('/equipment')">浏览全部</NButton>
        </div>
        <div v-if="availableEquipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div v-for="(e, i) in availableEquipment" :key="e.id" class="animate-fade-in-up" :style="{ animationDelay: `${(i + 1) * 50}ms` }">
            <EquipmentCard :equipment="e" @book="handleBookEquipment" @detail="(id) => router.push(`/equipment/${id}`)" />
          </div>
        </div>
        <div v-else class="flex flex-col items-center py-8 border-2 md:border-4 border-black rounded-none bg-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-14 h-14 rounded-none bg-[#06d6a0] border-2 border-black flex items-center justify-center mb-3">
            <NIcon size="28" color="#000"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-sm font-bold text-black mb-3">暂无可用设备</p>
          <NButton type="primary" size="small" @click="router.push('/labs')">浏览实验室</NButton>
        </div>
      </section>
    </NSpin>

    <!-- Tips Banner -->
    <div class="animate-fade-in-up stagger-6 bg-[#8338ec] border-2 md:border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] rounded-none p-4 flex items-start gap-3 rotate-[0.5deg]">
      <div class="w-8 h-8 rounded-none bg-black flex items-center justify-center text-[#8338ec] shrink-0 mt-0.5">
        <NIcon size="18"><InformationCircleOutline /></NIcon>
      </div>
      <div class="text-sm">
        <p class="font-black text-white uppercase mb-1">使用提示</p>
        <p class="text-white/80 font-mono">保持良好的信用积分可享受更多预约权限。请按时使用已预约的设备，取消预约请提前操作。</p>
      </div>
    </div>
  </div>
</template>
