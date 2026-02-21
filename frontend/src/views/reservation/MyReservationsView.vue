<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { NSelect, NEmpty, NSpin, NPagination, useMessage, NPopconfirm } from 'naive-ui'
import { useRouter } from 'vue-router'
import { getReservationList, cancelReservation } from '@/api/modules/reservation'
import { useAuthStore } from '@/stores/auth'
import { useDictStore } from '@/stores/dict'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import ReservationCard from '@/components/reservation/ReservationCard.vue'

const router = useRouter()
const authStore = useAuthStore()
const dictStore = useDictStore()
const message = useMessage()

const loading = ref(true)
const reservations = ref<Reservation[]>([])
const total = ref(0)
const query = reactive({
  status: null as ReservationStatus | null,
  page: 1,
  size: 12,
})

const statusOptions = dictStore.getDict('reservationStatus').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

async function fetchData() {
  loading.value = true
  try {
    const currentUserId = authStore.user?.id
    if (!currentUserId) {
      reservations.value = []
      total.value = 0
      return
    }
    const { data } = await getReservationList({
      userId: currentUserId,
      status: query.status ?? undefined,
      page: query.page,
      size: query.size,
    })
    reservations.value = data.data.records
    total.value = data.data.total
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

async function handleCancel(id: number) {
  try {
    await cancelReservation(id)
    message.success('预约已取消')
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '取消失败')
  }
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
        @update:value="() => { query.page = 1; fetchData() }"
      />
    </div>

    <NSpin :show="loading">
      <div v-if="reservations.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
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
        @update:page="(p) => { query.page = p; fetchData() }"
      />
    </div>
  </div>
</template>
