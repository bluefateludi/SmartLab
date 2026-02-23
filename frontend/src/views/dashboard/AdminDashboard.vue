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
import { getPendingReviews } from '@/api/modules/review'
import { getEquipmentList } from '@/api/modules/equipment'
import { getReservationList } from '@/api/modules/reservation'
import { getUserList } from '@/api/modules/user'
import { useAuthStore } from '@/stores/auth'
import { formatDate, getRelativeTime } from '@/utils/date'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import type { ReservationStatus } from '@/api/types/reservation'
import type { EquipmentStatus } from '@/api/types/equipment'

const router = useRouter()
const authStore = useAuthStore()

useScrollAnimation()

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
const { data: reviewResponse, isLoading: reviewLoading, isError: reviewError } = useQuery({
  queryKey: ['dashboard', 'admin', 'pendingReviews'],
  queryFn: () => getPendingReviews({ page: 1, size: 5 }),
})

const { data: equipResponse, isLoading: equipLoading, isError: equipError } = useQuery({
  queryKey: ['dashboard', 'admin', 'equipment'],
  queryFn: () => getEquipmentList({ page: 1, size: 200 }),
})

const { data: reservationResponse, isLoading: reservationLoading, isError: reservationError } = useQuery({
  queryKey: ['dashboard', 'admin', 'todayReservations', todayStr],
  queryFn: () => getReservationList({ dateFrom: todayStr.value, dateTo: todayStr.value, page: 1, size: 20 }),
})

const { data: userResponse, isLoading: userLoading, isError: userError } = useQuery({
  queryKey: ['dashboard', 'admin', 'users'],
  queryFn: () => getUserList({ page: 1, size: 1 }),
})

// -- Computed data --
const pendingReviewCount = computed(() => reviewResponse.value?.data?.data?.total ?? 0)
const reviewRecords = computed(() => reviewResponse.value?.data?.data?.records ?? [])

const totalEquipment = computed(() => equipResponse.value?.data?.data?.total ?? 0)
const equipmentRecords = computed(() => equipResponse.value?.data?.data?.records ?? [])

const todayReservationCount = computed(() => reservationResponse.value?.data?.data?.total ?? 0)
const todayReservationRecords = computed(() => reservationResponse.value?.data?.data?.records ?? [])

const totalUsers = computed(() => userResponse.value?.data?.data?.total ?? 0)

const isLoading = computed(() => reviewLoading.value || equipLoading.value || reservationLoading.value || userLoading.value)
const hasError = computed(() => reviewError.value || equipError.value || reservationError.value || userError.value)

