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
      color: '#00b4d8',
      bgColor: 'bg-[#00b4d8]',
      textColor: 'text-black',
      icon: HardwareChipOutline,
      dashOffset: 0,
    },
    {
      label: '空闲可用',
      count: s.available,
      percent: s.total ? Math.round((s.available / s.total) * 100) : 0,
      color: '#06d6a0',
      bgColor: 'bg-[#06d6a0]',
      textColor: 'text-black',
      icon: CheckmarkCircleOutline,
      dashOffset: getDashOffset(s.available, s.total),
    },
    {
      label: '使用中',
      count: s.inUse,
      percent: s.total ? Math.round((s.inUse / s.total) * 100) : 0,
      color: '#ff006e',
      bgColor: 'bg-[#ff006e]',
      textColor: 'text-white',
      icon: CloseCircleOutline,
      dashOffset: getDashOffset(s.inUse, s.total),
    },
    {
      label: '维护/锁定',
      count: s.maintenance,
      percent: s.total ? Math.round((s.maintenance / s.total) * 100) : 0,
      color: '#ffbe0b',
      bgColor: 'bg-[#ffbe0b]',
      textColor: 'text-black',
      icon: BuildOutline,
      dashOffset: getDashOffset(s.maintenance, s.total),
    },
  ]
})

// --- Scroll animation ---
useScrollAnimation()
</script>

<template>
  <div class="space-y-6 font-mono">
    <!-- A. Hero Banner -->
    <div class="bg-[#8338ec] border-4 border-black rounded-none p-8 relative overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="absolute -top-6 -right-6 w-32 h-32 border-4 border-black bg-[#ffbe0b] rotate-12" />
      <div class="absolute -bottom-4 -left-4 w-24 h-24 border-4 border-black bg-[#ff006e] -rotate-6" />

      <div class="relative z-10">
        <div class="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-4 mb-6">
          <div>
            <h1 class="text-2xl md:text-4xl font-black uppercase tracking-tight text-white">
              设备<span class="text-[#ffbe0b]">实时</span>状态
            </h1>
            <p class="mt-2 font-mono text-white/80 font-bold">
              共 <span class="text-[#ffbe0b] font-black text-lg">{{ statusSummary.total }}</span> 台设备，实时监控运行状态
            </p>
          </div>
        </div>

        <!-- Lab filter pills -->
        <div class="flex flex-wrap gap-2">
          <button
            class="rounded-none px-4 py-2 text-sm font-black uppercase transition-all border-4 border-black"
            :class="selectedLab === null
              ? 'bg-white text-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
              : 'bg-white/20 text-white border-white/60 hover:bg-white/30 shadow-[2px_2px_0px_0px_rgba(0,0,0,0.3)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
            @click="handleLabFilter(null)"
          >
            全部实验室
          </button>
          <button
            v-for="lab in labList"
            :key="lab.id"
            class="rounded-none px-4 py-2 text-sm font-black uppercase transition-all border-4 border-black"
            :class="selectedLab === lab.id
              ? 'bg-white text-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
              : 'bg-white/20 text-white border-white/60 hover:bg-white/30 shadow-[2px_2px_0px_0px_rgba(0,0,0,0.3)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]'"
            @click="handleLabFilter(lab.id)"
          >
            {{ lab.name }}
          </button>
        </div>
      </div>
    </div>

    <!-- B. Statistics Ring Cards -->
    <div class="scroll-reveal grid grid-cols-2 lg:grid-cols-4 gap-5">
      <div
        v-for="card in ringCards"
        :key="card.label"
        class="bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
      >
        <!-- SVG Progress Ring -->
        <div class="relative flex justify-center mb-4">
          <svg viewBox="0 0 100 100" class="w-24 h-24 -rotate-90">
            <circle
              cx="50" cy="50" r="42"
              fill="none"
              stroke="#000"
              stroke-width="8"
            />
            <circle
              cx="50" cy="50" r="42"
              fill="none"
              :stroke="card.color"
              stroke-width="8"
              stroke-linecap="butt"
              :stroke-dasharray="RING_CIRCUMFERENCE"
              :stroke-dashoffset="card.dashOffset"
              style="transition: stroke-dashoffset 1s cubic-bezier(0.16, 1, 0.3, 1)"
            />
          </svg>
          <div class="absolute inset-0 flex flex-col items-center justify-center">
            <span class="text-2xl font-black text-black">{{ card.count }}</span>
            <span class="text-[10px] font-bold text-black/60">{{ card.percent }}%</span>
          </div>
        </div>

        <!-- Icon + Label -->
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-none border-4 border-black flex items-center justify-center" :class="card.bgColor">
            <NIcon :component="card.icon" :size="20" :class="card.textColor" />
          </div>
          <span class="text-sm font-black uppercase text-black">{{ card.label }}</span>
        </div>
      </div>
    </div>

    <!-- C. Connection Status Bar -->
    <div class="scroll-reveal bg-white border-4 border-black rounded-none px-5 py-3 flex items-center justify-between shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
      <div class="flex items-center gap-3">
        <span
          class="w-3 h-3 rounded-none border-2 border-black"
          :class="connected ? 'bg-[#06d6a0] animate-pulse' : 'bg-[#ff006e]'"
        />
        <span class="text-sm font-bold font-mono text-black">
          {{ connected ? '实时连接中' : '离线轮询模式' }}
        </span>
      </div>
      <div class="flex items-center gap-3">
        <span v-if="lastUpdateTime" class="text-xs font-mono font-bold text-black/60">
          最后更新 {{ lastUpdateTime }}
        </span>
        <button
          class="w-9 h-9 rounded-none border-4 border-black flex items-center justify-center bg-[#ffbe0b] shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
          :class="{ 'animate-spin': isRefreshing }"
          @click="handleRefresh"
        >
          <NIcon :size="16" class="text-black"><RefreshOutline /></NIcon>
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
        <div class="w-20 h-20 rounded-none bg-[#00b4d8] border-4 border-black flex items-center justify-center mb-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <NIcon :size="36" color="#000"><PulseOutline /></NIcon>
        </div>
        <p class="text-base font-black uppercase text-black mb-2">暂无设备数据</p>
        <p class="text-sm font-mono font-bold text-black/60">
          当前没有设备状态信息，请检查设备是否已录入系统
        </p>
      </div>
    </NSpin>
  </div>
</template>
