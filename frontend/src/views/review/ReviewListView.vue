<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  NCard,
  NDataTable,
  NTabs,
  NTabPane,
  NButton,
  NTag,
  NIcon,
  NModal,
  NInput,
  NRadioGroup,
  NRadio,
  useMessage,
  type DataTableColumns,
} from 'naive-ui'
import { CheckmarkOutline, CloseOutline, CreateOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { getPendingReviews, getReviewedList, submitReview } from '@/api/modules/review'
import type { Reservation } from '@/api/types/reservation'
import type { ReviewAction } from '@/api/types/review'

const router = useRouter()
const message = useMessage()
const loading = ref(true)
const pendingList = ref<Reservation[]>([])
const reviewedList = ref<Reservation[]>([])
const pendingTotal = ref(0)
const reviewedTotal = ref(0)

const showModal = ref(false)
const reviewTarget = ref<Reservation | null>(null)
const reviewAction = ref<ReviewAction>('approve')
const reviewComment = ref('')
const reviewing = ref(false)

const columns: DataTableColumns<Reservation> = [
  { title: '设备', key: 'equipmentName', width: 150 },
  { title: '申请人', key: 'userName', width: 100 },
  { title: '日期', key: 'date', width: 110 },
  { title: '时段', key: 'time', width: 130, render: (row) => `${row.startTime} - ${row.endTime}` },
  { title: '用途', key: 'purpose', ellipsis: { tooltip: true } },
  {
    title: '状态',
    key: 'status',
    width: 100,
    render: (row) => {
      const typeMap: Record<string, 'warning' | 'success' | 'error' | 'default'> = {
        pending: 'warning', approved: 'success', rejected: 'error',
      }
      const labelMap: Record<string, string> = {
        pending: '待审核', approved: '已通过', rejected: '已拒绝',
      }
      return h(NTag, { type: typeMap[row.status] ?? 'default', size: 'small', round: true, bordered: false }, () => labelMap[row.status] ?? row.status)
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 180,
    render: (row) => {
      if (row.status !== 'pending') {
        return h(NButton, { size: 'tiny', onClick: () => router.push(`/admin/reviews/${row.id}`) }, () => '查看')
      }
      return h('div', { class: 'flex gap-1' }, [
        h(NButton, { size: 'tiny', type: 'success', onClick: () => openReview(row, 'approve') }, { icon: () => h(NIcon, null, () => h(CheckmarkOutline)), default: () => '通过' }),
        h(NButton, { size: 'tiny', type: 'error', onClick: () => openReview(row, 'reject') }, { icon: () => h(NIcon, null, () => h(CloseOutline)), default: () => '拒绝' }),
      ])
    },
  },
]

import { h } from 'vue'

async function fetchData() {
  loading.value = true
  try {
    const [pendRes, revRes] = await Promise.all([
      getPendingReviews({ page: 1, size: 50 }),
      getReviewedList({ page: 1, size: 50 }),
    ])
    pendingList.value = pendRes.data.data.records
    pendingTotal.value = pendRes.data.data.total
    reviewedList.value = revRes.data.data.records
    reviewedTotal.value = revRes.data.data.total
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

function openReview(reservation: Reservation, action: ReviewAction) {
  reviewTarget.value = reservation
  reviewAction.value = action
  reviewComment.value = ''
  showModal.value = true
}

async function handleReview() {
  if (!reviewTarget.value) return
  reviewing.value = true
  try {
    await submitReview({
      reservationId: reviewTarget.value.id,
      action: reviewAction.value,
      comment: reviewComment.value || undefined,
    })
    message.success(reviewAction.value === 'approve' ? '已通过' : '已拒绝')
    showModal.value = false
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '操作失败')
  } finally {
    reviewing.value = false
  }
}
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-bold text-gray-900">预约审核</h1>

    <NTabs type="line" animated>
      <NTabPane name="pending" :tab="`待审核 (${pendingTotal})`">
        <NDataTable :columns="columns" :data="pendingList" :loading="loading" :bordered="false" />
      </NTabPane>
      <NTabPane name="reviewed" :tab="`已审核 (${reviewedTotal})`">
        <NDataTable :columns="columns" :data="reviewedList" :loading="loading" :bordered="false" />
      </NTabPane>
    </NTabs>

    <NModal v-model:show="showModal" preset="card" title="审核预约" class="max-w-md">
      <div class="space-y-4" v-if="reviewTarget">
        <p class="text-sm text-gray-600">
          {{ reviewTarget.userName }} 申请预约 {{ reviewTarget.equipmentName }}
          （{{ reviewTarget.date }} {{ reviewTarget.startTime }}-{{ reviewTarget.endTime }}）
        </p>
        <NRadioGroup v-model:value="reviewAction">
          <NRadio value="approve">通过</NRadio>
          <NRadio value="reject">拒绝</NRadio>
        </NRadioGroup>
        <NInput v-model:value="reviewComment" type="textarea" :rows="3" placeholder="审核备注（可选）" />
        <div class="flex gap-3 justify-end">
          <NButton @click="showModal = false">取消</NButton>
          <NButton type="primary" :loading="reviewing" @click="handleReview">确认</NButton>
        </div>
      </div>
    </NModal>
  </div>
</template>
