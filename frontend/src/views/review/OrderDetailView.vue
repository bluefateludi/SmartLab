<script setup lang="ts">
import { computed, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { NTag, NIcon, NSpin, NResult } from 'naive-ui'
import {
  ArrowBackOutline,
  CheckmarkOutline,
  CloseOutline,
  PersonOutline,
  BusinessOutline,
  CalendarOutline,
  TimeOutline,
  DocumentTextOutline,
  PeopleOutline,
  ChatbubbleOutline,
  ShieldCheckmarkOutline,
  ChatbubblesOutline,
  CloudUploadOutline,
  RefreshOutline,
} from '@vicons/ionicons5'
import { getOrderByReservation } from '@/api/modules/review'
import { getReservation } from '@/api/modules/reservation'
import type { ReservationStatus } from '@/api/types/reservation'
import { RESERVATION_STATUS_LABELS } from '@/constants/reservation'
import {
  ORDER_DETAIL_TEXT,
  REVIEW_ORDER_STEP_LABELS,
  REVIEW_ORDER_STEP_STATUS,
  REVIEW_STATUS_TAG_TYPES,
  type ReviewOrderStepStatus,
} from '@/constants/review'
import { formatDateTime, getRelativeTime } from '@/utils/date'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const route = useRoute()
const router = useRouter()

const reservationId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})

const {
  data: reservation,
  isLoading: reservationLoading,
  isError: reservationError,
} = useQuery({
  queryKey: ['reservations', 'detail', reservationId],
  queryFn: () => getReservation(reservationId.value).then((r) => r.data.data),
  enabled: computed(() => reservationId.value > 0),
})

const {
  data: order,
  isLoading: orderLoading,
} = useQuery({
  queryKey: ['order', reservationId],
  queryFn: () => getOrderByReservation(reservationId.value).then((r) => r.data.data),
  enabled: computed(() => reservationId.value > 0),
  retry: 1,
})

const isLoading = computed(() => reservationLoading.value || orderLoading.value)
const hasError = computed(() => reservationError.value || reservationId.value <= 0)

const effectiveStatus = computed<ReservationStatus | undefined>(() => {
  const r = reservation.value
  if (!r) return undefined
  const status = r.status
  if (status !== 'approved' && status !== 'in-use') return status

  const now = new Date()
  const startDt = new Date(`${r.date}T${r.startTime}:00`)
  const endDt = new Date(`${r.date}T${r.endTime}:00`)

  if (now >= endDt) return 'completed'
  if (now >= startDt) return 'in-use'
  return status
})

function isReviewOrderStepStatus(status: ReservationStatus): status is ReviewOrderStepStatus {
  return (REVIEW_ORDER_STEP_STATUS as readonly string[]).includes(status)
}

const orderSteps = computed(() => {
  const status = effectiveStatus.value
  const currentIdx =
    status && isReviewOrderStepStatus(status)
      ? REVIEW_ORDER_STEP_STATUS.indexOf(status)
      : -1

  return REVIEW_ORDER_STEP_STATUS.map((stepStatus, index) => {
    if (status === 'rejected') {
      return {
        label: REVIEW_ORDER_STEP_LABELS[stepStatus],
        done: index === 0,
        active: index === 1,
        failed: index === 1,
      }
    }
    if (status === 'cancelled') {
      return {
        label: REVIEW_ORDER_STEP_LABELS[stepStatus],
        done: index === 0,
        active: false,
        failed: false,
      }
    }
    return {
      label: REVIEW_ORDER_STEP_LABELS[stepStatus],
      done: currentIdx >= index,
      active: currentIdx === index,
      failed: false,
    }
  })
})

const statusBarColor = computed(() => {
  const colorMap: Record<string, string> = {
    pending: 'bg-[#ffbe0b]',
    approved: 'bg-[#06d6a0]',
    rejected: 'bg-[#ff006e]',
    cancelled: 'bg-surface-alt',
    completed: 'bg-[#00b4d8]',
    'in-use': 'bg-[#06d6a0]',
  }
  return colorMap[effectiveStatus.value ?? ''] ?? 'bg-surface-alt'
})

interface InfoItem {
  icon: typeof PersonOutline
  label: string
  value: string
  span2?: boolean
}

