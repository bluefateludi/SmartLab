<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import {
  NCard,
  NDescriptions,
  NDescriptionsItem,
  NTag,
  NTimeline,
  NTimelineItem,
  NButton,
  NIcon,
  NSpin,
  NResult,
} from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { getOrderByReservation } from '@/api/modules/review'
import { getReservation } from '@/api/modules/reservation'
import type { Reservation } from '@/api/types/reservation'
import type { Order } from '@/api/types/review'
import { formatDateTime } from '@/utils/date'

const route = useRoute()
const router = useRouter()

const reservationId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})

const { data: reservation, isLoading: resLoading, isError: resError } = useQuery({
  queryKey: ['reservations', 'detail', reservationId],
  queryFn: () => getReservation(reservationId.value).then(r => r.data.data),
})

const { data: order, isLoading: orderLoading, isError: orderError } = useQuery({
  queryKey: ['order', reservationId],
  queryFn: () => getOrderByReservation(reservationId.value).then(r => r.data.data).catch(() => null),
})

const loading = computed(() => resLoading.value || orderLoading.value)
const hasError = computed(() => resError.value || orderError.value)

const statusType: Record<string, 'warning' | 'success' | 'error' | 'default' | 'info'> = {
  pending: 'warning', approved: 'success', rejected: 'error',
  cancelled: 'default', completed: 'info', 'in-use': 'success',
}
const statusLabel: Record<string, string> = {
  pending: '待审核', approved: '已通过', rejected: '已拒绝',
  cancelled: '已取消', completed: '已完成', 'in-use': '使用中',
}
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取订单详情，请稍后重试" />
      <template v-else-if="reservation">
        <NCard title="预约详情">
          <div class="flex items-start justify-between mb-4">
            <h2 class="text-xl font-bold text-gray-900">{{ reservation.equipmentName }}</h2>
            <NTag :type="statusType[reservation.status] ?? 'default'" size="medium" round>
              {{ statusLabel[reservation.status] ?? reservation.status }}
            </NTag>
          </div>
          <NDescriptions :column="2" label-placement="left" bordered>
            <NDescriptionsItem label="申请人">{{ reservation.userName }}</NDescriptionsItem>
            <NDescriptionsItem label="实验室">{{ reservation.labName }}</NDescriptionsItem>
            <NDescriptionsItem label="预约日期">{{ reservation.date }}</NDescriptionsItem>
            <NDescriptionsItem label="预约时段">{{ reservation.startTime }} - {{ reservation.endTime }}</NDescriptionsItem>
            <NDescriptionsItem label="使用目的">{{ reservation.purpose }}</NDescriptionsItem>
            <NDescriptionsItem label="参与人数">{{ reservation.participants }} 人</NDescriptionsItem>
            <NDescriptionsItem v-if="reservation.remark" label="备注" :span="2">{{ reservation.remark }}</NDescriptionsItem>
            <NDescriptionsItem v-if="reservation.reviewerName" label="审核人">{{ reservation.reviewerName }}</NDescriptionsItem>
            <NDescriptionsItem v-if="reservation.reviewComment" label="审核意见">{{ reservation.reviewComment }}</NDescriptionsItem>
            <NDescriptionsItem label="提交时间">{{ formatDateTime(reservation.createdAt) }}</NDescriptionsItem>
            <NDescriptionsItem label="更新时间">{{ formatDateTime(reservation.updatedAt) }}</NDescriptionsItem>
          </NDescriptions>
        </NCard>

        <NCard v-if="order" title="订单时间线">
          <NTimeline>
            <NTimelineItem
              v-for="(event, i) in order.timeline"
              :key="i"
              :type="i === order.timeline.length - 1 ? 'success' : 'default'"
            >
              <template #header>
                <span class="font-medium">{{ event.action }}</span>
                <span class="text-xs text-gray-400 ml-2">{{ formatDateTime(event.timestamp) }}</span>
              </template>
              <div class="text-sm text-gray-500">
                <span>操作人：{{ event.operator }}</span>
                <span v-if="event.comment" class="ml-2">· {{ event.comment }}</span>
              </div>
            </NTimelineItem>
          </NTimeline>
        </NCard>
      </template>
    </NSpin>
  </div>
</template>
