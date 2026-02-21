<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NCard, NButton, NIcon, NDatePicker, NSpin, useMessage } from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { getEquipmentDetail } from '@/api/modules/equipment'
import { getTimeSlots } from '@/api/modules/reservation'
import type { Equipment } from '@/api/types/equipment'
import type { TimeSlot } from '@/api/types/reservation'
import StatusBadge from '@/components/common/StatusBadge.vue'
import TimeSlotGrid from '@/components/reservation/TimeSlotGrid.vue'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const loading = ref(true)
const equipment = ref<Equipment | null>(null)
const timeSlots = ref<TimeSlot[]>([])
const selectedSlots = ref<string[]>([])
const selectedDate = ref<number>(Date.now())

const equipmentId = computed(() => Number(route.params.equipmentId))
const dateStr = computed(() => new Date(selectedDate.value).toISOString().slice(0, 10))

function toMinutes(time: string): number {
  const [h, m] = time.split(':').map(Number)
  return h * 60 + m
}

function parseSlotKey(key: string) {
  const parts = key.split('-')
  return { start: parts[0], end: parts[1], startMin: toMinutes(parts[0]), endMin: toMinutes(parts[1]) }
}

const selectedTimeRange = computed(() => {
  if (selectedSlots.value.length === 0) return null
  const parsed = selectedSlots.value.map(parseSlotKey).sort((a, b) => a.startMin - b.startMin)
  for (let i = 1; i < parsed.length; i++) {
    if (parsed[i - 1].endMin !== parsed[i].startMin) return null
  }
  return { start: parsed[0].start, end: parsed[parsed.length - 1].end }
})

const hasGapSelection = computed(() => selectedSlots.value.length > 1 && !selectedTimeRange.value)

async function fetchData() {
  loading.value = true
  try {
    const [equipRes, slotRes] = await Promise.all([
      getEquipmentDetail(equipmentId.value),
      getTimeSlots(equipmentId.value, dateStr.value),
    ])
    equipment.value = equipRes.data.data
    timeSlots.value = slotRes.data.data
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

async function fetchSlots() {
  selectedSlots.value = []
  try {
    const { data } = await getTimeSlots(equipmentId.value, dateStr.value)
    timeSlots.value = data.data
  } catch {
    // API not available
  }
}

onMounted(fetchData)

function handleDateChange(value: number) {
  selectedDate.value = value
  fetchSlots()
}

async function handleSubmit() {
  if (selectedSlots.value.length === 0) {
    message.warning('请选择预约时段')
    return
  }
  if (!selectedTimeRange.value) {
    message.error('请选择连续的预约时段')
    return
  }
  router.push({
    path: '/reservation/form',
    query: {
      equipmentId: String(equipmentId.value),
      date: dateStr.value,
      startTime: selectedTimeRange.value.start,
      endTime: selectedTimeRange.value.end,
    },
  })
}
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <template v-if="equipment">
        <NCard>
          <div class="flex items-center justify-between">
            <div>
              <h1 class="text-xl font-bold text-gray-900">预约：{{ equipment.name }}</h1>
              <p class="text-sm text-gray-500 mt-1">{{ equipment.model }} · {{ equipment.labName }}</p>
            </div>
            <StatusBadge :status="equipment.status" />
          </div>
        </NCard>

        <NCard title="选择预约日期与时段">
          <div class="space-y-6">
            <NDatePicker
              :value="selectedDate"
              type="date"
              :is-date-disabled="(ts: number) => ts < Date.now() - 86400000"
              @update:value="handleDateChange"
            />

            <TimeSlotGrid
              :slots="timeSlots"
              :selected-slots="selectedSlots"
              @update:selected-slots="selectedSlots = $event"
            />
            <p v-if="hasGapSelection" class="text-xs text-rose-500 mt-2">请仅选择连续时段，避免跨空档提交。</p>

            <div v-if="selectedTimeRange" class="bg-indigo-50 rounded-lg p-4 flex items-center justify-between">
              <div>
                <p class="text-sm font-medium text-indigo-900">已选时段</p>
                <p class="text-lg font-bold text-indigo-700">
                  {{ dateStr }} {{ selectedTimeRange.start }} - {{ selectedTimeRange.end }}
                </p>
              </div>
              <NButton type="primary" class="hidden md:inline-flex" @click="handleSubmit">
                下一步：填写用途
              </NButton>
            </div>
          </div>
        </NCard>

        <!-- Sticky mobile submit -->
        <div v-if="selectedTimeRange" class="fixed bottom-0 left-0 w-full bg-white/90 backdrop-blur-md p-4 border-t border-gray-100 z-50 md:hidden safe-area-pb">
          <NButton type="primary" block size="large" @click="handleSubmit">下一步：填写用途</NButton>
        </div>
      </template>
    </NSpin>
  </div>
</template>
