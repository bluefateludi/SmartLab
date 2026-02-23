<script setup lang="ts">
import { ref, computed } from 'vue'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { NTag, NModal, NInput, NButton, NIcon, NResult, NSpin, useMessage } from 'naive-ui'
import {
  CheckmarkOutline,
  CloseOutline,
  CreateOutline,
  CheckmarkDoneOutline,
  AlertCircleOutline,
  EyeOutline,
} from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { getPendingReviews, getReviewedList, submitReview } from '@/api/modules/review'
import type { Reservation } from '@/api/types/reservation'
import type { ReviewAction } from '@/api/types/review'
import { RESERVATION_STATUS_LABELS } from '@/constants/reservation'
import { REVIEW_LIST_TEXT, REVIEW_STATUS_TAG_TYPES } from '@/constants/review'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const router = useRouter()
const message = useMessage()
const queryClient = useQueryClient()

useScrollAnimation()

const activeTab = ref<'pending' | 'reviewed'>('pending')
const showModal = ref(false)
const reviewTarget = ref<Reservation | null>(null)
const reviewAction = ref<ReviewAction>('approve')
const reviewComment = ref('')

const {
  data: pendingData,
  isLoading: pendingLoading,
  isError: pendingError,
} = useQuery({
  queryKey: ['reviews', 'pending', { page: 1, size: 50 }],
  queryFn: () => getPendingReviews({ page: 1, size: 50 }).then((r) => r.data.data),
})

const {
  data: reviewedData,
  isLoading: reviewedLoading,
  isError: reviewedError,
} = useQuery({
  queryKey: ['reviews', 'reviewed', { page: 1, size: 50 }],
  queryFn: () => getReviewedList({ page: 1, size: 50 }).then((r) => r.data.data),
})

const pendingList = computed<Reservation[]>(() => pendingData.value?.records ?? [])
const reviewedList = computed<Reservation[]>(() => reviewedData.value?.records ?? [])
const pendingCount = computed(() => pendingData.value?.total ?? 0)
const reviewedCount = computed(() => reviewedData.value?.total ?? 0)

const currentList = computed(() =>
  activeTab.value === 'pending' ? pendingList.value : reviewedList.value,
)
const isLoading = computed(() =>
  activeTab.value === 'pending' ? pendingLoading.value : reviewedLoading.value,
)
const hasError = computed(() =>
  activeTab.value === 'pending' ? pendingError.value : reviewedError.value,
)

const { mutate: doSubmitReview, isPending: submitting } = useMutation({
  mutationFn: submitReview,
  onSuccess: () => {
    const msg =
      reviewAction.value === 'approve'
        ? REVIEW_LIST_TEXT.message.approved
        : REVIEW_LIST_TEXT.message.rejected
    message.success(msg)
    showModal.value = false
    reviewTarget.value = null
    reviewComment.value = ''
    queryClient.invalidateQueries({ queryKey: ['reviews'] })
  },
  onError: () => {
    message.error(REVIEW_LIST_TEXT.message.operationFailed)
  },
})

function openReviewModal(reservation: Reservation, action: ReviewAction) {
  reviewTarget.value = reservation
  reviewAction.value = action
  reviewComment.value = ''
  showModal.value = true
}

function confirmReview() {
  if (!reviewTarget.value) return
  doSubmitReview({
    reservationId: reviewTarget.value.id,
    action: reviewAction.value,
    comment: reviewComment.value || undefined,
  })
}

function viewOrder(reservation: Reservation) {
  const basePath = router.currentRoute.value.path.startsWith('/admin')
    ? '/admin/reviews'
    : '/my-reservations'
  router.push(`${basePath}/${reservation.id}`)
}

function getUserInitial(name: string): string {
  return name ? name.charAt(0).toUpperCase() : '?'
}

function handleTabKeydown(e: KeyboardEvent) {
  if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
    e.preventDefault()
    activeTab.value = activeTab.value === 'pending' ? 'reviewed' : 'pending'
    const tablist = (e.target as HTMLElement).parentElement
    const nextTab = tablist?.querySelector('[aria-selected="true"]') as HTMLElement
    nextTab?.focus()
  }
}
</script>

