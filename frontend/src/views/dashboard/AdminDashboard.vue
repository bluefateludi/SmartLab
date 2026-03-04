<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { NIcon, NButton, NTag, NSpin, NResult } from 'naive-ui'
import {
  CheckmarkDoneOutline,
  HardwareChipOutline,
  CalendarOutline,
  PeopleOutline,
  AddOutline,
  AlertCircleOutline,
  ChevronForwardOutline,
  FlaskOutline,
  SettingsOutline,
  PulseOutline,
} from '@vicons/ionicons5'
import { getDashboardStatistics } from '@/api/modules/dashboard'
import { getPendingReviews } from '@/api/modules/review'
import { getReservationList } from '@/api/modules/reservation'
import { useAuthStore } from '@/stores/auth'
import { formatDate, getRelativeTime } from '@/utils/date'
import type { ReservationStatus } from '@/api/types/reservation'
import type { EquipmentStatus } from '@/api/types/equipment'

const router = useRouter()
const authStore = useAuthStore()

// -- Clock & date state --
const currentTime = ref(new Date())
let clockTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  clockTimer = setInterval(() => {
    currentTime.value = new Date()
  }, 1000)
})

onUnmounted(() => {
  if (clockTimer) {
    clearInterval(clockTimer)
    clockTimer = null
  }
})

const greeting = computed(() => {
  const hour = currentTime.value.getHours()
  if (hour < 12) return '早上好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const displayDate = computed(() => {
  const d = currentTime.value
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const month = d.getMonth() + 1
  const day = d.getDate()
  return `${month}月${day}日 ${weekdays[d.getDay()]}`
})

const displayDay = computed(() => String(currentTime.value.getDate()))

const displayMonth = computed(() => {
  const months = ['一月', '二月', '三月', '四月', '五月', '六月', '七月', '八月', '九月', '十月', '十一月', '十二月']
  return months[currentTime.value.getMonth()]
})

const todayStr = computed(() => formatDate(currentTime.value, 'YYYY-MM-DD'))

// -- Data queries --
const { data: statsResponse, isLoading: statsLoading, isError: statsError } = useQuery({
  queryKey: ['dashboard', 'admin', 'statistics'],
  queryFn: () => getDashboardStatistics(),
})

const { data: reviewResponse, isLoading: reviewLoading, isError: reviewError } = useQuery({
  queryKey: ['dashboard', 'admin', 'pendingReviews'],
  queryFn: () => getPendingReviews({ page: 1, size: 5 }),
})

const { data: reservationResponse, isLoading: reservationLoading, isError: reservationError } = useQuery({
  queryKey: ['dashboard', 'admin', 'todayReservations', todayStr],
  queryFn: () => getReservationList({ dateFrom: todayStr.value, dateTo: todayStr.value, page: 1, size: 20 }),
})

// -- Computed data from dashboard statistics API --
const stats = computed(() => statsResponse.value?.data?.data)
const pendingReviewCount = computed(() => stats.value?.pendingReviews ?? 0)
const totalEquipment = computed(() => stats.value?.totalEquipment ?? 0)
const todayReservationCount = computed(() => stats.value?.todayReservations ?? 0)
const totalUsers = computed(() => stats.value?.totalUsers ?? 0)

const reviewRecords = computed(() => reviewResponse.value?.data?.data?.records ?? [])
const todayReservationRecords = computed(() => reservationResponse.value?.data?.data?.records ?? [])

const isLoading = computed(() => statsLoading.value || reviewLoading.value || reservationLoading.value)
const hasError = computed(() => statsError.value || reviewError.value || reservationError.value)

// -- Equipment status distribution (from dashboard API) --
const equipmentStatusCounts = computed(() => {
  const apiStatus = stats.value?.equipmentByStatus ?? {}
  return {
    'available': apiStatus['available'] ?? 0,
    'in-use': apiStatus['in-use'] ?? 0,
    'maintenance': apiStatus['maintenance'] ?? 0,
    'scrapped': apiStatus['scrapped'] ?? 0,
  } as Record<EquipmentStatus, number>
})

