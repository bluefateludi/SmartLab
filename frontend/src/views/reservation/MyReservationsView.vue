<script setup lang="ts">
import { reactive, computed } from 'vue'
import { NSelect, NIcon, NSpin, NPagination, NResult, useMessage, NPopconfirm } from 'naive-ui'
import { CalendarOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { getReservationList, cancelReservation } from '@/api/modules/reservation'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import ReservationCard from '@/components/reservation/ReservationCard.vue'
import { MY_RESERVATIONS_TEXT } from '@/constants/reservation'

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
    message.success(MY_RESERVATIONS_TEXT.cancelSuccess)
    queryClient.invalidateQueries({ queryKey: ['reservations'] })
  },
  onError: () => {
    message.error(MY_RESERVATIONS_TEXT.cancelFailed)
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
  <div class="space-y-4">
    <div class="flex items-center justify-between flex-wrap gap-4">
      <h1 class="text-2xl font-black uppercase font-mono text-black bg-[#8338ec] text-white px-4 py-2 border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">{{ MY_RESERVATIONS_TEXT.title }}</h1>
      <NSelect
        v-model:value="query.status"
        :options="statusOptions"
        :placeholder="MY_RESERVATIONS_TEXT.statusPlaceholder"
        clearable
        class="w-36"
        @update:value="() => { query.page = 1 }"
      />
    </div>

    <div class="flex items-center gap-3 font-mono font-black text-black border-4 border-black bg-[#ffbe0b] px-4 py-2 rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] inline-flex">
      <span>{{ MY_RESERVATIONS_TEXT.totalPrefix }} <strong class="text-black underline decoration-4">{{ total }}</strong> {{ MY_RESERVATIONS_TEXT.totalSuffix }}</span>
    </div>

    <NSpin :show="loading">
      <NResult
        v-if="isError"
        status="error"
        :title="MY_RESERVATIONS_TEXT.loadFailedTitle"
        :description="MY_RESERVATIONS_TEXT.loadFailedDescription"
      />
      <div v-else-if="reservations.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <div v-for="(r, index) in reservations" :key="r.id" class="animate-fade-in-up" :style="{ animationDelay: `${(index + 1) * 50}ms` }">
          <ReservationCard
            :reservation="r"
            @cancel="handleCancel"
            @detail="handleDetail"
          />
        </div>
      </div>
      <div v-else class="flex flex-col items-center py-10 border-4 border-black bg-white rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
        <div class="w-14 h-14 border-4 border-black bg-[#ffbe0b] flex items-center justify-center mb-3 rounded-none">
          <NIcon size="28" color="#000"><CalendarOutline /></NIcon>
        </div>
        <p class="font-mono font-black text-black mb-3">{{ MY_RESERVATIONS_TEXT.emptyText }}</p>
        <button
          class="border-4 border-black bg-[#00b4d8] text-white px-6 py-2 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
          @click="router.push('/equipment')"
        >
          {{ MY_RESERVATIONS_TEXT.toReservationButton }}
        </button>
      </div>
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