<template>
  <div class="min-h-screen p-4 lg:p-8 space-y-6">
    <!-- A. Page Header -->
    <div
      class="scroll-reveal bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl p-8 flex items-center justify-between"
    >
      <div>
        <h1 class="text-2xl lg:text-3xl font-bold text-gray-900">
          {{ REVIEW_LIST_TEXT.title }}
        </h1>
        <p class="mt-1 text-sm text-gray-500">
          {{ REVIEW_LIST_TEXT.summary.pending }} {{ pendingCount
          }}{{ REVIEW_LIST_TEXT.summary.countSuffix }}
          &middot;
          {{ REVIEW_LIST_TEXT.summary.reviewed }} {{ reviewedCount
          }}{{ REVIEW_LIST_TEXT.summary.countSuffix }}
        </p>
      </div>
      <div
        class="hidden sm:flex w-14 h-14 rounded-2xl bg-amber-50 border border-amber-100 items-center justify-center"
      >
        <NIcon :size="28" class="text-amber-500">
          <CreateOutline />
        </NIcon>
      </div>
    </div>

    <!-- B. Stats Row -->
    <div class="grid grid-cols-2 gap-4">
      <div
        class="scroll-reveal animate-fade-in-up bg-amber-50/60 border border-amber-100/80 rounded-2xl p-5"
      >
        <p class="text-xs font-medium text-amber-600 uppercase tracking-wide">
          {{ REVIEW_LIST_TEXT.summary.pending }}
        </p>
        <p class="mt-2 text-3xl font-bold text-amber-700 animate-count-up">
          {{ pendingCount }}
        </p>
      </div>
      <div
        class="scroll-reveal animate-fade-in-up stagger-1 bg-emerald-50/60 border border-emerald-100/80 rounded-2xl p-5"
      >
        <p class="text-xs font-medium text-emerald-600 uppercase tracking-wide">
          {{ REVIEW_LIST_TEXT.summary.reviewed }}
        </p>
        <p class="mt-2 text-3xl font-bold text-emerald-700 animate-count-up">
          {{ reviewedCount }}
        </p>
      </div>
    </div>

    <!-- C. Alert Banner -->
    <div
      v-if="pendingCount > 0"
      class="scroll-reveal bg-amber-50/70 border border-amber-200/60 rounded-2xl px-6 py-4 flex items-center gap-3"
    >
      <NIcon :size="22" class="text-amber-500 animate-gentle-pulse flex-shrink-0">
        <AlertCircleOutline />
      </NIcon>
      <span class="text-sm text-amber-700">
        有 {{ pendingCount }} 条预约等待审核
      </span>
    </div>

    <!-- D. Tab Content Card -->
    <div
      class="scroll-reveal bg-white/80 border border-gray-100 rounded-3xl p-6"
    >
      <!-- Pill Tab Bar -->
      <div class="inline-flex bg-gray-100/60 rounded-2xl p-1 mb-6" role="tablist">
        <button
          role="tab"
          :aria-selected="activeTab === 'pending'"
          :tabindex="activeTab === 'pending' ? 0 : -1"
          :class="[
            'px-5 py-2 text-sm font-medium rounded-xl transition-all duration-200',
            activeTab === 'pending'
              ? 'bg-white shadow-sm text-emerald-600'
              : 'text-gray-500 hover:text-gray-700',
          ]"
          @click="activeTab = 'pending'"
          @keydown="handleTabKeydown"
        >
          {{ REVIEW_LIST_TEXT.tabs.pending }}
          <span
            v-if="pendingCount > 0"
            class="ml-1.5 inline-flex items-center justify-center w-5 h-5 text-xs rounded-full bg-amber-100 text-amber-700"
          >
            {{ pendingCount }}
          </span>
        </button>
        <button
          role="tab"
          :aria-selected="activeTab === 'reviewed'"
          :tabindex="activeTab === 'reviewed' ? 0 : -1"
          :class="[
            'px-5 py-2 text-sm font-medium rounded-xl transition-all duration-200',
            activeTab === 'reviewed'
              ? 'bg-white shadow-sm text-emerald-600'
              : 'text-gray-500 hover:text-gray-700',
          ]"
          @click="activeTab = 'reviewed'"
          @keydown="handleTabKeydown"
        >
          {{ REVIEW_LIST_TEXT.tabs.reviewed }}
        </button>
      </div>

      <!-- Loading -->
      <div v-if="isLoading" class="flex justify-center py-16">
        <NSpin size="large" />
      </div>

      <!-- Error -->
      <NResult
        v-else-if="hasError"
        status="error"
        :title="REVIEW_LIST_TEXT.result.loadFailedTitle"
        :description="REVIEW_LIST_TEXT.result.loadFailedDescription"
      />

      <!-- Empty States -->
      <div
        v-else-if="currentList.length === 0"
        class="flex flex-col items-center justify-center py-16 animate-fade-in-scale"
      >
        <div
          class="w-16 h-16 rounded-full bg-gray-100 flex items-center justify-center mb-4"
        >
          <NIcon :size="28" class="text-gray-400">
            <CheckmarkDoneOutline />
          </NIcon>
        </div>
        <p class="text-sm text-gray-400">
          {{
            activeTab === 'pending'
              ? REVIEW_LIST_TEXT.tabs.emptyPending
              : REVIEW_LIST_TEXT.tabs.emptyReviewed
          }}
        </p>
      </div>

      <!-- D.1 List Items -->
      <div v-else class="space-y-3">
        <div
          v-for="(item, index) in currentList"
          :key="item.id"
          class="animate-fade-in-up flex items-center gap-4 bg-gray-50/60 hover:bg-gray-100/60 border border-gray-100 rounded-2xl px-5 py-4 transition-colors duration-200"
          :style="{ animationDelay: `${index * 50}ms` }"
        >
          <!-- Avatar -->
          <div
            class="w-10 h-10 rounded-full bg-gradient-to-br from-emerald-400 to-emerald-600 flex items-center justify-center flex-shrink-0"
          >
            <span class="text-sm font-semibold text-white">
              {{ getUserInitial(item.userName) }}
            </span>
          </div>

          <!-- Info -->
          <div class="flex-1 min-w-0">
            <p class="text-sm font-semibold text-gray-900 truncate">
              {{ item.equipmentName }}
            </p>
            <p class="text-xs text-gray-500 mt-0.5">
              {{ item.userName }}
            </p>
            <p class="text-xs text-gray-400 mt-0.5 truncate">
              {{ item.date }} &middot; {{ item.startTime }}-{{ item.endTime }} &middot;
              {{ item.labName }}
            </p>
            <p
              v-if="item.purpose"
              class="text-xs text-gray-400 mt-0.5 truncate"
            >
              {{ item.purpose }}
            </p>
          </div>

          <!-- Status + Actions -->
          <div class="flex items-center gap-2 flex-shrink-0">
            <NTag
              :type="REVIEW_STATUS_TAG_TYPES[item.status]"
              size="small"
              round
            >
              {{ RESERVATION_STATUS_LABELS[item.status] }}
            </NTag>

            <template v-if="activeTab === 'pending'">
              <NButton
                size="small"
                type="success"
                secondary
                round
                @click="openReviewModal(item, 'approve')"
              >
                <template #icon>
                  <NIcon><CheckmarkOutline /></NIcon>
                </template>
                {{ REVIEW_LIST_TEXT.actions.approve }}
              </NButton>
              <NButton
                size="small"
                type="error"
                secondary
                round
                @click="openReviewModal(item, 'reject')"
              >
                <template #icon>
                  <NIcon><CloseOutline /></NIcon>
                </template>
                {{ REVIEW_LIST_TEXT.actions.reject }}
              </NButton>
            </template>

            <template v-else>
              <NButton
                size="small"
                secondary
                round
                @click="viewOrder(item)"
              >
                <template #icon>
                  <NIcon><EyeOutline /></NIcon>
                </template>
                {{ REVIEW_LIST_TEXT.actions.view }}
              </NButton>
            </template>
          </div>
        </div>
      </div>
    </div>

    <!-- E. Review Modal -->
    <NModal
      v-model:show="showModal"
      preset="card"
      :title="REVIEW_LIST_TEXT.modal.title"
      class="max-w-lg"
      :bordered="false"
      :segmented="{ content: true }"
    >
      <div v-if="reviewTarget" class="space-y-5">
        <!-- Header Icon -->
        <div class="flex justify-center">
          <div
            :class="[
              'w-14 h-14 rounded-full flex items-center justify-center',
              reviewAction === 'approve'
                ? 'bg-emerald-50 text-emerald-500'
                : 'bg-red-50 text-red-500',
            ]"
          >
            <NIcon :size="28">
              <CheckmarkOutline v-if="reviewAction === 'approve'" />
              <CloseOutline v-else />
            </NIcon>
          </div>
        </div>

        <!-- Reservation Summary -->
        <div class="bg-gray-50 rounded-2xl p-4 space-y-2">
          <p class="text-sm font-semibold text-gray-900">
            {{ reviewTarget.equipmentName }}
          </p>
          <p class="text-xs text-gray-500">
            {{ reviewTarget.userName }} &middot; {{ reviewTarget.date }}
            &middot; {{ reviewTarget.startTime }}-{{ reviewTarget.endTime }}
          </p>
          <p v-if="reviewTarget.purpose" class="text-xs text-gray-400">
            {{ reviewTarget.purpose }}
          </p>
        </div>

        <!-- Action Selection Radio Cards -->
        <div class="grid grid-cols-2 gap-3" role="radiogroup" aria-label="审核操作">
          <button
            role="radio"
            :aria-checked="reviewAction === 'approve'"
            :class="[
              'rounded-xl border-2 p-3 text-sm font-medium transition-all duration-200 text-left',
              reviewAction === 'approve'
                ? 'border-emerald-400 bg-emerald-50/60 text-emerald-700'
                : 'border-gray-200 bg-white text-gray-500 hover:border-gray-300',
            ]"
            @click="reviewAction = 'approve'"
          >
            <NIcon :size="18" class="mr-1.5">
              <CheckmarkOutline />
            </NIcon>
            {{ REVIEW_LIST_TEXT.actions.approve }}
          </button>
          <button
            role="radio"
            :aria-checked="reviewAction === 'reject'"
            :class="[
              'rounded-xl border-2 p-3 text-sm font-medium transition-all duration-200 text-left',
              reviewAction === 'reject'
                ? 'border-red-400 bg-red-50/60 text-red-700'
                : 'border-gray-200 bg-white text-gray-500 hover:border-gray-300',
            ]"
            @click="reviewAction = 'reject'"
          >
            <NIcon :size="18" class="mr-1.5">
              <CloseOutline />
            </NIcon>
            {{ REVIEW_LIST_TEXT.actions.reject }}
          </button>
        </div>

        <!-- Comment -->
        <NInput
          v-model:value="reviewComment"
          type="textarea"
          :placeholder="REVIEW_LIST_TEXT.modal.commentPlaceholder"
          :autosize="{ minRows: 2, maxRows: 5 }"
        />

        <!-- Buttons -->
        <div class="flex justify-end gap-3">
          <NButton round @click="showModal = false">
            {{ REVIEW_LIST_TEXT.modal.cancel }}
          </NButton>
          <NButton
            round
            :type="reviewAction === 'approve' ? 'success' : 'error'"
            :loading="submitting"
            @click="confirmReview"
          >
            {{ REVIEW_LIST_TEXT.modal.confirm }}
          </NButton>
        </div>
      </div>
    </NModal>
  </div>
</template>
