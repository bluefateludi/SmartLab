<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { NIcon, NDatePicker, NSpin, NResult, useMessage } from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { getEquipmentDetail } from '@/api/modules/equipment'
import { getTimeSlots } from '@/api/modules/reservation'
import type { Equipment } from '@/api/types/equipment'
import type { TimeSlot } from '@/api/types/reservation'
import StatusBadge from '@/components/common/StatusBadge.vue'
import TimeSlotGrid from '@/components/reservation/TimeSlotGrid.vue'
import { RESERVATION_CALENDAR_TEXT } from '@/constants/reservation'
import { formatDate } from '@/utils/date'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

useScrollAnimation()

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
    <button
      class="inline-flex items-center gap-2 border-4 border-black bg-white px-4 py-2 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
      @click="router.back()"
    >
      <NIcon size="18"><ArrowBackOutline /></NIcon>
      {{ RESERVATION_CALENDAR_TEXT.back }}
    </button>

    <NSpin :show="loading">
      <NResult
        v-if="hasError"
        status="error"
        :title="RESERVATION_CALENDAR_TEXT.loadFailedTitle"
        :description="RESERVATION_CALENDAR_TEXT.loadFailedDescription"
      />
      <template v-else-if="equipment">
        <div class="scroll-reveal border-4 border-black bg-white p-6 rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="flex items-center justify-between">
            <div>
              <h1 class="text-xl font-black uppercase font-mono text-black">{{ RESERVATION_CALENDAR_TEXT.titlePrefix }}{{ equipment.name }}</h1>
              <p class="text-sm font-mono text-black mt-1">{{ equipment.model }} &middot; {{ equipment.labName }}</p>
            </div>
            <StatusBadge :status="equipment.status" />
          </div>
        </div>

        <div class="scroll-reveal border-4 border-black bg-white p-6 rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] mt-6">
          <h2 class="text-lg font-black uppercase font-mono text-black bg-[#ffbe0b] inline-block px-3 py-1 border-4 border-black mb-6">{{ RESERVATION_CALENDAR_TEXT.selectDateAndSlotTitle }}</h2>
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
            <p v-if="hasGapSelection" class="text-xs font-black font-mono text-[#ff006e] mt-2 border-4 border-[#ff006e] bg-[#ff006e]/10 px-3 py-2 rounded-none">{{ RESERVATION_CALENDAR_TEXT.continuousSlotHint }}</p>

            <div v-if="selectedTimeRange" class="bg-[#06d6a0] border-4 border-black p-4 rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] flex items-center justify-between">
              <div>
                <p class="text-sm font-black uppercase font-mono text-black">{{ RESERVATION_CALENDAR_TEXT.selectedSlotLabel }}</p>
                <p class="text-lg font-black font-mono text-black">
                  {{ dateStr }} {{ selectedTimeRange.start }} - {{ selectedTimeRange.end }}
                </p>
              </div>
              <button
                class="hidden md:inline-flex items-center border-4 border-black bg-[#ff006e] text-white px-6 py-3 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="handleSubmit"
              >
                {{ RESERVATION_CALENDAR_TEXT.nextStepButton }}
              </button>
            </div>
          </div>
        </div>

        <!-- Sticky mobile submit -->
        <div
          v-if="selectedTimeRange"
          class="fixed bottom-[72px] left-0 w-full bg-[#ffbe0b] border-t-4 border-black p-4 z-50 md:hidden safe-area-pb"
        >
          <button
            class="w-full border-4 border-black bg-[#ff006e] text-white px-6 py-3 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="handleSubmit"
          >
            {{ RESERVATION_CALENDAR_TEXT.nextStepButton }}
          </button>
        </div>
      </template>
    </NSpin>
  </div>
</template>
