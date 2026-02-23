<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  NButton,
  NIcon,
  NSpin,
  NResult,
  NModal,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NSelect,
  useMessage,
  useDialog,
} from 'naive-ui'
import {
  ArrowBackOutline,
  LocationOutline,
  LayersOutline,
  PersonOutline,
  TimeOutline,
  PeopleOutline,
  HardwareChipOutline,
  CreateOutline,
  TrashOutline,
  AddOutline,
} from '@vicons/ionicons5'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { getLabDetail, updateLab, deleteLab } from '@/api/modules/lab'
import { getEquipmentList } from '@/api/modules/equipment'
import { getUserList } from '@/api/modules/user'
import type { LabCreateParams } from '@/api/types/lab'
import type { Equipment } from '@/api/types/equipment'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'
import { usePermission } from '@/composables/usePermission'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import { ROLE_ADMIN } from '@/constants/roles'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const queryClient = useQueryClient()
const { hasRole } = usePermission()
const isAdmin = computed(() => hasRole(ROLE_ADMIN))

useScrollAnimation()

const labId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})

const pathPrefix = computed(() => route.path.startsWith('/admin') ? '/admin' : '')

// Lab detail query
const { data: lab, isLoading: labLoading, isError: labError } = useQuery({
  queryKey: ['labs', 'detail', labId],
  queryFn: () => getLabDetail(labId.value).then(r => r.data.data),
})

// Equipment list query
const { data: equipPageData, isLoading: equipLoading } = useQuery({
  queryKey: ['equipment', 'list', { labId }],
  queryFn: () => getEquipmentList({ labId: labId.value, page: 1, size: 20 }).then(r => r.data.data),
})

const equipmentList = computed<Equipment[]>(() => equipPageData.value?.records ?? [])
const availableCount = computed(() => equipmentList.value.filter(e => e.status === 'available').length)
const loading = computed(() => labLoading.value || equipLoading.value)

// Status badge helpers
function getStatusInfo(status: string) {
  const map: Record<string, { text: string; bgClass: string; textClass: string; dotClass: string }> = {
    open: { text: '开放中', bgClass: 'bg-emerald-50', textClass: 'text-emerald-700', dotClass: 'bg-emerald-500 animate-pulse' },
    closed: { text: '已关闭', bgClass: 'bg-red-50', textClass: 'text-red-700', dotClass: 'bg-red-500' },
    maintenance: { text: '维护中', bgClass: 'bg-amber-50', textClass: 'text-amber-700', dotClass: 'bg-amber-500' },
  }
  return map[status] ?? map.open
}

// Delete mutation
const deleteMutation = useMutation({
  mutationFn: () => deleteLab(labId.value),
  onSuccess: () => {
    message.success('删除成功')
    queryClient.invalidateQueries({ queryKey: ['labs'] })
    router.push(`${pathPrefix.value}/labs`)
  },
  onError: () => message.error('删除失败'),
})

function handleDelete() {
  dialog.warning({
    title: '确认删除',
    content: `确定要删除实验室「${lab.value?.name}」吗？此操作不可撤销。`,
    positiveText: '确认删除',
    negativeText: '取消',
    onPositiveClick: () => deleteMutation.mutate(),
  })
}

// Edit modal
const showModal = ref(false)
const formData = reactive<LabCreateParams>({
  name: '',
  location: '',
  building: '',
  floor: 1,
  roomNumber: '',
  managerId: 0,
  capacity: 30,
  openTime: '08:00',
  closeTime: '22:00',
  description: '',
})

function openEdit() {
  if (!lab.value) return
  Object.assign(formData, {
    name: lab.value.name,
    location: lab.value.location ?? '',
    building: lab.value.building,
    floor: lab.value.floor,
    roomNumber: lab.value.roomNumber,
    managerId: lab.value.managerId,
    capacity: lab.value.capacity,
    openTime: lab.value.openTime,
    closeTime: lab.value.closeTime,
    description: lab.value.description ?? '',
  })
  showModal.value = true
}

// User list for manager select
const { data: userPageData } = useQuery({
  queryKey: ['users', 'list', { page: 1, size: 100 }],
  queryFn: () => getUserList({ page: 1, size: 100 }).then(r => r.data.data),
  enabled: showModal,
})
const userOptions = computed(() =>
  (userPageData.value?.records ?? []).map(u => ({ label: u.realName, value: u.id }))
)

// Update mutation
const updateMutation = useMutation({
  mutationFn: () => updateLab(labId.value, formData),
  onSuccess: () => {
    message.success('更新成功')
    queryClient.invalidateQueries({ queryKey: ['labs'] })
    showModal.value = false
  },
  onError: () => message.error('更新失败'),
})

