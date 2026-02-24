<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { NButton, NIcon, NSpin, NResult, useMessage, useDialog } from 'naive-ui'
import {
  ArrowBackOutline,
  CalendarOutline,
  CreateOutline,
  TrashOutline,
  BarcodeOutline,
  GridOutline,
  FlaskOutline,
  BusinessOutline,
  CashOutline,
  DocumentTextOutline,
  OpenOutline,
} from '@vicons/ionicons5'
import { getEquipmentDetail, deleteEquipment } from '@/api/modules/equipment'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import { ROLE_ADMIN } from '@/constants/roles'
import StatusBadge from '@/components/common/StatusBadge.vue'
import { formatDate } from '@/utils/date'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

useScrollAnimation()

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const isAdmin = computed(() => hasRole(ROLE_ADMIN))

const equipmentId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})

const pathPrefix = computed(() => route.path.startsWith('/admin') ? '/admin' : '')

const { data: equipment, isLoading: loading, isError } = useQuery({
  queryKey: ['equipment', 'detail', equipmentId],
  queryFn: () => getEquipmentDetail(equipmentId.value).then(r => r.data.data),
})

// Delete mutation
const deleteMutation = useMutation({
  mutationFn: () => deleteEquipment(equipmentId.value),
  onSuccess: () => {
    message.success('设备已删除')
    queryClient.invalidateQueries({ queryKey: ['equipment'] })
    router.push(`${pathPrefix.value}/equipment`)
  },
  onError: () => message.error('删除失败'),
})

