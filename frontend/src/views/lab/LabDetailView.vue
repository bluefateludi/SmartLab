<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NDescriptions,
  NDescriptionsItem,
  NTag,
  NButton,
  NIcon,
  NSpin,
  NEmpty,
} from 'naive-ui'
import { ArrowBackOutline, LocationOutline, TimeOutline, PeopleOutline, HardwareChipOutline } from '@vicons/ionicons5'
import { getLabDetail } from '@/api/modules/lab'
import { getEquipmentList } from '@/api/modules/equipment'
import type { Lab } from '@/api/types/lab'
import type { Equipment } from '@/api/types/equipment'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const lab = ref<Lab | null>(null)
const equipmentList = ref<Equipment[]>([])

const statusTag: Record<string, { type: 'success' | 'error' | 'warning'; text: string }> = {
  open: { type: 'success', text: '开放中' },
  closed: { type: 'error', text: '已关闭' },
  maintenance: { type: 'warning', text: '维护中' },
}

onMounted(async () => {
  const id = Number(route.params.id)
  try {
    const [labRes, equipRes] = await Promise.all([
      getLabDetail(id),
      getEquipmentList({ labId: id, page: 1, size: 20 }),
    ])
    lab.value = labRes.data.data
    equipmentList.value = equipRes.data.data.records
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
})

function handleBook(equipmentId: number) {
  router.push(`/reservation/${equipmentId}`)
}
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <template v-if="lab">
        <NCard>
          <div class="flex items-start justify-between mb-4">
            <div>
              <h1 class="text-2xl font-bold text-gray-900">{{ lab.name }}</h1>
              <p v-if="lab.description" class="text-gray-500 mt-1">{{ lab.description }}</p>
            </div>
            <NTag :type="statusTag[lab.status]?.type ?? 'default'" size="medium" round>
              {{ statusTag[lab.status]?.text ?? lab.status }}
            </NTag>
          </div>
          <NDescriptions :column="2" label-placement="left" bordered>
            <NDescriptionsItem label="位置">
              <NIcon class="align-middle mr-1"><LocationOutline /></NIcon>
              {{ lab.building }} {{ lab.floor }}F {{ lab.roomNumber }}
            </NDescriptionsItem>
            <NDescriptionsItem label="负责人">{{ lab.manager }}</NDescriptionsItem>
            <NDescriptionsItem label="开放时间">
              <NIcon class="align-middle mr-1"><TimeOutline /></NIcon>
              {{ lab.openTime }} - {{ lab.closeTime }}
            </NDescriptionsItem>
            <NDescriptionsItem label="容纳人数">
              <NIcon class="align-middle mr-1"><PeopleOutline /></NIcon>
              {{ lab.capacity }} 人
            </NDescriptionsItem>
            <NDescriptionsItem label="设备数量">
              <NIcon class="align-middle mr-1"><HardwareChipOutline /></NIcon>
              {{ lab.equipmentCount }} 台
            </NDescriptionsItem>
          </NDescriptions>
        </NCard>

        <section>
          <h2 class="text-lg font-semibold text-gray-900 mb-4">实验室设备</h2>
          <div v-if="equipmentList.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
            <EquipmentCard
              v-for="e in equipmentList"
              :key="e.id"
              :equipment="e"
              @book="handleBook"
              @detail="(id) => router.push(`${$route.path.startsWith('/admin') ? '/admin' : ''}/equipment/${id}`)"
            />
          </div>
          <NEmpty v-else description="该实验室暂无设备" />
        </section>
      </template>
    </NSpin>
  </div>
</template>
