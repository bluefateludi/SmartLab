<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { NIcon, NSpin } from 'naive-ui'
import {
  PulseOutline,
  RefreshOutline,
  HardwareChipOutline,
  CheckmarkCircleOutline,
  CloseCircleOutline,
  BuildOutline,
} from '@vicons/ionicons5'
import { getRealtimeStatus } from '@/api/modules/usage'
import { getLabList } from '@/api/modules/lab'
import { useRealtime } from '@/composables/useRealtime'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import type { EquipmentRealtimeStatus } from '@/api/types/usage'
import EquipmentStatusGrid from '@/components/equipment/EquipmentStatusGrid.vue'

// --- SSE & polling ---
const loading = ref(true)
const statusList = ref<EquipmentRealtimeStatus[]>([])
const selectedLab = ref<number | null>(null)
const labList = ref<{ id: number; name: string }[]>([])

const sseUrl = `${import.meta.env.VITE_API_BASE_URL}/usage/realtime/stream`
const { connected, data: sseData, disconnect } = useRealtime(sseUrl)

let pollTimer: ReturnType<typeof setInterval> | null = null

function startPolling() {
  if (pollTimer) return
  pollTimer = setInterval(fetchData, 15000)
}

function stopPolling() {
  if (!pollTimer) return
  clearInterval(pollTimer)
  pollTimer = null
}

const isRefreshing = ref(false)
const lastUpdateTime = ref('')

function updateTimestamp() {
  const now = new Date()
  const h = String(now.getHours()).padStart(2, '0')
  const m = String(now.getMinutes()).padStart(2, '0')
  const s = String(now.getSeconds()).padStart(2, '0')
  lastUpdateTime.value = `${h}:${m}:${s}`
}