function handleDelete() {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除设备「${equipment.value?.name}」吗？此操作不可撤销。`,
    positiveText: '确认删除',
    negativeText: '取消',
    onPositiveClick: () => deleteMutation.mutate(),
  })
}

// Info cards configuration
const infoCardColors = [
  'bg-[#00b4d8]',
  'bg-[#06d6a0]',
  'bg-[#8338ec]',
  'bg-[#ffbe0b]',
  'bg-[#ff006e]',
  'bg-[#00b4d8]',
]

const infoCards = computed(() => {
  if (!equipment.value) return []
  const e = equipment.value
  const cards = [
    {
      label: '序列号',
      value: e.serialNumber,
      icon: BarcodeOutline,
    },
    {
      label: '设备分类',
      value: dictStore.getDictLabel('equipmentCategory', e.category),
      icon: GridOutline,
    },
    {
      label: '所属实验室',
      value: e.labName,
      icon: FlaskOutline,
    },
  ]
  if (e.manufacturer) {
    cards.push({
      label: '制造商',
      value: e.manufacturer,
      icon: BusinessOutline,
    })
  }
  if (e.purchaseDate) {
    cards.push({
      label: '购入日期',
      value: formatDate(e.purchaseDate),
      icon: CalendarOutline,
    })
  }
  if (e.value) {
    cards.push({
      label: '设备价值',
      value: `\u00A5${e.value.toLocaleString()}`,
      icon: CashOutline,
    })
  }
  return cards
})
</script>

<template>
  <div class="min-h-screen p-4 lg:p-8 space-y-6">
    <!-- Loading State -->
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <NSpin size="large" />
    </div>

    <!-- Error State -->
    <NResult v-else-if="isError" status="error" title="加载失败" description="无法获取设备详情，请稍后重试" />

    <template v-else-if="equipment">
      <!-- A. Breadcrumb Navigation -->
      <div class="flex items-center gap-2 text-sm font-mono">
        <button
          class="flex items-center gap-1 text-black font-bold hover:text-[#ff006e] transition-colors cursor-pointer uppercase"
          @click="router.push(`${pathPrefix}/equipment`)"
        >
          <NIcon :size="16"><ArrowBackOutline /></NIcon>
          <span>设备列表</span>
        </button>
        <span class="text-black font-black">/</span>
        <span class="text-black/60 truncate max-w-[200px] font-bold">{{ equipment.name }}</span>
      </div>

      <!-- B. Hero Card -->
      <div
        class="scroll-reveal bg-white border-2 md:border-4 border-black rounded-none overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]"
      >
        <!-- Top image banner -->
        <div class="relative h-56 lg:h-72 overflow-hidden border-b-2 md:border-b-4 border-black">
          <img
            v-if="equipment.image"
            :src="equipment.image"
            :alt="equipment.name"
            class="w-full h-full object-cover"
          />
          <div v-else class="w-full h-full bg-[#8338ec] relative">
            <div class="absolute top-6 right-8 w-32 h-32 bg-[#ffbe0b] border-2 md:border-4 border-black rounded-none rotate-12" />
            <div class="absolute bottom-4 left-6 w-24 h-24 bg-[#ff006e] border-2 md:border-4 border-black rounded-none -rotate-6" />
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-20 h-20 bg-[#00b4d8] border-2 md:border-4 border-black rounded-none" />
          </div>
          <!-- Status badge overlay -->
          <div class="absolute top-4 right-4">
            <StatusBadge :status="equipment.status" />
          </div>
        </div>

        <!-- Below image content -->
        <div class="p-6 lg:p-8 space-y-4">
          <div>
            <h1 class="text-2xl lg:text-3xl font-black uppercase text-black font-mono">{{ equipment.name }}</h1>
            <p v-if="equipment.model" class="text-base font-mono text-black/60 mt-1">{{ equipment.model }}</p>
          </div>

          <div class="flex items-center gap-3">
            <span class="px-3 py-1.5 rounded-none bg-[#06d6a0] border-2 border-black text-black text-xs font-black uppercase font-mono">
              {{ dictStore.getDictLabel('equipmentCategory', equipment.category) }}
            </span>
            <span class="text-sm font-mono text-black/50">{{ equipment.labName }}</span>
          </div>

          <p v-if="equipment.description" class="font-mono text-black/70 leading-relaxed max-w-3xl">
            {{ equipment.description }}
          </p>

          <!-- Action buttons -->
          <div class="flex gap-3 pt-2">
            <NButton
              v-if="equipment.status === 'available'"
              class="!bg-[#ff006e] !text-white !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
              size="large"
              @click="router.push(`/reservation/${equipment.id}`)"
            >
              <template #icon><NIcon><CalendarOutline /></NIcon></template>
              预约此设备
            </NButton>
            <NButton
              v-if="isAdmin"
              class="!bg-[#ffbe0b] !text-black !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
              size="large"
              @click="router.push(`/admin/equipment/${equipment.id}/edit`)"
            >
              <template #icon><NIcon><CreateOutline /></NIcon></template>
              编辑
            </NButton>
            <NButton
              v-if="isAdmin"
              class="!bg-black !text-white !border-2 md:!border-4 !border-black !rounded-none !font-black !shadow-[4px_4px_0px_0px_rgba(0,0,0,0.3)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
              size="large"
              :loading="deleteMutation.isPending.value"
              @click="handleDelete"
            >
              <template #icon><NIcon><TrashOutline /></NIcon></template>
            </NButton>
          </div>
        </div>
      </div>

      <!-- C. Info Cards Grid -->
      <div class="scroll-reveal grid grid-cols-2 lg:grid-cols-3 gap-4">
        <div
          v-for="(card, index) in infoCards"
          :key="card.label"
          class="border-2 md:border-4 border-black rounded-none p-5 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
          :class="infoCardColors[index % infoCardColors.length]"
        >
          <div
            class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center"
          >
            <NIcon :size="20" class="text-black"><component :is="card.icon" /></NIcon>
          </div>
          <p class="text-xs font-black uppercase tracking-wider mt-3 font-mono text-black/70">{{ card.label }}</p>
          <p class="text-sm font-black text-black mt-1 font-mono">{{ card.value }}</p>
        </div>
      </div>

      <!-- D. Manual URL -->
      <a
        v-if="equipment.manualUrl"
        :href="equipment.manualUrl"
        target="_blank"
        rel="noopener noreferrer"
        class="bg-white border-2 md:border-4 border-black rounded-none p-4 flex items-center gap-3 cursor-pointer shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
      >
        <div class="w-10 h-10 rounded-none border-2 border-black bg-[#06d6a0] flex items-center justify-center flex-shrink-0">
          <NIcon :size="20" class="text-black"><DocumentTextOutline /></NIcon>
        </div>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-black font-mono text-black uppercase">查看设备手册</p>
          <p class="text-xs font-mono text-black/50 truncate">{{ equipment.manualUrl }}</p>
        </div>
        <NIcon :size="16" class="text-black flex-shrink-0"><OpenOutline /></NIcon>
      </a>
    </template>
  </div>
</template>
