<script setup lang="ts">
import { ref, computed, watch } from 'vue'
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
import { useOverlayScrollLock } from '@/composables/useOverlayScrollLock'
import { reviewKeys, reservationKeys, orderKeys } from '@/api/query-keys'

const router = useRouter()
const message = useMessage()
const queryClient = useQueryClient()

useScrollAnimation()

const activeTab = ref<'pending' | 'reviewed'>('pending')
const showModal = ref(false)
const reviewTarget = ref<Reservation | null>(null)
const reviewAction = ref<ReviewAction>('approve')
const reviewComment = ref('')
const { lock: lockOverlayScroll, unlock: unlockOverlayScroll } = useOverlayScrollLock('review-list-modal')

watch(showModal, (visible) => {
  if (visible) {
    lockOverlayScroll()
    return
  }
  unlockOverlayScroll()
})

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
    queryClient.invalidateQueries({ queryKey: [...reviewKeys.root] })
    queryClient.invalidateQueries({ queryKey: [...reservationKeys.root] })
    queryClient.invalidateQueries({ queryKey: [...orderKeys.root] })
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
  <div class="p-4 lg:p-8 space-y-6 font-mono">
    <!-- A. Page Header -->
    <div
      class="scroll-reveal bg-surface border-4 border-nb rounded-none p-8 flex items-center justify-between nb-shadow-6"
    >
      <div>
        <h1 class="text-2xl lg:text-3xl font-black uppercase text-nb tracking-tight">
          {{ REVIEW_LIST_TEXT.title }}
        </h1>
        <p class="mt-1 text-sm font-mono text-nb-secondary">
          {{ REVIEW_LIST_TEXT.summary.pending }} {{ pendingCount
          }}{{ REVIEW_LIST_TEXT.summary.countSuffix }}
          &middot;
          {{ REVIEW_LIST_TEXT.summary.reviewed }} {{ reviewedCount
          }}{{ REVIEW_LIST_TEXT.summary.countSuffix }}
        </p>
      </div>
      <div
        class="hidden sm:flex w-14 h-14 rounded-none bg-[#ffbe0b] border-4 border-nb items-center justify-center nb-shadow-4"
      >
        <NIcon :size="28" class="text-black">
          <CreateOutline />
        </NIcon>
      </div>
    </div>

    <!-- B. Stats Row -->
    <div class="grid grid-cols-2 gap-4">
      <div
        class="scroll-reveal bg-[#ffbe0b] border-4 border-nb rounded-none p-5 nb-shadow-4"
      >
        <p class="text-xs font-black text-black uppercase tracking-wide">
          {{ REVIEW_LIST_TEXT.summary.pending }}
        </p>
        <p class="mt-2 text-3xl font-black text-black">
          {{ pendingCount }}
        </p>
      </div>
      <div
        class="scroll-reveal bg-[#06d6a0] border-4 border-nb rounded-none p-5 nb-shadow-4"
      >
        <p class="text-xs font-black text-black uppercase tracking-wide">
          {{ REVIEW_LIST_TEXT.summary.reviewed }}
        </p>
        <p class="mt-2 text-3xl font-black text-black">
          {{ reviewedCount }}
        </p>
      </div>
    </div>

    <!-- C. Alert Banner -->
    <div
      v-if="pendingCount > 0"
      class="scroll-reveal bg-[#ffbe0b] border-4 border-nb rounded-none px-6 py-4 flex items-center gap-3 nb-shadow-4"
    >
      <NIcon :size="22" class="text-black flex-shrink-0">
        <AlertCircleOutline />
      </NIcon>
      <span class="text-sm font-black text-black uppercase">
        {{ pendingCount }} PENDING REVIEWS
      </span>
    </div>

    <!-- D. Tab Content Card -->
    <div
      class="scroll-reveal bg-surface border-4 border-nb rounded-none p-6 nb-shadow-6"
    >
      <!-- Tab Bar -->
      <div class="inline-flex border-4 border-nb rounded-none mb-6" role="tablist">
        <button
          role="tab"
          :aria-selected="activeTab === 'pending'"
          :tabindex="activeTab === 'pending' ? 0 : -1"
          :class="[
            'px-5 py-2 text-sm font-black uppercase rounded-none transition-all',
            activeTab === 'pending'
              ? 'bg-[#8338ec] text-white'
              : 'bg-surface text-nb hover:bg-surface-alt',
          ]"
          @click="activeTab = 'pending'"
          @keydown="handleTabKeydown"
        >
          {{ REVIEW_LIST_TEXT.tabs.pending }}
          <span
            v-if="pendingCount > 0"
            class="ml-1.5 inline-flex items-center justify-center w-5 h-5 text-xs rounded-none bg-[#ffbe0b] text-black font-black border-2 border-nb"
          >
            {{ pendingCount }}
          </span>
        </button>
        <button
          role="tab"
          :aria-selected="activeTab === 'reviewed'"
          :tabindex="activeTab === 'reviewed' ? 0 : -1"
          :class="[
            'px-5 py-2 text-sm font-black uppercase rounded-none transition-all',
            activeTab === 'reviewed'
              ? 'bg-[#8338ec] text-white'
              : 'bg-surface text-nb hover:bg-surface-alt',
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
        class="flex flex-col items-center justify-center py-16"
      >
        <div
          class="w-16 h-16 rounded-none bg-surface-alt border-4 border-nb flex items-center justify-center mb-4 nb-shadow-4"
        >
          <NIcon :size="28" class="text-nb">
            <CheckmarkDoneOutline />
          </NIcon>
        </div>
        <p class="text-sm font-black text-nb uppercase">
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
          :class="[
            'flex items-center gap-4 bg-surface border-4 border-nb rounded-none px-5 py-4 nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all',
            activeTab === 'pending' ? 'border-l-[12px] border-l-[#ffbe0b]' : '',
          ]"
          :style="{ animationDelay: `${index * 50}ms` }"
        >
          <!-- Avatar -->
          <div
            class="w-10 h-10 rounded-none bg-[#00b4d8] border-4 border-nb flex items-center justify-center flex-shrink-0"
          >
            <span class="text-sm font-black text-white">
              {{ getUserInitial(item.userName) }}
            </span>
          </div>

          <!-- Info -->
          <div class="flex-1 min-w-0">
            <p class="text-sm font-black text-nb uppercase truncate">
              {{ item.equipmentName }}
            </p>
            <p class="text-xs font-mono text-nb-secondary mt-0.5">
              {{ item.userName }}
            </p>
            <p class="text-xs font-mono text-nb-secondary mt-0.5 truncate">
              {{ item.date }} &middot; {{ item.startTime }}-{{ item.endTime }} &middot;
              {{ item.labName }}
            </p>
            <p
              v-if="item.purpose"
              class="text-xs font-mono text-nb-secondary mt-0.5 truncate"
            >
              {{ item.purpose }}
            </p>
          </div>

          <!-- Status + Actions -->
          <div class="flex items-center gap-2 flex-shrink-0">
            <NTag
              :type="REVIEW_STATUS_TAG_TYPES[item.status]"
              size="small"
              :round="false"
            >
              {{ RESERVATION_STATUS_LABELS[item.status] }}
            </NTag>

            <template v-if="activeTab === 'pending'">
              <button
                class="inline-flex items-center gap-1 px-3 py-1.5 text-sm font-black uppercase bg-[#06d6a0] text-black border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="openReviewModal(item, 'approve')"
              >
                <NIcon :size="16"><CheckmarkOutline /></NIcon>
                {{ REVIEW_LIST_TEXT.actions.approve }}
              </button>
              <button
                class="inline-flex items-center gap-1 px-3 py-1.5 text-sm font-black uppercase bg-[#ff006e] text-white border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="openReviewModal(item, 'reject')"
              >
                <NIcon :size="16"><CloseOutline /></NIcon>
                {{ REVIEW_LIST_TEXT.actions.reject }}
              </button>
            </template>

            <template v-else>
              <button
                class="inline-flex items-center gap-1 px-3 py-1.5 text-sm font-black uppercase bg-[#00b4d8] text-white border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="viewOrder(item)"
              >
                <NIcon :size="16"><EyeOutline /></NIcon>
                {{ REVIEW_LIST_TEXT.actions.view }}
              </button>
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
              'w-14 h-14 rounded-none border-4 border-nb flex items-center justify-center nb-shadow-4',
              reviewAction === 'approve'
                ? 'bg-[#06d6a0] text-black'
                : 'bg-[#ff006e] text-white',
            ]"
          >
            <NIcon :size="28">
              <CheckmarkOutline v-if="reviewAction === 'approve'" />
              <CloseOutline v-else />
            </NIcon>
          </div>
        </div>

        <!-- Reservation Summary -->
        <div class="bg-surface border-4 border-nb rounded-none p-4 space-y-2 nb-shadow-4">
          <p class="text-sm font-black text-nb uppercase">
            {{ reviewTarget.equipmentName }}
          </p>
          <p class="text-xs font-mono text-nb-secondary">
            {{ reviewTarget.userName }} &middot; {{ reviewTarget.date }}
            &middot; {{ reviewTarget.startTime }}-{{ reviewTarget.endTime }}
          </p>
          <p v-if="reviewTarget.purpose" class="text-xs font-mono text-nb-secondary">
            {{ reviewTarget.purpose }}
          </p>
        </div>

        <!-- Action Selection Radio Cards -->
        <div class="grid grid-cols-2 gap-3" role="radiogroup" aria-label="Review Action">
          <button
            role="radio"
            :aria-checked="reviewAction === 'approve'"
            :class="[
              'rounded-none border-4 p-3 text-sm font-black uppercase transition-all text-left nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]',
              reviewAction === 'approve'
                ? 'border-nb bg-[#06d6a0] text-black'
                : 'border-nb bg-surface text-nb hover:bg-surface-alt',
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
              'rounded-none border-4 p-3 text-sm font-black uppercase transition-all text-left nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]',
              reviewAction === 'reject'
                ? 'border-nb bg-[#ff006e] text-white'
                : 'border-nb bg-surface text-nb hover:bg-surface-alt',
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
          <button
            class="px-5 py-2 text-sm font-black uppercase bg-surface text-nb border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="showModal = false"
          >
            {{ REVIEW_LIST_TEXT.modal.cancel }}
          </button>
          <button
            :class="[
              'px-5 py-2 text-sm font-black uppercase border-4 border-nb rounded-none nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all',
              reviewAction === 'approve'
                ? 'bg-[#06d6a0] text-black'
                : 'bg-[#ff006e] text-white',
            ]"
            :disabled="submitting"
            @click="confirmReview"
          >
            {{ REVIEW_LIST_TEXT.modal.confirm }}
          </button>
        </div>
      </div>
    </NModal>
  </div>
</template>