// Navigation handlers
function handleBook(equipmentId: number) {
  router.push(`/reservation/${equipmentId}`)
}
function handleEquipDetail(id: number) {
  router.push(`${pathPrefix.value}/equipment/${id}`)
}
</script>

<template>
  <div class="min-h-screen p-4 lg:p-8 space-y-6">
    <!-- Loading State -->
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <NSpin size="large" />
    </div>

    <!-- Error State -->
    <NResult v-else-if="labError" status="error" title="加载失败" description="无法获取实验室详情，请稍后重试" />

    <template v-else-if="lab">
      <!-- A. Breadcrumb Navigation -->
      <div class="flex items-center gap-2 text-sm animate-fade-in-up">
        <button
          class="flex items-center gap-1 text-gray-500 hover:text-emerald-600 transition-colors cursor-pointer"
          @click="router.push(`${pathPrefix}/labs`)"
        >
          <NIcon :size="16"><ArrowBackOutline /></NIcon>
          <span>实验室列表</span>
        </button>
        <span class="text-gray-300">/</span>
        <span class="text-gray-900 font-medium">{{ lab.name }}</span>
      </div>

      <!-- B. Hero Card -->
      <div
        class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl overflow-hidden animate-fade-in-up"
        style="animation-delay: 60ms"
      >
        <!-- Gradient top bar -->
        <div class="h-32 lg:h-40 bg-gradient-to-r from-green-400 to-emerald-600 relative overflow-hidden">
          <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
          <div class="absolute -bottom-6 -left-6 w-28 h-28 bg-white/10 rounded-full" />
          <img
            v-if="lab.image"
            :src="lab.image"
            :alt="lab.name"
            class="absolute inset-0 w-full h-full object-cover opacity-30"
          />
        </div>
        <!-- Content area -->
        <div class="p-6 lg:p-8">
          <div class="flex items-start justify-between">
            <div>
              <div class="flex items-center gap-3">
                <h1 class="text-2xl lg:text-3xl font-bold text-gray-900 tracking-tight">{{ lab.name }}</h1>
                <span
                  class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium"
                  :class="[getStatusInfo(lab.status).bgClass, getStatusInfo(lab.status).textClass]"
                >
                  <span class="w-1.5 h-1.5 rounded-full" :class="getStatusInfo(lab.status).dotClass" />
                  {{ getStatusInfo(lab.status).text }}
                </span>
              </div>
              <p v-if="lab.description" class="mt-3 text-gray-500 max-w-2xl leading-relaxed">{{ lab.description }}</p>
            </div>
            <!-- Admin actions -->
            <div v-if="isAdmin" class="flex items-center gap-2">
              <NButton secondary @click="openEdit">
                <template #icon><NIcon><CreateOutline /></NIcon></template>
                编辑
              </NButton>
              <NButton type="error" ghost @click="handleDelete">
                <template #icon><NIcon><TrashOutline /></NIcon></template>
                删除
              </NButton>
            </div>
          </div>
        </div>
      </div>

      <!-- C. Info Grid -->
      <div class="grid grid-cols-2 lg:grid-cols-3 gap-4">
        <!-- Location -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 120ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-emerald-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-emerald-500"><LocationOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">位置</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.building }} {{ lab.roomNumber }}</p>
          </div>
        </div>

        <!-- Floor -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 180ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-blue-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-blue-500"><LayersOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">楼层</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.floor }}F</p>
          </div>
        </div>

        <!-- Manager -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 240ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-purple-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-purple-500"><PersonOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">负责人</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.manager }}</p>
          </div>
        </div>

        <!-- Hours -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 300ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-amber-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-amber-500"><TimeOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">开放时间</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.openTime }} - {{ lab.closeTime }}</p>
          </div>
        </div>

        <!-- Capacity -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 360ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-cyan-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-cyan-500"><PeopleOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">容纳人数</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.capacity }} 人</p>
          </div>
        </div>

        <!-- Equipment Count -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-2xl p-5 flex items-center gap-4 animate-fade-in-up"
          style="animation-delay: 420ms"
        >
          <div class="w-11 h-11 rounded-2xl bg-rose-50 flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-rose-500"><HardwareChipOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-gray-400 uppercase tracking-wider">设备数量</p>
            <p class="text-sm font-semibold text-gray-900 mt-0.5">{{ lab.equipmentCount }} 台</p>
          </div>
        </div>
      </div>

      <!-- D. Stats Row -->
      <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <!-- Total Equipment -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 text-center animate-fade-in-up"
          style="animation-delay: 480ms"
        >
          <div class="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-blue-500"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-2xl font-bold text-gray-900 animate-count-up">{{ lab.equipmentCount ?? 0 }}</p>
          <p class="text-sm text-gray-500 mt-1">设备总数</p>
        </div>

        <!-- Available Equipment -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 text-center animate-fade-in-up"
          style="animation-delay: 540ms"
        >
          <div class="w-12 h-12 rounded-2xl bg-emerald-50 flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-emerald-500"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-2xl font-bold text-emerald-600 animate-count-up">{{ availableCount }}</p>
          <p class="text-sm text-gray-500 mt-1">可用设备</p>
        </div>

        <!-- Capacity -->
        <div
          class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 text-center animate-fade-in-up"
          style="animation-delay: 600ms"
        >
          <div class="w-12 h-12 rounded-2xl bg-purple-50 flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-purple-500"><PeopleOutline /></NIcon>
          </div>
          <p class="text-2xl font-bold text-gray-900 animate-count-up">{{ lab.capacity }}</p>
          <p class="text-sm text-gray-500 mt-1">容纳人数</p>
        </div>
      </div>

      <!-- E. Equipment Section -->
      <div class="scroll-reveal">
        <div class="flex items-center justify-between mb-4">
          <div class="flex items-center gap-3">
            <h2 class="text-lg font-semibold text-gray-900">实验室设备</h2>
            <span class="px-2.5 py-0.5 rounded-full bg-emerald-50 text-emerald-600 text-xs font-medium">
              {{ equipmentList.length }} 台
            </span>
          </div>
          <NButton text type="primary" @click="router.push(`${pathPrefix}/equipment?labId=${labId}`)">
            查看全部 ->
          </NButton>
        </div>

        <div v-if="equipmentList.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          <div
            v-for="(e, index) in equipmentList"
            :key="e.id"
            class="animate-fade-in-up"
            :style="{ animationDelay: `${(index + 1) * 60}ms` }"
          >
            <EquipmentCard :equipment="e" @book="handleBook" @detail="handleEquipDetail" />
          </div>
        </div>

        <div v-else class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-12 text-center">
          <div class="w-16 h-16 rounded-3xl bg-gray-50 flex items-center justify-center mx-auto mb-4">
            <NIcon :size="32" class="text-gray-300"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-gray-500 mb-1">该实验室暂无设备</p>
          <p class="text-sm text-gray-400">设备信息将在录入后展示在这里</p>
          <NButton
            v-if="isAdmin"
            type="primary"
            class="mt-4"
            @click="router.push(`${pathPrefix}/equipment/create`)"
          >
            <template #icon><NIcon><AddOutline /></NIcon></template>
            添加设备
          </NButton>
        </div>
      </div>
    </template>

    <!-- Edit Modal -->
    <NModal
      v-model:show="showModal"
      preset="card"
      title="编辑实验室"
      :style="{ width: '640px' }"
      :mask-closable="false"
    >
      <NForm :model="formData" label-placement="left" label-width="80px">
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem label="名称" path="name">
            <NInput v-model:value="formData.name" placeholder="实验室名称" />
          </NFormItem>
          <NFormItem label="楼栋" path="building">
            <NInput v-model:value="formData.building" placeholder="所在楼栋" />
          </NFormItem>
          <NFormItem label="楼层" path="floor">
            <NInputNumber v-model:value="formData.floor" :min="1" :max="99" class="w-full" placeholder="楼层" />
          </NFormItem>
          <NFormItem label="房间号" path="roomNumber">
            <NInput v-model:value="formData.roomNumber" placeholder="房间号" />
          </NFormItem>
          <NFormItem label="容量" path="capacity">
            <NInputNumber v-model:value="formData.capacity" :min="1" :max="500" class="w-full" placeholder="容纳人数" />
          </NFormItem>
          <NFormItem label="负责人" path="managerId">
            <NSelect
              v-model:value="formData.managerId"
              :options="userOptions"
              placeholder="选择负责人"
              filterable
            />
          </NFormItem>
          <NFormItem label="开放时间" path="openTime">
            <NInput v-model:value="formData.openTime" placeholder="如 08:00" />
          </NFormItem>
          <NFormItem label="关闭时间" path="closeTime">
            <NInput v-model:value="formData.closeTime" placeholder="如 22:00" />
          </NFormItem>
        </div>
        <NFormItem label="描述" path="description">
          <NInput
            v-model:value="formData.description"
            type="textarea"
            placeholder="实验室描述（选填）"
            :rows="3"
          />
        </NFormItem>
      </NForm>
      <template #footer>
        <div class="flex justify-end gap-3">
          <NButton @click="showModal = false">取消</NButton>
          <NButton type="primary" :loading="updateMutation.isPending.value" @click="updateMutation.mutate()">
            保存
          </NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>