const infoItems = computed<InfoItem[]>(() => {
  const r = reservation.value
  if (!r) return []

  const items: InfoItem[] = [
    { icon: PersonOutline, label: ORDER_DETAIL_TEXT.descriptions.applicant, value: r.userName },
    { icon: BusinessOutline, label: ORDER_DETAIL_TEXT.descriptions.lab, value: r.labName },
    { icon: CalendarOutline, label: ORDER_DETAIL_TEXT.descriptions.reservationDate, value: r.date },
    { icon: TimeOutline, label: ORDER_DETAIL_TEXT.descriptions.reservationPeriod, value: `${r.startTime} - ${r.endTime}` },
    { icon: DocumentTextOutline, label: ORDER_DETAIL_TEXT.descriptions.usagePurpose, value: r.purpose, span2: true },
    { icon: PeopleOutline, label: ORDER_DETAIL_TEXT.descriptions.participants, value: `${r.participants}${ORDER_DETAIL_TEXT.descriptions.participantsSuffix}` },
  ]

  if (r.remark) {
    items.push({ icon: ChatbubbleOutline, label: ORDER_DETAIL_TEXT.descriptions.remark, value: r.remark, span2: true })
  }
  if (r.reviewerName) {
    items.push({ icon: ShieldCheckmarkOutline, label: ORDER_DETAIL_TEXT.descriptions.reviewer, value: r.reviewerName })
  }
  if (r.reviewComment) {
    items.push({ icon: ChatbubblesOutline, label: ORDER_DETAIL_TEXT.descriptions.reviewComment, value: r.reviewComment, span2: true })
  }

  items.push(
    { icon: CloudUploadOutline, label: ORDER_DETAIL_TEXT.descriptions.submitTime, value: formatDateTime(r.createdAt) },
    { icon: RefreshOutline, label: ORDER_DETAIL_TEXT.descriptions.updateTime, value: formatDateTime(r.updatedAt) },
  )

  return items
})

const { init: initScrollAnimation } = useScrollAnimation()

// Re-observe when async data arrives
watch([reservation, order], () => {
  nextTick(() => initScrollAnimation())
}, { flush: 'post' })
</script>

