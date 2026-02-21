<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { NCard, NSelect, NSpin } from 'naive-ui'
import { getRealtimeStatus } from '@/api/modules/usage'
import { getLabList } from '@/api/modules/lab'
import { useRealtime } from '@/composables/useRealtime'
import type { EquipmentRealtimeStatus } from '@/api/types/usage'
import EquipmentStatusGrid from '@/components/equipment/EquipmentStatusGrid.vue'

const loading = ref(true)
const statusList = ref<EquipmentRealtimeStatus[]>([])
const selectedLab = ref<number | null>(null)
const labOptions = ref<{ label: string; value: number }[]>([])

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

async function fetchData() {
  loading.value = true
  try {
    const { data } = await getRealtimeStatus(selectedLab.value ?? undefined)
    statusList.value = data.data
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const labRes = await getLabList({ page: 1, size: 100 })
    labOptions.value = labRes.data.data.records.map((l) => ({ label: l.name, value: l.id }))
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
  }
})

onUnmounted(() => {
  stopPolling()
  disconnect()
})

function handleLabChange() {
  fetchData()
}

const statusSummary = ref({ available: 0, inUse: 0, maintenance: 0, total: 0 })
watch(statusList, (list) => {
  statusSummary.value = {
    available: list.filter((i) => i.status === 'available').length,
    inUse: list.filter((i) => i.status === 'in-use').length,
    maintenance: list.filter((i) => i.status === 'maintenance' || i.status === 'locked').length,
    total: list.length,
  }
}, { immediate: true })
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <div>
        <h1 class="text-2xl font-bold text-gray-900">设备使用状态</h1>
        <div class="flex items-center gap-2 mt-1">
          <span class="inline-flex items-center gap-1 text-xs text-gray-500">
            <span class="w-2 h-2 rounded-full" :class="connected ? 'bg-emerald-500' : 'bg-gray-300'" />
            {{ connected ? '实时连接中' : '离线模式' }}
          </span>
        </div>
      </div>
      <NSelect
        v-model:value="selectedLab"
        :options="labOptions"
        placeholder="全部实验室"
        clearable
        class="w-48"
        @update:value="handleLabChange"
      />
    </div>

    <div class="grid grid-cols-4 gap-4">
      <NCard size="small" class="text-center">
        <div class="text-2xl font-bold text-gray-900">{{ statusSummary.total }}</div>
        <div class="text-xs text-gray-500">设备总数</div>
      </NCard>
      <NCard size="small" class="text-center border-l-4 border-emerald-400">
        <div class="text-2xl font-bold text-emerald-600">{{ statusSummary.available }}</div>
        <div class="text-xs text-gray-500">空闲可用</div>
      </NCard>
      <NCard size="small" class="text-center border-l-4 border-rose-400">
        <div class="text-2xl font-bold text-rose-600">{{ statusSummary.inUse }}</div>
        <div class="text-xs text-gray-500">使用中</div>
      </NCard>
      <NCard size="small" class="text-center border-l-4 border-amber-400">
        <div class="text-2xl font-bold text-amber-600">{{ statusSummary.maintenance }}</div>
        <div class="text-xs text-gray-500">维护/锁定</div>
      </NCard>
    </div>

    <NSpin :show="loading">
      <EquipmentStatusGrid :items="statusList" />
    </NSpin>
  </div>
</template>
