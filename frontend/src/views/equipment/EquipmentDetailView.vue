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
const infoCards = computed(() => {
  if (!equipment.value) return []
  const e = equipment.value
  const cards = [
    {
      label: '序列号',
      value: e.serialNumber,
      bgClass: 'bg-blue-50',
      textClass: 'text-blue-500',
      icon: BarcodeOutline,
    },
    {
      label: '设备分类',
      value: dictStore.getDictLabel('equipmentCategory', e.category),
      bgClass: 'bg-emerald-50',
      textClass: 'text-emerald-500',
      icon: GridOutline,
    },
    {
      label: '所属实验室',
      value: e.labName,
      bgClass: 'bg-purple-50',
      textClass: 'text-purple-500',
      icon: FlaskOutline,
    },
  ]
  if (e.manufacturer) {
    cards.push({
      label: '制造商',
      value: e.manufacturer,
      bgClass: 'bg-amber-50',
      textClass: 'text-amber-500',
      icon: BusinessOutline,
    })
  }
  if (e.purchaseDate) {
    cards.push({
      label: '购入日期',
      value: formatDate(e.purchaseDate),
      bgClass: 'bg-cyan-50',
      textClass: 'text-cyan-500',
      icon: CalendarOutline,
    })
  }
  if (e.value) {
    cards.push({
      label: '设备价值',
      value: `\u00A5${e.value.toLocaleString()}`,
      bgClass: 'bg-rose-50',
      textClass: 'text-rose-500',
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
      <div class="flex items-center gap-2 text-sm animate-fade-in-up">
        <button
          class="flex items-center gap-1 text-gray-500 hover:text-emerald-600 transition-colors cursor-pointer"
          @click="router.push(`${pathPrefix}/equipment`)"
        >
          <NIcon :size="16"><ArrowBackOutline /></NIcon>
          <span>设备列表</span>
        </button>
        <span class="text-gray-300">/</span>
        <span class="text-gray-500 truncate max-w-[200px]">{{ equipment.name }}</span>
      </div>

      <!-- B. Hero Card -->
      <div
        class="bg-white/70 backdrop-blur-xl border border-gray-100/80 rounded-3xl overflow-hidden animate-fade-in-up"
        style="animation-delay: 60ms"
      >
        <!-- Top image banner -->
        <div class="relative h-56 lg:h-72 overflow-hidden">
          <img
            v-if="equipment.image"
            :src="equipment.image"
            :alt="equipment.name"
            class="w-full h-full object-cover"
          />
          <div v-else class="w-full h-full bg-gradient-to-br from-green-400 to-emerald-600 relative">
            <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
            <div class="absolute -bottom-6 -left-6 w-28 h-28 bg-white/10 rounded-full" />
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-24 h-24 bg-white/10 rounded-full" />
          </div>
          <!-- Status badge overlay -->
          <div class="absolute top-4 right-4">
            <StatusBadge :status="equipment.status" />
          </div>
        </div>

        <!-- Below image content -->
        <div class="p-6 lg:p-8 space-y-4">
          <div>
            <h1 class="text-2xl lg:text-3xl font-bold text-gray-900">{{ equipment.name }}</h1>
            <p v-if="equipment.model" class="text-base text-gray-500 mt-1">{{ equipment.model }}</p>
          </div>

          <div class="flex items-center gap-3">
            <span class="px-3 py-1.5 rounded-full bg-emerald-50 text-emerald-700 text-xs font-medium">
              {{ dictStore.getDictLabel('equipmentCategory', equipment.category) }}
            </span>
            <span class="text-sm text-gray-400">{{ equipment.labName }}</span>
          </div>

          <p v-if="equipment.description" class="text-gray-600 leading-relaxed max-w-3xl">
            {{ equipment.description }}
          </p>

          <!-- Action buttons -->
          <div class="flex gap-3 pt-2">
            <NButton
              v-if="equipment.status === 'available'"
              type="primary"
              size="large"
              round
              @click="router.push(`/reservation/${equipment.id}`)"
            >
              <template #icon><NIcon><CalendarOutline /></NIcon></template>
              预约此设备
            </NButton>
            <NButton
              v-if="isAdmin"
              secondary
              size="large"
              round
              @click="router.push(`/admin/equipment/${equipment.id}/edit`)"
            >
              <template #icon><NIcon><CreateOutline /></NIcon></template>
              编辑
            </NButton>
            <NButton
              v-if="isAdmin"
              type="error"
              ghost
              circle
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
      <div class="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <div
          v-for="(card, index) in infoCards"
          :key="card.label"
          class="bg-white/70 backdrop-blur-xl border border-gray-100/80 rounded-2xl p-5 animate-fade-in-up"
          :style="{ animationDelay: `${(index + 2) * 60}ms` }"
        >
          <div
            class="w-11 h-11 rounded-xl flex items-center justify-center"
            :class="card.bgClass"
          >
            <NIcon :size="20" :class="card.textClass"><component :is="card.icon" /></NIcon>
          </div>
          <p class="text-xs text-gray-400 uppercase tracking-wider mt-3">{{ card.label }}</p>
          <p class="text-sm font-semibold text-gray-900 mt-1">{{ card.value }}</p>
        </div>
      </div>

      <!-- D. Manual URL -->
      <a
        v-if="equipment.manualUrl"
        :href="equipment.manualUrl"
        target="_blank"
        rel="noopener noreferrer"
        class="bg-white/70 backdrop-blur-xl border border-gray-100/80 rounded-2xl p-4 flex items-center gap-3 cursor-pointer hover:bg-white/90 transition-colors animate-fade-in-up"
        :style="{ animationDelay: `${(infoCards.length + 2) * 60}ms` }"
      >
        <div class="w-10 h-10 rounded-xl bg-emerald-50 flex items-center justify-center flex-shrink-0">
          <NIcon :size="20" class="text-emerald-500"><DocumentTextOutline /></NIcon>
        </div>
        <div class="flex-1 min-w-0">
          <p class="text-sm font-medium text-gray-900">查看设备手册</p>
          <p class="text-xs text-gray-400 truncate">{{ equipment.manualUrl }}</p>
        </div>
        <NIcon :size="16" class="text-gray-300 flex-shrink-0"><OpenOutline /></NIcon>
      </a>
    </template>
  </div>
</template>
