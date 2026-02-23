<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { NCard, NButton, NIcon, NDatePicker, NSpin, NResult, useMessage } from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { getEquipmentDetail } from '@/api/modules/equipment'
import { getTimeSlots } from '@/api/modules/reservation'
import type { Equipment } from '@/api/types/equipment'
import type { TimeSlot } from '@/api/types/reservation'
import StatusBadge from '@/components/common/StatusBadge.vue'
import TimeSlotGrid from '@/components/reservation/TimeSlotGrid.vue'
import { RESERVATION_CALENDAR_TEXT } from '@/constants/reservation'
import { formatDate } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const message = useMessage()

const selectedSlots = ref<string[]>([])
const selectedDate = ref<number>(Date.now())

const equipmentId = computed(() => {
  const n = Number(route.params.equipmentId)
  return Number.isFinite(n) ? n : 0
})
const dateStr = computed(() => formatDate(new Date(selectedDate.value)))

const { data: equipment, isLoading: equipLoading, isError: equipError } = useQuery<Equipment>({
  queryKey: ['equipment', 'detail', equipmentId],
  queryFn: () => getEquipmentDetail(equipmentId.value).then(r => r.data.data),
})

const { data: timeSlots, isLoading: slotsLoading, isError: slotsError } = useQuery<TimeSlot[]>({
  queryKey: ['time-slots', equipmentId, dateStr],
  queryFn: () => getTimeSlots(equipmentId.value, dateStr.value).then(r => r.data.data),
})

const loading = computed(() => equipLoading.value || slotsLoading.value)
const hasError = computed(() => equipError.value || slotsError.value)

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

function handleDateChange(value: number) {
  selectedDate.value = value
  selectedSlots.value = []
}

function isDateDisabled(ts: number): boolean {
  const current = new Date(ts)
  current.setHours(0, 0, 0, 0)

  const today = new Date()
  today.setHours(0, 0, 0, 0)

  return current.getTime() < today.getTime()
}

async function handleSubmit() {
  if (selectedSlots.value.length === 0) {
    message.warning(RESERVATION_CALENDAR_TEXT.selectTimeSlotWarning)
    return
  }
  if (!selectedTimeRange.value) {
    message.error(RESERVATION_CALENDAR_TEXT.selectContinuousSlotError)
    return
  }
  router.push({
    path: '/reservation/submit',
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
      {{ RESERVATION_CALENDAR_TEXT.back }}
    </NButton>

    <NSpin :show="loading">
      <NResult
        v-if="hasError"
        status="error"
        :title="RESERVATION_CALENDAR_TEXT.loadFailedTitle"
        :description="RESERVATION_CALENDAR_TEXT.loadFailedDescription"
      />
      <template v-else-if="equipment">
        <NCard>
          <div class="flex items-center justify-between">
            <div>
              <h1 class="text-xl font-bold text-gray-900">{{ RESERVATION_CALENDAR_TEXT.titlePrefix }}{{ equipment.name }}</h1>
              <p class="text-sm text-gray-500 mt-1">{{ equipment.model }} · {{ equipment.labName }}</p>
            </div>
            <StatusBadge :status="equipment.status" />
          </div>
        </NCard>

        <NCard :title="RESERVATION_CALENDAR_TEXT.selectDateAndSlotTitle">
          <div class="space-y-6">
            <NDatePicker
              :value="selectedDate"
              type="date"
              :is-date-disabled="isDateDisabled"
              @update:value="handleDateChange"
            />

            <TimeSlotGrid
              :slots="timeSlots ?? []"
              :selected-slots="selectedSlots"
              @update:selected-slots="selectedSlots = $event"
            />
            <p v-if="hasGapSelection" class="text-xs text-rose-500 mt-2">{{ RESERVATION_CALENDAR_TEXT.continuousSlotHint }}</p>

            <div v-if="selectedTimeRange" class="bg-green-50 rounded-2xl p-4 flex items-center justify-between">
              <div>
                <p class="text-sm font-medium text-green-900">{{ RESERVATION_CALENDAR_TEXT.selectedSlotLabel }}</p>
                <p class="text-lg font-bold text-green-700">
                  {{ dateStr }} {{ selectedTimeRange.start }} - {{ selectedTimeRange.end }}
                </p>
              </div>
              <NButton type="primary" class="hidden md:inline-flex" @click="handleSubmit">
                {{ RESERVATION_CALENDAR_TEXT.nextStepButton }}
              </NButton>
            </div>
          </div>
        </NCard>

        <!-- Sticky mobile submit -->
        <div
          v-if="selectedTimeRange"
          class="fixed bottom-[72px] left-0 w-full bg-white/90 backdrop-blur-md p-4 border-t border-gray-100 z-50 md:hidden safe-area-pb"
        >
          <NButton type="primary" block size="large" @click="handleSubmit">{{ RESERVATION_CALENDAR_TEXT.nextStepButton }}</NButton>
        </div>
      </template>
    </NSpin>
  </div>
</template>