const statusLabels: Record<EquipmentStatus, string> = {
  'available': '可用',
  'in-use': '使用中',
  'maintenance': '维修中',
  'scrapped': '已报废',
}

const statusColors: Record<EquipmentStatus, string> = {
  'available': '#10B981',
  'in-use': '#F43F5E',
  'maintenance': '#F59E0B',
  'scrapped': '#9CA3AF',
}

const donutStyle = computed(() => {
  const total = totalEquipment.value || 1
  const available = equipmentStatusCounts.value['available']
  const inUse = equipmentStatusCounts.value['in-use']
  const maintenance = equipmentStatusCounts.value['maintenance']

  const pAvailable = (available / total) * 100
  const pInUse = (inUse / total) * 100
  const pMaintenance = (maintenance / total) * 100

  const s1 = pAvailable
  const s2 = s1 + pInUse
  const s3 = s2 + pMaintenance

  return {
    background: `conic-gradient(
      ${statusColors['available']} 0% ${s1}%,
      ${statusColors['in-use']} ${s1}% ${s2}%,
      ${statusColors['maintenance']} ${s2}% ${s3}%,
      ${statusColors['scrapped']} ${s3}% 100%
    )`,
  }
})

// -- Recent activity (from pending reviews sorted by createdAt desc, first 5) --
const recentActivity = computed(() => {
  return [...reviewRecords.value]
    .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
    .slice(0, 5)
})

// -- Status tag mapping --
const statusTagType = (status: ReservationStatus): 'warning' | 'success' | 'error' | 'default' | 'info' => {
  const map: Record<ReservationStatus, 'warning' | 'success' | 'error' | 'default' | 'info'> = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'error',
    'cancelled': 'default',
    'completed': 'info',
    'in-use': 'success',
  }
  return map[status] ?? 'default'
}

const statusLabel = (status: ReservationStatus): string => {
  const map: Record<ReservationStatus, string> = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝',
    'cancelled': '已取消',
    'completed': '已完成',
    'in-use': '使用中',
  }
  return map[status] ?? status
}

// -- Quick actions --
const quickActions = [
  { label: '预约审核', desc: '处理待审核预约', icon: CheckmarkDoneOutline, route: '/admin/reviews', color: 'bg-[#ffbe0b] text-black' },
  { label: '添加设备', desc: '录入新设备信息', icon: AddOutline, route: '/admin/equipment/create', color: 'bg-[#06d6a0] text-black' },
  { label: '实验室管理', desc: '管理实验室信息', icon: FlaskOutline, route: '/admin/labs', color: 'bg-[#00b4d8] text-black' },
  { label: '预约规则', desc: '配置预约规则', icon: SettingsOutline, route: '/admin/rules', color: 'bg-[#8338ec] text-white' },
  { label: '设备状态', desc: '实时设备监控', icon: PulseOutline, route: '/admin/usage', color: 'bg-[#ff006e] text-white' },
  { label: '用户管理', desc: '管理系统用户', icon: PeopleOutline, route: '/admin/users', color: 'bg-[#00b4d8] text-black' },
]

function getUserInitial(name: string): string {
  return name ? name.charAt(0) : '?'
}
</script>