async function fetchData() {
  loading.value = true
  try {
    const { data } = await getRealtimeStatus(selectedLab.value ?? undefined)
    statusList.value = data.data
    updateTimestamp()
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

async function handleRefresh() {
  isRefreshing.value = true
  await fetchData()
  setTimeout(() => { isRefreshing.value = false }, 600)
}

onMounted(async () => {
  try {
    const labRes = await getLabList({ page: 1, size: 100 })
    labList.value = labRes.data.data.records.map((l) => ({ id: l.id, name: l.name }))
  } catch {
    // API not available
  }
  fetchData()
})

watch(connected, (isConnected) => {
  if (isConnected) {
    stopPolling()
  } else {
    startPolling()
  }
}, { immediate: true })

watch(sseData, (newData) => {
  if (newData && Array.isArray(newData)) {
    statusList.value = newData as EquipmentRealtimeStatus[]
    updateTimestamp()
  }
})

onUnmounted(() => {
  stopPolling()
  disconnect()
})

function handleLabFilter(labId: number | null) {
  selectedLab.value = labId
  fetchData()
}

// --- Status summary ---
const statusSummary = computed(() => {
  const list = statusList.value
  return {
    available: list.filter((i) => i.status === 'available').length,
    inUse: list.filter((i) => i.status === 'in-use').length,
    maintenance: list.filter((i) => i.status === 'maintenance' || i.status === 'locked').length,
    total: list.length,
  }
})

// --- SVG Ring computations ---
const RING_CIRCUMFERENCE = 2 * Math.PI * 42 // radius=42

function getDashOffset(count: number, total: number): number {
  if (total === 0) return RING_CIRCUMFERENCE
  return RING_CIRCUMFERENCE * (1 - count / total)
}

const ringCards = computed(() => {
  const s = statusSummary.value
  return [
    {
      label: '设备总数',
      count: s.total,
      percent: 100,
      color: '#22C55E',
      bgColor: 'bg-green-50',
      textColor: 'text-green-600',
      icon: HardwareChipOutline,
      dashOffset: 0,
    },
    {
      label: '空闲可用',
      count: s.available,
      percent: s.total ? Math.round((s.available / s.total) * 100) : 0,
      color: '#10B981',
      bgColor: 'bg-emerald-50',
      textColor: 'text-emerald-600',
      icon: CheckmarkCircleOutline,
      dashOffset: getDashOffset(s.available, s.total),
    },
    {
      label: '使用中',
      count: s.inUse,
      percent: s.total ? Math.round((s.inUse / s.total) * 100) : 0,
      color: '#F43F5E',
      bgColor: 'bg-rose-50',
      textColor: 'text-rose-600',
      icon: CloseCircleOutline,
      dashOffset: getDashOffset(s.inUse, s.total),
    },
    {
      label: '维护/锁定',
      count: s.maintenance,
      percent: s.total ? Math.round((s.maintenance / s.total) * 100) : 0,
      color: '#F59E0B',
      bgColor: 'bg-amber-50',
      textColor: 'text-amber-600',
      icon: BuildOutline,
      dashOffset: getDashOffset(s.maintenance, s.total),
    },
  ]
})

// --- Scroll animation ---
useScrollAnimation()
</script>

<template>
  <div class="space-y-6">
    <!-- A. Hero Banner -->
    <div class="bg-gradient-to-r from-green-400 to-emerald-600 rounded-3xl p-8 relative overflow-hidden animate-fade-in-up">
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
      <div class="absolute -bottom-8 -left-8 w-32 h-32 bg-white/10 rounded-full" />
      <div class="absolute top-1/2 right-1/4 w-20 h-20 bg-white/5 rounded-full" />

      <div class="relative z-10">
        <div class="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4 mb-6">
          <div>
            <h1 class="text-3xl font-bold tracking-tight text-white">
              设备实时状态
            </h1>
            <p class="mt-2 text-white/70">
              共 {{ statusSummary.total }} 台设备，实时监控运行状态
            </p>
          </div>
        </div>

        <!-- Lab filter pills -->
        <div class="flex flex-wrap gap-2">
          <button
            class="rounded-full px-4 py-2 text-sm font-medium transition-all btn-press"
            :class="selectedLab === null
              ? 'bg-white text-emerald-600 shadow-md'
              : 'bg-white/20 text-white/80 hover:bg-white/30'"
            @click="handleLabFilter(null)"
          >
            全部实验室
          </button>
          <button
            v-for="lab in labList"
            :key="lab.id"
            class="rounded-full px-4 py-2 text-sm font-medium transition-all btn-press"
            :class="selectedLab === lab.id
              ? 'bg-white text-emerald-600 shadow-md'
              : 'bg-white/20 text-white/80 hover:bg-white/30'"
            @click="handleLabFilter(lab.id)"
          >
            {{ lab.name }}
          </button>
        </div>
      </div>
    </div>

    <!-- B. Statistics Ring Cards -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-5">
      <div
        v-for="(card, idx) in ringCards"
        :key="card.label"
        class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 card-hover-lift animate-fade-in-up"
        :class="`stagger-${idx + 1}`"
      >
        <!-- SVG Progress Ring -->
        <div class="relative flex justify-center mb-4">
          <svg viewBox="0 0 100 100" class="w-24 h-24 -rotate-90">
            <circle
              cx="50" cy="50" r="42"
              fill="none"
              stroke="#f3f4f6"
              stroke-width="6"
            />
            <circle
              cx="50" cy="50" r="42"
              fill="none"
              :stroke="card.color"
              stroke-width="6"
              stroke-linecap="round"
              :stroke-dasharray="RING_CIRCUMFERENCE"
              :stroke-dashoffset="card.dashOffset"
              style="transition: stroke-dashoffset 1s cubic-bezier(0.16, 1, 0.3, 1)"
            />
          </svg>
          <div class="absolute inset-0 flex flex-col items-center justify-center">
            <span class="text-2xl font-bold text-gray-900 animate-count-up">{{ card.count }}</span>
            <span class="text-[10px] text-gray-400">{{ card.percent }}%</span>
          </div>
        </div>

        <!-- Icon + Label -->
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl flex items-center justify-center" :class="card.bgColor">
            <NIcon :component="card.icon" :size="20" :class="card.textColor" />
          </div>
          <span class="text-sm text-gray-500 font-medium">{{ card.label }}</span>
        </div>
      </div>
    </div>

    <!-- C. Connection Status Bar -->
    <div class="glass-card rounded-2xl px-5 py-3 flex items-center justify-between animate-fade-in-up stagger-5">
      <div class="flex items-center gap-3">
        <span
          class="w-2.5 h-2.5 rounded-full"
          :class="connected ? 'bg-emerald-500 animate-status-breathe' : 'bg-gray-300'"
        />
        <span class="text-sm text-gray-600">
          {{ connected ? '实时连接中' : '离线轮询模式' }}
        </span>
      </div>
      <div class="flex items-center gap-3">
        <span v-if="lastUpdateTime" class="text-xs text-gray-400">
          最后更新 {{ lastUpdateTime }}
        </span>
        <button
          class="w-8 h-8 rounded-xl flex items-center justify-center hover:bg-gray-100 transition-colors btn-press"
          :class="{ 'animate-spin': isRefreshing }"
          @click="handleRefresh"
        >
          <NIcon :size="16" class="text-gray-500"><RefreshOutline /></NIcon>
        </button>
      </div>
    </div>

    <!-- D. Equipment Status Grid -->
    <NSpin :show="loading">
      <div class="scroll-reveal">
        <EquipmentStatusGrid v-if="statusList.length" :items="statusList" />
      </div>

      <!-- E. Empty State -->
      <div v-if="!loading && !statusList.length" class="py-20 flex flex-col items-center">
        <div class="w-20 h-20 rounded-3xl bg-green-50 flex items-center justify-center mb-4 animate-fade-in-scale">
          <NIcon :size="36" color="#22C55E"><PulseOutline /></NIcon>
        </div>
        <p class="text-base font-medium text-gray-900 mb-2">暂无设备数据</p>
        <p class="text-sm text-gray-400">
          当前没有设备状态信息，请检查设备是否已录入系统
        </p>
      </div>
    </NSpin>
  </div>
</template>
