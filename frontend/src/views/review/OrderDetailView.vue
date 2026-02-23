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

function isReviewOrderStepStatus(status: ReservationStatus): status is ReviewOrderStepStatus {
  return (REVIEW_ORDER_STEP_STATUS as readonly string[]).includes(status)
}

const orderSteps = computed(() => {
  const status = reservation.value?.status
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
    pending: 'bg-amber-400',
    approved: 'bg-emerald-400',
    rejected: 'bg-rose-400',
    cancelled: 'bg-gray-400',
    completed: 'bg-blue-400',
    'in-use': 'bg-emerald-400',
  }
  return colorMap[reservation.value?.status ?? ''] ?? 'bg-gray-400'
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
  <div class="min-h-screen p-4 lg:p-8 space-y-6">
    <!-- A. Back Navigation -->
    <button
      class="inline-flex items-center gap-2 text-sm font-medium text-gray-500 hover:text-emerald-600 transition-colors duration-200 btn-press"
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
      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl overflow-hidden animate-fade-in-up shadow-sm">
        <div :class="['h-2 rounded-t-3xl', statusBarColor]" />
        <div class="p-8">
          <div class="flex items-start justify-between gap-4">
            <h1 class="text-2xl lg:text-3xl font-bold text-gray-900 tracking-tight">
              {{ reservation.equipmentName }}
            </h1>
            <NTag
              :type="REVIEW_STATUS_TAG_TYPES[reservation.status]"
              round
              size="medium"
            >
              {{ RESERVATION_STATUS_LABELS[reservation.status] }}
            </NTag>
          </div>
          <p class="mt-2 text-gray-500">{{ reservation.labName }}</p>
          <div class="mt-4 inline-flex items-center gap-3 bg-gray-50/80 rounded-full px-4 py-2">
            <div class="w-8 h-8 rounded-full bg-gradient-to-br from-emerald-400 to-emerald-600 flex items-center justify-center text-white text-xs font-bold flex-shrink-0">
              {{ reservation.userName.charAt(0) }}
            </div>
            <span class="text-sm font-medium text-gray-700">{{ reservation.userName }}</span>
            <span class="text-xs text-gray-400">{{ getRelativeTime(reservation.createdAt) }}</span>
          </div>
        </div>
      </div>

      <!-- C. Progress Stepper -->
      <div class="bg-white/80 border border-gray-100 rounded-3xl p-6 lg:p-8 animate-fade-in-up stagger-1 shadow-sm">
        <div class="flex items-center justify-between">
          <template v-for="(step, idx) in orderSteps" :key="step.label">
            <div class="flex flex-col items-center gap-2">
              <div
                :class="[
                  'w-10 h-10 rounded-full flex items-center justify-center text-sm font-semibold transition-all duration-300',
                  step.failed
                    ? 'bg-rose-500 text-white ring-4 ring-rose-500/20'
                    : step.active
                      ? 'bg-emerald-500 text-white ring-4 ring-emerald-500/20'
                      : step.done
                        ? 'bg-emerald-100 text-emerald-600'
                        : 'bg-gray-100 text-gray-400',
                ]"
              >
                <NIcon v-if="step.failed" :size="18"><CloseOutline /></NIcon>
                <NIcon v-else-if="step.done && !step.active" :size="18"><CheckmarkOutline /></NIcon>
                <span v-else>{{ idx + 1 }}</span>
              </div>
              <span
                :class="[
                  'text-xs font-medium',
                  step.failed ? 'text-rose-600' : step.done ? 'text-emerald-600' : 'text-gray-400',
                ]"
              >
                {{ step.label }}
              </span>
            </div>
            <div
              v-if="idx < orderSteps.length - 1"
              :class="[
                'flex-1 h-0.5 mx-2 mb-6 rounded-full transition-colors duration-300',
                orderSteps[idx].failed ? 'bg-rose-300' : orderSteps[idx + 1]?.done ? 'bg-emerald-300' : 'bg-gray-200',
              ]"
            />
          </template>
        </div>
      </div>

      <!-- D. Details Info Grid -->
      <div class="bg-white/80 border border-gray-100 rounded-3xl p-6 lg:p-8 animate-fade-in-up stagger-2 shadow-sm">
        <h2 class="text-lg font-semibold text-gray-900 mb-5">
          {{ ORDER_DETAIL_TEXT.cards.reservationDetail }}
        </h2>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div
            v-for="(item, index) in infoItems"
            :key="item.label"
            :class="[
              'bg-gray-50/70 rounded-2xl p-4 animate-fade-in-up',
              item.span2 ? 'sm:col-span-2' : '',
            ]"
            :style="{ animationDelay: `${index * 50}ms` }"
          >
            <div class="flex items-start gap-3">
              <div class="w-8 h-8 rounded-xl bg-emerald-50 flex items-center justify-center flex-shrink-0 mt-0.5">
                <NIcon :size="16" class="text-emerald-500"><component :is="item.icon" /></NIcon>
              </div>
              <div class="min-w-0 flex-1">
                <p class="text-xs text-gray-400 uppercase tracking-wider mb-1">{{ item.label }}</p>
                <p class="text-sm font-semibold text-gray-900 break-words">{{ item.value }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- E. Order Timeline -->
      <div
        v-if="order?.timeline?.length"
        class="bg-white/80 border border-gray-100 rounded-3xl p-6 lg:p-8 scroll-reveal shadow-sm"
      >
        <h2 class="text-lg font-semibold text-gray-900 mb-6">
          {{ ORDER_DETAIL_TEXT.cards.orderTimeline }}
        </h2>
        <div class="space-y-0">
          <div
            v-for="(event, idx) in order.timeline"
            :key="event.timestamp + '-' + idx"
            class="flex items-stretch animate-fade-in-up"
            :style="{ animationDelay: `${idx * 80}ms` }"
          >
            <!-- Time column -->
            <div class="w-20 flex-shrink-0 text-right pr-4 pt-1">
              <p class="text-xs font-medium text-gray-400">
                {{ formatDateTime(event.timestamp) }}
              </p>
            </div>

            <!-- Dot + line column -->
            <div class="flex flex-col items-center">
              <div
                :class="[
                  'w-3 h-3 rounded-full flex-shrink-0 mt-1.5',
                  idx === (order?.timeline?.length ?? 0) - 1
                    ? 'bg-emerald-500 animate-status-breathe'
                    : 'bg-gray-300',
                ]"
              />
              <div
                v-if="idx < (order?.timeline?.length ?? 0) - 1"
                class="w-px flex-1 bg-gray-200 my-1"
              />
            </div>

            <!-- Content column -->
            <div class="flex-1 pl-4 pb-6">
              <p class="text-sm font-medium text-gray-900">{{ event.action }}</p>
              <p class="text-xs text-gray-400 mt-0.5">
                {{ ORDER_DETAIL_TEXT.timeline.operatorPrefix }}{{ event.operator }}
              </p>
              <div
                v-if="event.comment"
                class="mt-2 bg-gray-50 rounded-xl p-3 text-sm text-gray-600"
              >
                {{ event.comment }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