<template>
  <div class="p-4 lg:p-8 space-y-6 font-mono">
    <!-- A. Back Navigation -->
    <button
      class="inline-flex items-center gap-2 text-sm font-black uppercase text-nb border-4 border-nb rounded-none bg-surface px-4 py-2 nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
      @click="router.back()"
    >
      <NIcon :size="18"><ArrowBackOutline /></NIcon>
      {{ ORDER_DETAIL_TEXT.back }}
    </button>

    <!-- Loading State -->
    <div v-if="isLoading" class="flex items-center justify-center py-32">
      <NSpin :size="32" />
    </div>

    <!-- Error State -->
    <NResult
      v-else-if="hasError"
      status="error"
      :title="ORDER_DETAIL_TEXT.result.loadFailedTitle"
      :description="ORDER_DETAIL_TEXT.result.loadFailedDescription"
    />

    <!-- Main Content -->
    <template v-else-if="reservation">
      <!-- B. Status Hero Card -->
      <div class="bg-surface border-4 border-nb rounded-none overflow-hidden nb-shadow-6">
        <div :class="['h-3', statusBarColor]" />
        <div class="p-8">
          <div class="flex items-start justify-between gap-4">
            <h1 class="text-2xl lg:text-3xl font-black uppercase text-nb tracking-tight">
              {{ reservation.equipmentName }}
            </h1>
            <span
              :class="[
                'inline-flex px-3 py-1 text-xs font-black uppercase border-2 border-nb rounded-none',
                reservation.status === 'pending' ? 'bg-[#ffbe0b] text-black' :
                reservation.status === 'approved' ? 'bg-[#06d6a0] text-black' :
                reservation.status === 'rejected' ? 'bg-[#ff006e] text-white' :
                reservation.status === 'completed' ? 'bg-[#00b4d8] text-white' :
                reservation.status === 'in-use' ? 'bg-[#8338ec] text-white' :
                'bg-surface-alt text-nb',
              ]"
            >
              {{ RESERVATION_STATUS_LABELS[reservation.status] }}
            </span>
          </div>
          <p class="mt-2 font-mono text-nb">{{ reservation.labName }}</p>
          <div class="mt-4 inline-flex items-center gap-3 bg-[#00b4d8] border-4 border-nb rounded-none px-4 py-2 nb-shadow-4">
            <div class="w-8 h-8 rounded-none bg-[#ff006e] border-2 border-nb flex items-center justify-center text-white text-xs font-black flex-shrink-0">
              {{ reservation.userName.charAt(0) }}
            </div>
            <span class="text-sm font-black text-white">{{ reservation.userName }}</span>
            <span class="text-xs font-mono text-white">{{ getRelativeTime(reservation.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- C. Progress Stepper -->
      <div class="bg-surface border-4 border-nb rounded-none p-6 lg:p-8 nb-shadow-6">
        <div class="flex items-center justify-between">
          <template v-for="(step, idx) in orderSteps" :key="step.label">
            <div class="flex flex-col items-center gap-2">
              <div
                :class="[
                  'w-10 h-10 rounded-none border-4 border-nb flex items-center justify-center text-sm font-black transition-all',
                  step.failed
                    ? 'bg-[#ff006e] text-white'
                    : step.active
                      ? 'bg-[#06d6a0] text-black'
                      : step.done
                        ? 'bg-[#8338ec] text-white'
                        : 'bg-surface-alt text-nb',
                ]"
              >
                <NIcon v-if="step.failed" :size="18"><CloseOutline /></NIcon>
                <NIcon v-else-if="step.done && !step.active" :size="18"><CheckmarkOutline /></NIcon>
                <span v-else>{{ idx + 1 }}</span>
              </div>
              <span
                :class="[
                  'text-xs font-black uppercase',
                  step.failed ? 'text-[#ff006e]' : step.done ? 'text-nb' : 'text-nb-muted',
                ]"
              >
                {{ step.label }}
              </span>
            </div>
            <div
              v-if="idx < orderSteps.length - 1"
              :class="[
                'flex-1 h-1 mx-2 mb-6 rounded-none border-t-4 transition-colors',
                orderSteps[idx].failed ? 'border-[#ff006e]' : orderSteps[idx + 1]?.done ? 'border-nb' : 'border-nb border-dashed opacity-30',
              ]"
            />
          </template>
        </div>
      </div>

      <!-- D. Details Info Grid -->
      <div class="bg-surface border-4 border-nb rounded-none overflow-hidden nb-shadow-6">
        <div class="bg-[#8338ec] px-6 py-3">
          <h2 class="text-lg font-black uppercase text-white tracking-wide">
            {{ ORDER_DETAIL_TEXT.cards.reservationDetail }}
          </h2>
        </div>
        <div class="p-6 lg:p-8">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div
              v-for="(item, index) in infoItems"
              :key="item.label"
              :class="[
                'bg-surface border-4 border-nb rounded-none p-4 nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all',
                item.span2 ? 'sm:col-span-2' : '',
              ]"
              :style="{ animationDelay: `${index * 50}ms` }"
            >
              <div class="flex items-start gap-3">
                <div class="w-8 h-8 rounded-none bg-[#ffbe0b] border-2 border-nb flex items-center justify-center flex-shrink-0 mt-0.5">
                  <NIcon :size="16" class="text-black"><component :is="item.icon" /></NIcon>
                </div>
                <div class="min-w-0 flex-1">
                  <p class="text-xs font-black text-nb uppercase tracking-wider mb-1">{{ item.label }}</p>
                  <p class="text-sm font-mono text-nb break-words">{{ item.value }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- E. Order Timeline -->
      <div
        v-if="order?.timeline?.length"
        class="bg-surface border-4 border-nb rounded-none overflow-hidden scroll-reveal nb-shadow-6"
      >
        <div class="bg-[#00b4d8] px-6 py-3">
          <h2 class="text-lg font-black uppercase text-white tracking-wide">
            {{ ORDER_DETAIL_TEXT.cards.orderTimeline }}
          </h2>
        </div>
        <div class="p-6 lg:p-8">
          <div class="space-y-0">
            <div
              v-for="(event, idx) in order.timeline"
              :key="event.timestamp + '-' + idx"
              class="flex items-stretch"
              :style="{ animationDelay: `${idx * 80}ms` }"
            >
              <!-- Time column -->
              <div class="w-24 flex-shrink-0 text-right pr-4 pt-1">
                <p class="text-xs font-black text-nb uppercase">
                  {{ formatDateTime(event.timestamp) }}
                </p>
              </div>

              <!-- Dot + line column -->
              <div class="flex flex-col items-center">
                <div
                  :class="[
                    'w-4 h-4 rounded-none border-4 border-nb flex-shrink-0 mt-1',
                    idx === (order?.timeline?.length ?? 0) - 1
                      ? 'bg-[#ff006e]'
                      : 'bg-[#ffbe0b]',
                  ]"
                />
                <div
                  v-if="idx < (order?.timeline?.length ?? 0) - 1"
                  class="w-0 flex-1 border-l-4 border-nb my-1"
                />
              </div>

              <!-- Content column -->
              <div class="flex-1 pl-4 pb-6">
                <p class="text-sm font-black text-nb uppercase">{{ event.action }}</p>
                <p class="text-xs font-mono text-nb-secondary mt-0.5">
                  {{ ORDER_DETAIL_TEXT.timeline.operatorPrefix }}{{ event.operator }}
                </p>
                <div
                  v-if="event.comment"
                  class="mt-2 bg-[#ffbe0b] border-4 border-nb rounded-none p-3 text-sm font-mono text-black nb-shadow-4"
                >
                  {{ event.comment }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