// -- Equipment status distribution --
const equipmentStatusCounts = computed(() => {
  const counts: Record<EquipmentStatus, number> = {
    'available': 0,
    'in-use': 0,
    'maintenance': 0,
    'scrapped': 0,
  }
  equipmentRecords.value.forEach((e) => {
    if (e.status in counts) {
      counts[e.status]++
    }
  })
  return counts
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
  { label: '预约审核', desc: '处理待审核预约', icon: CheckmarkDoneOutline, route: '/admin/reviews', color: 'bg-amber-50 text-amber-600' },
  { label: '添加设备', desc: '录入新设备信息', icon: AddOutline, route: '/admin/equipment/create', color: 'bg-emerald-50 text-emerald-600' },
  { label: '实验室管理', desc: '管理实验室信息', icon: FlaskOutline, route: '/admin/labs', color: 'bg-blue-50 text-blue-600' },
  { label: '预约规则', desc: '配置预约规则', icon: SettingsOutline, route: '/admin/rules', color: 'bg-purple-50 text-purple-600' },
  { label: '设备状态', desc: '实时设备监控', icon: PulseOutline, route: '/admin/usage', color: 'bg-rose-50 text-rose-600' },
  { label: '用户管理', desc: '管理系统用户', icon: PeopleOutline, route: '/admin/users', color: 'bg-cyan-50 text-cyan-600' },
]

function getUserInitial(name: string): string {
  return name ? name.charAt(0) : '?'
}
</script>

<template>
  <div class="min-h-screen p-4 lg:p-8 space-y-6">
    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center min-h-[60vh]">
      <NSpin size="large" />
    </div>

    <!-- Error State -->
    <NResult v-else-if="hasError" status="error" title="数据加载失败" description="请检查网络连接后刷新页面" />

    <template v-else>
      <!-- Section 1: Welcome Header -->
      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-8 animate-fade-in-up">
        <div class="flex items-center justify-between">
          <div>
            <h1 class="text-2xl lg:text-3xl font-bold text-gray-900 tracking-tight">
              {{ greeting }}，{{ authStore.user?.realName ?? '管理员' }}
            </h1>
            <p class="mt-2 text-gray-500 text-base">
              欢迎回到管理控制台，以下是今日概览
            </p>
          </div>
          <div class="hidden sm:flex items-center gap-4">
            <span class="text-sm text-gray-500">{{ displayDate }}</span>
            <div class="w-14 h-14 rounded-2xl bg-emerald-500 text-white flex flex-col items-center justify-center shadow-sm">
              <span class="text-xs font-medium leading-none">{{ displayMonth }}</span>
              <span class="text-lg font-bold leading-tight">{{ displayDay }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Section 2: Quick Stats Row -->
      <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <!-- Pending Reviews -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-1">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-sm text-gray-500">待审核</p>
              <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ pendingReviewCount }}</p>
            </div>
            <div class="w-12 h-12 rounded-2xl bg-amber-50 flex items-center justify-center">
              <NIcon :component="CheckmarkDoneOutline" :size="24" class="text-amber-500" />
            </div>
          </div>
        </div>

        <!-- Total Equipment -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-2">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-sm text-gray-500">设备总数</p>
              <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalEquipment }}</p>
            </div>
            <div class="w-12 h-12 rounded-2xl bg-emerald-50 flex items-center justify-center">
              <NIcon :component="HardwareChipOutline" :size="24" class="text-emerald-500" />
            </div>
          </div>
        </div>

        <!-- Today Reservations -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-3">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-sm text-gray-500">今日预约</p>
              <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ todayReservationCount }}</p>
            </div>
            <div class="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center">
              <NIcon :component="CalendarOutline" :size="24" class="text-blue-500" />
            </div>
          </div>
        </div>

        <!-- Registered Users -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-4">
          <div class="flex items-start justify-between">
            <div>
              <p class="text-sm text-gray-500">注册用户</p>
              <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalUsers }}</p>
            </div>
            <div class="w-12 h-12 rounded-2xl bg-purple-50 flex items-center justify-center">
              <NIcon :component="PeopleOutline" :size="24" class="text-purple-500" />
            </div>
          </div>
        </div>
      </div>

      <!-- Section 3: Pending Review Alert -->
      <div
        v-if="pendingReviewCount > 0"
        class="bg-amber-50/80 backdrop-blur-xl border border-amber-100 rounded-3xl p-6 flex items-center justify-between animate-fade-in-up stagger-5"
      >
        <div class="flex items-center gap-4">
          <div class="w-12 h-12 rounded-2xl bg-amber-100 flex items-center justify-center animate-gentle-pulse">
            <NIcon :component="AlertCircleOutline" :size="24" class="text-amber-600" />
          </div>
          <div>
            <p class="font-semibold text-amber-900">{{ pendingReviewCount }} 条预约待审核</p>
            <p class="text-sm text-amber-700 mt-0.5">请及时处理，避免影响用户体验</p>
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
      <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 scroll-reveal">
        <!-- Left: Equipment Status Donut Chart -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-6">设备状态分布</h2>

          <div class="flex justify-center mb-6">
            <div class="relative w-48 h-48">
              <div
                class="w-full h-full rounded-full animate-ring-draw"
                :style="donutStyle"
              />
              <div class="absolute inset-0 flex items-center justify-center">
                <div class="w-28 h-28 rounded-full bg-white flex flex-col items-center justify-center shadow-inner">
                  <span class="text-3xl font-bold text-gray-900">{{ totalEquipment }}</span>
                  <span class="text-xs text-gray-500">总设备</span>
                </div>
              </div>
            </div>
          </div>

          <div class="grid grid-cols-2 gap-3">
            <div
              v-for="status in (['available', 'in-use', 'maintenance', 'scrapped'] as EquipmentStatus[])"
              :key="status"
              class="flex items-center gap-2 px-3 py-2 rounded-xl bg-gray-50/50"
            >
              <span
                class="w-3 h-3 rounded-full flex-shrink-0"
                :style="{ backgroundColor: statusColors[status] }"
              />
              <span class="text-sm text-gray-600">{{ statusLabels[status] }}</span>
              <span class="text-sm font-semibold text-gray-900 ml-auto">{{ equipmentStatusCounts[status] }}</span>
            </div>
          </div>
        </div>

        <!-- Right: Today's Schedule Timeline -->
        <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6">
          <h2 class="text-lg font-semibold text-gray-900 mb-6">今日日程</h2>

          <div v-if="todayReservationRecords.length === 0" class="flex flex-col items-center justify-center py-12 text-gray-400">
            <NIcon :component="CalendarOutline" :size="48" class="mb-3 opacity-50" />
            <p class="text-sm">今日暂无预约安排</p>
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
                <span class="text-sm font-medium text-gray-900">{{ reservation.startTime }}</span>
              </div>
              <!-- Dot + Line -->
              <div class="flex flex-col items-center">
                <div
                  class="w-3 h-3 rounded-full flex-shrink-0 mt-1.5"
                  :class="{
                    'bg-emerald-500': reservation.status === 'approved' || reservation.status === 'completed',
                    'bg-amber-500': reservation.status === 'pending',
                    'bg-rose-500': reservation.status === 'rejected',
                    'bg-blue-500': reservation.status === 'in-use',
                    'bg-gray-400': reservation.status === 'cancelled',
                  }"
                />
                <div
                  v-if="idx < todayReservationRecords.length - 1"
                  class="w-px flex-1 min-h-6 bg-gray-200 my-1"
                />
              </div>
              <!-- Content Card -->
              <div class="flex-1 pb-4">
                <p class="text-sm font-medium text-gray-900">{{ reservation.equipmentName }}</p>
                <p class="text-xs text-gray-500 mt-0.5">
                  {{ reservation.startTime }} - {{ reservation.endTime }} | {{ reservation.userName }}
                </p>
                <NTag :type="statusTagType(reservation.status)" size="small" class="mt-1.5" :bordered="false">
                  {{ statusLabel(reservation.status) }}
                </NTag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Section 5: Recent Activity Feed -->
      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 scroll-reveal">
        <h2 class="text-lg font-semibold text-gray-900 mb-4">近期动态</h2>

        <div v-if="recentActivity.length === 0" class="text-center py-8 text-gray-400 text-sm">
          暂无最近动态
        </div>

        <div v-else class="divide-y divide-gray-100">
          <div
            v-for="(item, idx) in recentActivity"
            :key="item.id"
            class="flex items-center gap-4 py-3 animate-fade-in-up"
            :class="`stagger-${idx + 1}`"
          >
            <!-- User Avatar -->
            <div class="w-10 h-10 rounded-full bg-gradient-to-br from-emerald-400 to-emerald-600 flex items-center justify-center flex-shrink-0">
              <span class="text-sm font-semibold text-white">{{ getUserInitial(item.userName) }}</span>
            </div>
            <!-- Description -->
            <div class="flex-1 min-w-0">
              <p class="text-sm text-gray-900">
                <span class="font-medium">{{ item.userName }}</span>
                <span class="text-gray-500">
                  {{ ' ' }}申请预约{{ ' ' }}
                  <span class="font-medium text-gray-700">{{ item.equipmentName }}</span>
                </span>
              </p>
              <p class="text-xs text-gray-400 mt-0.5">{{ item.date }} {{ item.startTime }}-{{ item.endTime }}</p>
            </div>
            <!-- Status Tag -->
            <NTag :type="statusTagType(item.status)" size="small" :bordered="false">
              {{ statusLabel(item.status) }}
            </NTag>
            <!-- Relative Time -->
            <span class="text-xs text-gray-400 flex-shrink-0 w-16 text-right hidden sm:block">{{ getRelativeTime(item.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- Section 6: Quick Actions Grid -->
      <div class="scroll-reveal">
        <h2 class="text-lg font-semibold text-gray-900 mb-4">快捷操作</h2>
        <div class="grid grid-cols-2 lg:grid-cols-3 gap-4">
          <div
            v-for="(action, idx) in quickActions"
            :key="action.label"
            class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 cursor-pointer card-hover-lift btn-press animate-fade-in-up"
            :class="`stagger-${idx + 1}`"
            @click="router.push(action.route)"
          >
            <div class="w-12 h-12 rounded-2xl flex items-center justify-center mb-3" :class="action.color">
              <NIcon :component="action.icon" :size="24" />
            </div>
            <p class="font-semibold text-gray-900">{{ action.label }}</p>
            <p class="text-sm text-gray-500 mt-0.5">{{ action.desc }}</p>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
