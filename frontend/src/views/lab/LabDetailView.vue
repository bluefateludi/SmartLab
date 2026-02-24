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
    open: { text: '开放中', bgClass: 'bg-[#06d6a0]', textClass: 'text-black font-black', dotClass: 'bg-black' },
    closed: { text: '已关闭', bgClass: 'bg-[#ff006e]', textClass: 'text-white font-black', dotClass: 'bg-white' },
    maintenance: { text: '维护中', bgClass: 'bg-[#ffbe0b]', textClass: 'text-black font-black', dotClass: 'bg-black' },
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
  <div class="min-h-screen p-4 lg:p-8 space-y-6 font-mono">
    <!-- Loading State -->
    <div v-if="loading" class="flex items-center justify-center min-h-[60vh]">
      <NSpin size="large" />
    </div>

    <!-- Error State -->
    <NResult v-else-if="labError" status="error" title="加载失败" description="无法获取实验室详情，请稍后重试" />

    <template v-else-if="lab">
      <!-- A. Breadcrumb Navigation -->
      <div class="flex items-center gap-2 text-sm font-black uppercase">
        <button
          class="flex items-center gap-1 text-black hover:text-[#ff006e] transition-all cursor-pointer border-2 border-black rounded-none px-2 py-1 bg-[#ffbe0b] shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px]"
          @click="router.push(`${pathPrefix}/labs`)"
        >
          <NIcon :size="16"><ArrowBackOutline /></NIcon>
          <span>实验室列表</span>
        </button>
        <span class="text-black font-black">/</span>
        <span class="text-black font-black bg-[#00b4d8] border-2 border-black px-2 py-1 rounded-none">{{ lab.name }}</span>
      </div>

      <!-- B. Hero Card -->
      <div class="scroll-reveal bg-white border-4 border-black rounded-none overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
        <!-- Color top bar -->
        <div class="h-32 lg:h-40 bg-[#8338ec] relative overflow-hidden border-b-4 border-black">
          <!-- Decorative elements -->
          <div class="absolute -top-4 -right-4 w-28 h-28 bg-[#ff006e] border-4 border-black rounded-none rotate-[15deg]" />
          <div class="absolute -bottom-4 -left-4 w-24 h-24 bg-[#ffbe0b] border-4 border-black rounded-none rotate-[-10deg]" />
          <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-16 h-16 bg-[#06d6a0] border-4 border-black rounded-none rotate-[45deg]" />
          <img
            v-if="lab.image"
            :src="lab.image"
            :alt="lab.name"
            class="absolute inset-0 w-full h-full object-cover opacity-30"
          />
        </div>
        <!-- Content area -->
        <div class="p-6 lg:p-8">
          <div class="flex items-start justify-between flex-wrap gap-4">
            <div>
              <div class="flex items-center gap-3 flex-wrap">
                <h1 class="text-2xl lg:text-4xl font-black uppercase text-black tracking-tight">{{ lab.name }}</h1>
                <span
                  class="inline-flex items-center gap-1.5 px-3 py-1 rounded-none text-xs font-black uppercase border-2 border-black"
                  :class="lab.status === 'open' ? 'bg-[#06d6a0] text-black' : lab.status === 'closed' ? 'bg-[#ff006e] text-white' : 'bg-[#ffbe0b] text-black'"
                >
                  {{ getStatusInfo(lab.status).text }}
                </span>
              </div>
              <p v-if="lab.description" class="mt-3 text-black max-w-2xl leading-relaxed font-mono">{{ lab.description }}</p>
            </div>
            <!-- Admin actions -->
            <div v-if="isAdmin" class="flex items-center gap-2">
              <button
                class="bg-[#00b4d8] text-black font-black uppercase px-4 py-2 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer flex items-center gap-2"
                @click="openEdit"
              >
                <NIcon :size="16"><CreateOutline /></NIcon>
                编辑
              </button>
              <button
                class="bg-[#ff006e] text-white font-black uppercase px-4 py-2 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer flex items-center gap-2"
                @click="handleDelete"
              >
                <NIcon :size="16"><TrashOutline /></NIcon>
                删除
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- C. Info Grid -->
      <div class="scroll-reveal grid grid-cols-2 lg:grid-cols-3 gap-4">
        <!-- Location -->
        <div class="bg-[#06d6a0] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><LocationOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-black/70 uppercase tracking-wider font-black">位置</p>
            <p class="text-sm font-black text-black mt-0.5">{{ lab.building }} {{ lab.roomNumber }}</p>
          </div>
        </div>

        <!-- Floor -->
        <div class="bg-[#00b4d8] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><LayersOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-black/70 uppercase tracking-wider font-black">楼层</p>
            <p class="text-sm font-black text-black mt-0.5">{{ lab.floor }}F</p>
          </div>
        </div>

        <!-- Manager -->
        <div class="bg-[#8338ec] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><PersonOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-white/70 uppercase tracking-wider font-black">负责人</p>
            <p class="text-sm font-black text-white mt-0.5">{{ lab.manager }}</p>
          </div>
        </div>

        <!-- Hours -->
        <div class="bg-[#ffbe0b] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><TimeOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-black/70 uppercase tracking-wider font-black">开放时间</p>
            <p class="text-sm font-black text-black mt-0.5">{{ lab.openTime }} - {{ lab.closeTime }}</p>
          </div>
        </div>

        <!-- Capacity -->
        <div class="bg-[#ff006e] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><PeopleOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-white/70 uppercase tracking-wider font-black">容纳人数</p>
            <p class="text-sm font-black text-white mt-0.5">{{ lab.capacity }} 人</p>
          </div>
        </div>

        <!-- Equipment Count -->
        <div class="bg-[#00b4d8] border-4 border-black rounded-none p-5 flex items-center gap-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-11 h-11 rounded-none border-2 border-black bg-white flex items-center justify-center flex-shrink-0">
            <NIcon :size="20" class="text-black"><HardwareChipOutline /></NIcon>
          </div>
          <div>
            <p class="text-xs text-black/70 uppercase tracking-wider font-black">设备数量</p>
            <p class="text-sm font-black text-black mt-0.5">{{ lab.equipmentCount }} 台</p>
          </div>
        </div>
      </div>

      <!-- D. Stats Row -->
      <div class="scroll-reveal grid grid-cols-1 sm:grid-cols-3 gap-4">
        <!-- Total Equipment -->
        <div class="bg-white border-4 border-black rounded-none p-6 text-center shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-12 h-12 rounded-none border-2 border-black bg-[#00b4d8] flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-black"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-3xl font-black text-black">{{ lab.equipmentCount ?? 0 }}</p>
          <p class="text-sm text-black font-black uppercase mt-1">设备总数</p>
        </div>

        <!-- Available Equipment -->
        <div class="bg-white border-4 border-black rounded-none p-6 text-center shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-12 h-12 rounded-none border-2 border-black bg-[#06d6a0] flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-black"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-3xl font-black text-[#06d6a0]">{{ availableCount }}</p>
          <p class="text-sm text-black font-black uppercase mt-1">可用设备</p>
        </div>

        <!-- Capacity -->
        <div class="bg-white border-4 border-black rounded-none p-6 text-center shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-12 h-12 rounded-none border-2 border-black bg-[#8338ec] flex items-center justify-center mx-auto mb-3">
            <NIcon :size="24" class="text-white"><PeopleOutline /></NIcon>
          </div>
          <p class="text-3xl font-black text-black">{{ lab.capacity }}</p>
          <p class="text-sm text-black font-black uppercase mt-1">容纳人数</p>
        </div>
      </div>

      <!-- E. Equipment Section -->
      <div class="scroll-reveal">
        <div class="flex items-center justify-between mb-4">
          <div class="flex items-center gap-3">
            <h2 class="text-xl font-black uppercase text-black">实验室设备</h2>
            <span class="px-3 py-1 rounded-none bg-[#ffbe0b] text-black text-xs font-black uppercase border-2 border-black">
              {{ equipmentList.length }} 台
            </span>
          </div>
          <button
            class="bg-[#8338ec] text-white font-black uppercase px-4 py-2 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer"
            @click="router.push(`${pathPrefix}/equipment?labId=${labId}`)"
          >
            查看全部 ->
          </button>
        </div>

        <div v-if="equipmentList.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
          <div
            v-for="(e, index) in equipmentList"
            :key="e.id"
            :style="{ animationDelay: `${(index + 1) * 60}ms` }"
          >
            <EquipmentCard :equipment="e" @book="handleBook" @detail="handleEquipDetail" />
          </div>
        </div>

        <div v-else class="bg-white border-4 border-black rounded-none p-12 text-center shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="w-16 h-16 rounded-none border-4 border-black bg-[#ffbe0b] flex items-center justify-center mx-auto mb-4">
            <NIcon :size="32" class="text-black"><HardwareChipOutline /></NIcon>
          </div>
          <p class="text-black font-black uppercase mb-1">该实验室暂无设备</p>
          <p class="text-sm text-black font-mono">设备信息将在录入后展示在这里</p>
          <button
            v-if="isAdmin"
            class="mt-4 bg-[#ff006e] text-white font-black uppercase px-5 py-3 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer inline-flex items-center gap-2"
            @click="router.push(`${pathPrefix}/equipment/create`)"
          >
            <NIcon :size="18"><AddOutline /></NIcon>
            添加设备
          </button>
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