<template>
  <div class="p-4 lg:p-8 space-y-6 font-mono">
    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center min-h-[60vh]">
      <NSpin size="large" />
    </div>

    <!-- Error State -->
    <NResult v-else-if="hasError" status="error" title="数据加载失败" description="请检查网络连接后刷新页面" />

    <template v-else>
      <!-- Section 1: Welcome Header -->
      <div class="bg-[#ffbe0b] border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-6 md:p-8 animate-fade-in-up">
        <div class="flex items-center justify-between">
          <div>
            <h1 class="text-2xl md:text-4xl font-black uppercase text-black tracking-tight">
              {{ greeting }}，{{ authStore.user?.realName ?? '管理员' }}
            </h1>
            <p class="mt-2 text-black/70 text-sm md:text-base font-mono">
              欢迎回到管理控制台，以下是今日概览
            </p>
          </div>
          <div class="hidden sm:flex items-center gap-4">
            <span class="text-sm font-bold text-black/70">{{ displayDate }}</span>
            <div class="w-14 h-14 rounded-none bg-black text-[#ffbe0b] flex flex-col items-center justify-center border-2 border-nb">
              <span class="text-xs font-black leading-none uppercase">{{ displayMonth }}</span>
              <span class="text-lg font-black leading-tight">{{ displayDay }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Section 2: Quick Stats Row -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4 md:gap-6">
        <!-- Pending Reviews -->
        <div class="bg-[#ff006e] border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[-1deg]">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-xs md:text-sm font-bold text-black/80 uppercase">待审核</p>
              <p class="text-3xl md:text-5xl font-black text-black mt-1">{{ pendingReviewCount }}</p>
            </div>
            <div class="w-10 h-10 md:w-12 md:h-12 rounded-none bg-black flex items-center justify-center">
              <NIcon :component="CheckmarkDoneOutline" :size="24" class="text-[#ff006e]" />
            </div>
          </div>
        </div>

        <!-- Total Equipment -->
        <div class="bg-[#06d6a0] border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[1deg]">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-xs md:text-sm font-bold text-black/80 uppercase">设备总数</p>
              <p class="text-3xl md:text-5xl font-black text-black mt-1">{{ totalEquipment }}</p>
            </div>
            <div class="w-10 h-10 md:w-12 md:h-12 rounded-none bg-black flex items-center justify-center">
              <NIcon :component="HardwareChipOutline" :size="24" class="text-[#06d6a0]" />
            </div>
          </div>
        </div>

        <!-- Today Reservations -->
        <div class="bg-[#00b4d8] border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[-1deg]">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-xs md:text-sm font-bold text-black/80 uppercase">今日预约</p>
              <p class="text-3xl md:text-5xl font-black text-black mt-1">{{ todayReservationCount }}</p>
            </div>
            <div class="w-10 h-10 md:w-12 md:h-12 rounded-none bg-black flex items-center justify-center">
              <NIcon :component="CalendarOutline" :size="24" class="text-[#00b4d8]" />
            </div>
          </div>
        </div>

        <!-- Registered Users -->
        <div class="bg-[#8338ec] border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all rotate-[1deg]">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-xs md:text-sm font-bold text-white/90 uppercase">注册用户</p>
              <p class="text-3xl md:text-5xl font-black text-white mt-1">{{ totalUsers }}</p>
            </div>
            <div class="w-10 h-10 md:w-12 md:h-12 rounded-none bg-black flex items-center justify-center">
              <NIcon :component="PeopleOutline" :size="24" class="text-[#8338ec]" />
            </div>
          </div>
        </div>
      </div>

      <!-- Section 3: Pending Review Alert -->
      <div
        v-if="pendingReviewCount > 0"
        class="bg-[#ffbe0b] border-2 md:border-4 border-nb nb-shadow-4 rounded-none p-4 md:p-6 flex items-center justify-between animate-fade-in-up"
      >
        <div class="flex items-center gap-4">
          <div class="w-10 h-10 md:w-12 md:h-12 rounded-none bg-black flex items-center justify-center">
            <NIcon :component="AlertCircleOutline" :size="24" class="text-[#ffbe0b]" />
          </div>
          <div>
            <p class="font-black text-black uppercase">{{ pendingReviewCount }} 条预约待审核</p>
            <p class="text-sm text-black/70 mt-0.5 font-mono">请及时处理，避免影响用户体验</p>
          </div>
        </div>
        <NButton type="warning" secondary @click="router.push('/admin/reviews')">
          立即处理
          <template #icon>
            <NIcon :component="ChevronForwardOutline" />
          </template>
        </NButton>
      </div>

      <!-- Section 4: Two-Column Content Grid -->
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-4 md:gap-6">
        <!-- Left: Equipment Status Donut Chart -->
        <div class="bg-surface border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6">
          <h2 class="text-base md:text-lg font-black text-nb uppercase mb-6">设备状态分布</h2>

          <div class="flex justify-center mb-6">
            <div class="relative w-48 h-48">
              <div
                class="w-full h-full rounded-none border-2 md:border-4 border-nb animate-ring-draw"
                :style="donutStyle"
              />
              <div class="absolute inset-0 flex items-center justify-center">
                <div class="w-28 h-28 rounded-none bg-surface border-2 border-nb flex flex-col items-center justify-center">
                  <span class="text-3xl font-black text-nb">{{ totalEquipment }}</span>
                  <span class="text-xs font-bold text-nb-secondary uppercase">总设备</span>
                </div>
              </div>
            </div>
          </div>

          <div class="grid grid-cols-2 gap-3">
            <div
              v-for="status in (['available', 'in-use', 'maintenance', 'scrapped'] as EquipmentStatus[])"
              :key="status"
              class="flex items-center gap-2 px-3 py-2 rounded-none border-2 border-nb bg-surface"
            >
              <span
                class="w-3 h-3 rounded-none flex-shrink-0 border border-nb"
                :style="{ backgroundColor: statusColors[status] }"
              />
              <span class="text-xs md:text-sm font-bold text-nb">{{ statusLabels[status] }}</span>
              <span class="text-xs md:text-sm font-black text-nb ml-auto">{{ equipmentStatusCounts[status] }}</span>
            </div>
          </div>
        </div>

        <!-- Right: Today's Schedule Timeline -->
        <div class="bg-surface border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6">
          <h2 class="text-base md:text-lg font-black text-nb uppercase mb-6">今日日程</h2>

          <div v-if="todayReservationRecords.length === 0" class="flex flex-col items-center justify-center py-12 text-nb-secondary">
            <NIcon :component="CalendarOutline" :size="48" class="mb-3 opacity-50" />
            <p class="text-sm font-bold">今日暂无预约安排</p>
          </div>

          <div v-else class="space-y-0 max-h-80 overflow-y-auto pr-1">
            <div
              v-for="(reservation, idx) in todayReservationRecords"
              :key="reservation.id"
              class="flex gap-4 animate-fade-in-up"
              :class="`stagger-${idx + 1}`"
            >
              <!-- Time Column -->
              <div class="w-16 flex-shrink-0 text-right pt-0.5">
                <span class="text-sm font-black text-nb">{{ reservation.startTime }}</span>
              </div>
              <!-- Dot + Line -->
              <div class="flex flex-col items-center">
                <div
                  class="w-3 h-3 rounded-none border-2 border-nb flex-shrink-0 mt-1.5"
                  :class="{
                    'bg-[#06d6a0]': reservation.status === 'approved' || reservation.status === 'completed',
                    'bg-[#ffbe0b]': reservation.status === 'pending',
                    'bg-[#ff006e]': reservation.status === 'rejected',
                    'bg-[#00b4d8]': reservation.status === 'in-use',
                    'bg-black/30': reservation.status === 'cancelled',
                  }"
                />
                <div
                  v-if="idx < todayReservationRecords.length - 1"
                  class="w-0.5 flex-1 min-h-6 bg-nb my-1"
                />
              </div>
              <!-- Content Card -->
              <div class="flex-1 pb-4">
                <div class="border-2 border-nb rounded-none p-3 bg-surface">
                  <div class="flex items-center justify-between gap-2">
                    <p class="text-sm font-black text-nb">{{ reservation.equipmentName }}</p>
                    <NTag :type="statusTagType(reservation.status)" size="small" :bordered="false">
                      {{ statusLabel(reservation.status) }}
                    </NTag>
                  </div>
                  <div class="flex items-center gap-3 mt-1.5 text-xs text-nb-secondary font-mono flex-wrap">
                    <span>{{ reservation.startTime }} - {{ reservation.endTime }}</span>
                    <span class="border-l border-nb pl-3">{{ reservation.labName }}</span>
                    <span class="border-l border-nb pl-3">{{ reservation.userName }}</span>
                    <span v-if="reservation.participants" class="border-l border-nb pl-3">{{ reservation.participants }}人参与</span>
                  </div>
                  <p v-if="reservation.purpose" class="text-xs text-nb-secondary/70 mt-1.5 font-mono">
                    用途：{{ reservation.purpose }}
                  </p>
                  <p v-if="reservation.remark" class="text-xs text-nb-secondary/70 mt-1 font-mono truncate">
                    备注：{{ reservation.remark }}
                  </p>
                  <p v-if="reservation.reviewerName" class="text-xs text-nb-secondary/70 mt-1 font-mono">
                    审核人：{{ reservation.reviewerName }}
                    <span v-if="reservation.reviewComment"> · {{ reservation.reviewComment }}</span>
                  </p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Section 5: Recent Activity Feed -->
      <div class="bg-surface border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6">
        <h2 class="text-base md:text-lg font-black text-nb uppercase mb-4">近期动态</h2>

        <div v-if="recentActivity.length === 0" class="text-center py-8 text-nb-secondary text-sm font-bold">
          暂无最近动态
        </div>

        <div v-else class="divide-y-2 divide-nb">
          <div
            v-for="(item, idx) in recentActivity"
            :key="item.id"
            class="flex items-center gap-4 py-3 animate-fade-in-up"
            :class="`stagger-${idx + 1}`"
          >
            <!-- User Avatar -->
            <div class="w-10 h-10 rounded-none bg-[#8338ec] border-2 border-nb flex items-center justify-center flex-shrink-0">
              <span class="text-sm font-black text-white">{{ getUserInitial(item.userName) }}</span>
            </div>
            <!-- Description -->
            <div class="flex-1 min-w-0">
              <p class="text-sm text-nb">
                <span class="font-black">{{ item.userName }}</span>
                <span class="text-nb-secondary font-mono">
                  {{ ' ' }}申请预约{{ ' ' }}
                  <span class="font-black text-nb">{{ item.equipmentName }}</span>
                </span>
              </p>
              <p class="text-xs text-nb-secondary mt-0.5 font-mono">{{ item.date }} {{ item.startTime }}-{{ item.endTime }}</p>
            </div>
            <!-- Status Tag -->
            <NTag :type="statusTagType(item.status)" size="small" :bordered="false">
              {{ statusLabel(item.status) }}
            </NTag>
            <!-- Relative Time -->
            <span class="text-xs text-nb-secondary font-bold flex-shrink-0 w-16 text-right hidden sm:block">{{ getRelativeTime(item.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- Section 6: Quick Actions Grid -->
      <div>
        <h2 class="text-base md:text-lg font-black text-nb uppercase mb-4">快捷操作</h2>
        <div class="grid grid-cols-2 lg:grid-cols-3 gap-4 md:gap-6">
          <div
            v-for="(action, idx) in quickActions"
            :key="action.label"
            class="border-2 md:border-4 border-nb nb-shadow-4 md:nb-shadow-6 rounded-none p-4 md:p-6 cursor-pointer hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all animate-fade-in-up"
            :class="[
              `stagger-${idx + 1}`,
              idx === 0 ? 'bg-[#ffbe0b]' : '',
              idx === 1 ? 'bg-[#06d6a0]' : '',
              idx === 2 ? 'bg-[#00b4d8]' : '',
              idx === 3 ? 'bg-[#8338ec]' : '',
              idx === 4 ? 'bg-[#ff006e]' : '',
              idx === 5 ? 'bg-[#ffbe0b]' : '',
            ]"
            @click="router.push(action.route)"
          >
            <div class="w-10 h-10 md:w-12 md:h-12 rounded-none border-2 border-nb bg-black flex items-center justify-center mb-3">
              <NIcon :component="action.icon" :size="24" class="text-white" />
            </div>
            <p class="font-black text-black uppercase">{{ action.label }}</p>
            <p class="text-xs md:text-sm text-black/70 mt-0.5 font-mono">{{ action.desc }}</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
