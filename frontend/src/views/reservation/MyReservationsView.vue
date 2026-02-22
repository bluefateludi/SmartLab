<script setup lang="ts">
import { reactive, computed } from 'vue'
import { NSelect, NEmpty, NSpin, NPagination, NResult, useMessage, NPopconfirm } from 'naive-ui'
import { useRouter } from 'vue-router'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { getReservationList, cancelReservation } from '@/api/modules/reservation'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import ReservationCard from '@/components/reservation/ReservationCard.vue'

const router = useRouter()
const authStore = useAuthStore()
const dictStore = useDictStore()
const message = useMessage()
const queryClient = useQueryClient()

const query = reactive({
  status: null as ReservationStatus | null,
  page: 1,
  size: 12,
})

const statusOptions = dictStore.getDict('reservationStatus').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const currentUserId = computed(() => authStore.user?.id)

const queryParams = computed(() => ({
  userId: currentUserId.value!,
  status: query.status ?? undefined,
  page: query.page,
  size: query.size,
}))

const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['reservations', 'list', queryParams],
  queryFn: () => getReservationList(queryParams.value).then(r => r.data.data),
  enabled: computed(() => !!currentUserId.value),
  placeholderData: (prev: unknown) => prev,
})

const reservations = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

const cancelMutation = useMutation({
  mutationFn: cancelReservation,
  onSuccess: () => {
    message.success('预约已取消')
    queryClient.invalidateQueries({ queryKey: ['reservations'] })
  },
  onError: () => {
    message.error('取消失败')
  },
})

function handleCancel(id: number) {
  cancelMutation.mutate(id)
}

function handleDetail(id: number) {
  router.push(`/my-reservations/${id}`)
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-900">我的预约</h1>
      <NSelect
        v-model:value="query.status"
        :options="statusOptions"
        placeholder="全部状态"
        clearable
        class="w-36"
        @update:value="() => { query.page = 1 }"
      />
    </div>

    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取预约列表，请稍后重试" />
      <div v-else-if="reservations.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <ReservationCard
          v-for="r in reservations"
          :key="r.id"
          :reservation="r"
          @cancel="handleCancel"
          @detail="handleDetail"
        />
      </div>
      <NEmpty v-else description="暂无预约记录" />
    </NSpin>

    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p: number) => { query.page = p }"
      />
    </div>
  </div>
</template>
