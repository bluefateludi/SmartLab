<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { useMessage } from 'naive-ui'
import {
  NButton,
  NIcon,
  NInput,
  NInputNumber,
  NModal,
  NForm,
  NFormItem,
  NSpin,
  NResult,
  NPagination,
  NSelect,
} from 'naive-ui'
import {
  SearchOutline,
  LocationOutline,
  TimeOutline,
  FlaskOutline,
  AddOutline,
  PeopleOutline,
  HardwareChipOutline,
} from '@vicons/ionicons5'
import { refDebounced } from '@vueuse/core'
import { getLabList, createLab, updateLab } from '@/api/modules/lab'
import { getUserList } from '@/api/modules/user'
import type { Lab, LabCreateParams } from '@/api/types/lab'
import { usePermission } from '@/composables/usePermission'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import { ROLE_ADMIN } from '@/constants/roles'

useScrollAnimation()

const router = useRouter()
const route = useRoute()
const message = useMessage()
const queryClient = useQueryClient()
const { hasRole } = usePermission()
const isAdmin = computed(() => hasRole(ROLE_ADMIN))

const pathPrefix = computed(() => route.path.startsWith('/admin') ? '/admin' : '')

// -- Data query (large page for client-side filtering) --
const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['labs', 'list', { page: 1, size: 100 }],
  queryFn: () => getLabList({ page: 1, size: 100 }).then(r => r.data.data),
})
const labs = computed<Lab[]>(() => pageData.value?.records ?? [])

// -- Search --
const keyword = ref('')
const debouncedKeyword = refDebounced(keyword, 300)

// -- Status filter --
const activeStatus = ref<string | null>(null)
const statusFilters = [
  { label: '\u5168\u90E8', value: null },
  { label: '\u5F00\u653E\u4E2D', value: 'open' },
  { label: '\u5DF2\u5173\u95ED', value: 'closed' },
  { label: '\u7EF4\u62A4\u4E2D', value: 'maintenance' },
]

// -- Client-side filtering --
const filteredLabs = computed(() => {
  let result = labs.value
  if (activeStatus.value) {
    result = result.filter(l => l.status === activeStatus.value)
  }
  if (debouncedKeyword.value) {
    const kw = debouncedKeyword.value.toLowerCase()
    result = result.filter(l =>
      l.name.toLowerCase().includes(kw) || l.building?.toLowerCase().includes(kw)
    )
  }
  return result
})

// -- Status counts --
const statusCounts = computed(() => ({
  all: labs.value.length,
  open: labs.value.filter(l => l.status === 'open').length,
  closed: labs.value.filter(l => l.status === 'closed').length,
  maintenance: labs.value.filter(l => l.status === 'maintenance').length,
}))

// -- Pagination --
const pageSize = 12
const currentPage = ref(1)
const paginatedLabs = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredLabs.value.slice(start, start + pageSize)
})
const totalFiltered = computed(() => filteredLabs.value.length)

function setStatusFilter(value: string | null) {
  activeStatus.value = value
  currentPage.value = 1
}

// -- Status badge --
function getStatusBadge(status: string) {
  const map: Record<string, { text: string; cls: string; dot: string }> = {
    open: { text: '\u5F00\u653E\u4E2D', cls: 'bg-[#06d6a0] text-black border-2 border-black font-black', dot: 'bg-black' },
    closed: { text: '\u5DF2\u5173\u95ED', cls: 'bg-[#ff006e] text-white border-2 border-black font-black', dot: 'bg-white' },
    maintenance: { text: '\u7EF4\u62A4\u4E2D', cls: 'bg-[#ffbe0b] text-black border-2 border-black font-black', dot: 'bg-black' },
  }
  return map[status] ?? map.open
}

// -- Modal --
const showModal = ref(false)
const editingLab = ref<Lab | null>(null)
const formRef = ref<InstanceType<typeof NForm> | null>(null)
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

function resetForm() {
  formData.name = ''
  formData.location = ''
  formData.building = ''
  formData.floor = 1
  formData.roomNumber = ''
  formData.managerId = 0
  formData.capacity = 30
  formData.openTime = '08:00'
  formData.closeTime = '22:00'
  formData.description = ''
}

function openCreate() {
  editingLab.value = null
  resetForm()
  showModal.value = true
}

function openEdit(lab: Lab) {
  editingLab.value = lab
  Object.assign(formData, {
    name: lab.name,
    location: lab.location,
    building: lab.building,
    floor: lab.floor,
    roomNumber: lab.roomNumber,
    managerId: lab.managerId,
    capacity: lab.capacity,
    openTime: lab.openTime,
    closeTime: lab.closeTime,
    description: lab.description ?? '',
  })
  showModal.value = true
}

// -- User list for manager select --
const { data: userPageData } = useQuery({
  queryKey: ['users', 'list', { page: 1, size: 100 }],
  queryFn: () => getUserList({ page: 1, size: 100 }).then(r => r.data.data),
  enabled: showModal,
})
const userOptions = computed(() =>
  (userPageData.value?.records ?? []).map(u => ({ label: u.realName, value: u.id }))
)

// -- Save mutation --
const saveMutation = useMutation({
  mutationFn: () =>
    editingLab.value
      ? updateLab(editingLab.value.id, formData)
      : createLab(formData),
  onSuccess: () => {
    message.success(editingLab.value ? '\u66F4\u65B0\u6210\u529F' : '\u521B\u5EFA\u6210\u529F')
    queryClient.invalidateQueries({ queryKey: ['labs'] })
    showModal.value = false
  },
  onError: () => message.error('\u64CD\u4F5C\u5931\u8D25\uFF0C\u8BF7\u91CD\u8BD5'),
})

function handleSave() {
  saveMutation.mutate()
}

function navigateToLab(lab: Lab) {
  router.push(`${pathPrefix.value}/labs/${lab.id}`)
}

const formRules = {
  name: { required: true, message: '\u8BF7\u8F93\u5165\u5B9E\u9A8C\u5BA4\u540D\u79F0', trigger: 'blur' },
  building: { required: true, message: '\u8BF7\u8F93\u5165\u697C\u680B', trigger: 'blur' },
  roomNumber: { required: true, message: '\u8BF7\u8F93\u5165\u623F\u95F4\u53F7', trigger: 'blur' },
  capacity: { type: 'number' as const, required: true, message: '\u8BF7\u8F93\u5165\u5BB9\u7EB3\u4EBA\u6570', trigger: 'blur' },
  openTime: { required: true, message: '\u8BF7\u8F93\u5165\u5F00\u653E\u65F6\u95F4', trigger: 'blur' },
  closeTime: { required: true, message: '\u8BF7\u8F93\u5165\u5173\u95ED\u65F6\u95F4', trigger: 'blur' },
}
</script>

<template>
  <div class="space-y-8 font-mono">
    <!-- A. Hero Header -->
    <div class="bg-[#ffbe0b] border-4 border-black rounded-none p-8 relative overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <!-- Decorative elements -->
      <div class="absolute -top-4 -right-4 w-24 h-24 bg-[#ff006e] border-4 border-black rounded-none rotate-[12deg]" />
      <div class="absolute -bottom-6 -left-6 w-20 h-20 bg-[#00b4d8] border-4 border-black rounded-none rotate-[-8deg]" />

      <div class="relative z-10">
        <div class="flex items-start justify-between mb-6">
          <div>
            <h1 class="text-2xl md:text-4xl font-black uppercase tracking-tight text-black">
              实验室管理
            </h1>
            <div class="mt-2 inline-block bg-black text-[#ffbe0b] px-3 py-1 rounded-none font-black text-sm">
              共 {{ labs.length }} 个实验室
            </div>
          </div>
          <button
            v-if="isAdmin"
            class="bg-[#ff006e] text-white font-black uppercase px-5 py-3 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer flex items-center gap-2"
            @click="openCreate"
          >
            <NIcon :size="18"><AddOutline /></NIcon>
            新建实验室
          </button>
        </div>

        <div class="bg-white border-4 border-black rounded-none px-4 py-2 max-w-md shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <NInput
            v-model:value="keyword"
            placeholder="搜索实验室名称或楼栋..."
            clearable
            class="!bg-transparent"
            :bordered="false"
          >
            <template #prefix>
              <NIcon class="text-black"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>
      </div>
    </div>

    <!-- B. Status Filter Tabs -->
    <div class="flex items-center gap-3 flex-wrap">
      <button
        v-for="filter in statusFilters"
        :key="String(filter.value)"
        class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all border-4 border-black flex items-center gap-2 cursor-pointer"
        :class="activeStatus === filter.value
          ? 'bg-[#8338ec] text-white shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
          : 'bg-white text-black hover:shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:translate-x-[-2px] hover:translate-y-[-2px]'"
        @click="setStatusFilter(filter.value)"
      >
        {{ filter.label }}
        <span
          class="inline-flex items-center justify-center min-w-5 h-5 px-1.5 rounded-none text-xs font-black border-2 border-black"
          :class="activeStatus === filter.value
            ? 'bg-white text-[#8338ec]'
            : 'bg-[#ffbe0b] text-black'"
        >
          {{ filter.value === null
            ? statusCounts.all
            : filter.value === 'open'
              ? statusCounts.open
              : filter.value === 'closed'
                ? statusCounts.closed
                : statusCounts.maintenance
          }}
        </span>
      </button>
    </div>

    <!-- Loading -->
    <NSpin :show="loading">
      <!-- Error State -->
      <NResult
        v-if="isError"
        status="error"
        title="加载失败"
        description="无法获取实验室列表，请稍后重试"
      />

      <!-- C. Lab Cards Grid -->
      <div
        v-else-if="paginatedLabs.length"
        class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6"
      >
        <div
          v-for="(lab, index) in paginatedLabs"
          :key="lab.id"
          class="bg-white border-4 border-black rounded-none overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer"
          :style="{ animationDelay: `${(index + 1) * 60}ms` }"
          @click="navigateToLab(lab)"
        >
          <!-- Card Top: Color Block / Image -->
          <div class="relative h-36 overflow-hidden border-b-4 border-black">
            <div
              v-if="lab.image"
              class="absolute inset-0 bg-cover bg-center"
              :style="{ backgroundImage: `url(${lab.image})` }"
            />
            <div
              v-else
              class="absolute inset-0"
              :class="[
                lab.id % 5 === 0 ? 'bg-[#ff006e]' :
                lab.id % 5 === 1 ? 'bg-[#00b4d8]' :
                lab.id % 5 === 2 ? 'bg-[#8338ec]' :
                lab.id % 5 === 3 ? 'bg-[#06d6a0]' :
                'bg-[#ffbe0b]'
              ]"
            >
              <div class="absolute inset-0 flex items-center justify-center">
                <NIcon :size="48" class="text-black/20"><FlaskOutline /></NIcon>
              </div>
              <!-- Decorative tilted square -->
              <div class="absolute bottom-2 left-2 w-12 h-12 border-4 border-black/20 rounded-none rotate-[12deg]" />
            </div>

            <!-- Status Badge -->
            <div class="absolute top-3 right-3">
              <span
                class="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-none text-xs font-black uppercase border-2 border-black"
                :class="lab.status === 'open' ? 'bg-[#06d6a0] text-black' : lab.status === 'closed' ? 'bg-[#ff006e] text-white' : 'bg-[#ffbe0b] text-black'"
              >
                {{ getStatusBadge(lab.status).text }}
              </span>
            </div>
          </div>

          <!-- Card Body -->
          <div class="p-5 space-y-3">
            <h3 class="text-lg font-black uppercase text-black truncate">{{ lab.name }}</h3>

            <div class="space-y-2 text-sm font-mono text-black">
              <div class="flex items-center gap-2">
                <NIcon :size="16" class="text-black flex-shrink-0"><LocationOutline /></NIcon>
                <span class="truncate">{{ lab.building }} {{ lab.roomNumber }}</span>
              </div>
              <div class="flex items-center gap-2">
                <NIcon :size="16" class="text-black flex-shrink-0"><TimeOutline /></NIcon>
                <span>{{ lab.openTime }} - {{ lab.closeTime }}</span>
              </div>
            </div>

            <div class="border-t-4 border-black" />

            <div class="flex items-center justify-between text-xs text-black font-black">
              <div class="flex items-center gap-2 min-w-0">
                <div
                  class="w-7 h-7 rounded-none border-2 border-black flex items-center justify-center flex-shrink-0"
                  :class="[
                    lab.id % 3 === 0 ? 'bg-[#ff006e]' :
                    lab.id % 3 === 1 ? 'bg-[#00b4d8]' :
                    'bg-[#8338ec]'
                  ]"
                >
                  <span class="text-[10px] font-black text-white">{{ lab.manager?.charAt(0) ?? '?' }}</span>
                </div>
                <span class="truncate">{{ lab.manager }}</span>
              </div>
              <div class="flex items-center gap-3 flex-shrink-0">
                <span class="flex items-center gap-1 bg-[#ffbe0b] border-2 border-black px-2 py-0.5 rounded-none">
                  <NIcon :size="12"><PeopleOutline /></NIcon>
                  {{ lab.capacity }}
                </span>
                <span class="flex items-center gap-1 bg-[#06d6a0] border-2 border-black px-2 py-0.5 rounded-none">
                  <NIcon :size="12"><HardwareChipOutline /></NIcon>
                  {{ lab.equipmentCount }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- D. Empty State -->
      <div v-else class="flex flex-col items-center py-16">
        <div class="w-20 h-20 rounded-none border-4 border-black bg-[#ffbe0b] flex items-center justify-center mb-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
          <NIcon :size="36" color="#000"><FlaskOutline /></NIcon>
        </div>
        <p class="text-black font-black uppercase mb-4">暂无实验室数据</p>
        <button
          v-if="isAdmin"
          class="bg-[#ff006e] text-white font-black uppercase px-5 py-3 border-4 border-black rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all cursor-pointer flex items-center gap-2"
          @click="openCreate"
        >
          <NIcon :size="18"><AddOutline /></NIcon>
          新建实验室
        </button>
      </div>
    </NSpin>

    <!-- E. Pagination -->
    <div v-if="totalFiltered > pageSize" class="flex justify-center">
      <NPagination
        :page="currentPage"
        :page-count="Math.ceil(totalFiltered / pageSize)"
        @update:page="(p: number) => { currentPage = p }"
      />
    </div>

    <!-- F. Create/Edit Modal -->
    <NModal
      v-model:show="showModal"
      preset="card"
      :title="editingLab ? '编辑实验室' : '新建实验室'"
      class="!w-[640px] !max-w-[90vw]"
      :bordered="false"
      :segmented="{ content: true }"
    >
      <NForm
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-placement="top"
        label-width="auto"
      >
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-4">
          <NFormItem label="实验室名称" path="name">
            <NInput v-model:value="formData.name" placeholder="请输入实验室名称" />
          </NFormItem>

          <NFormItem label="楼栋" path="building">
            <NInput v-model:value="formData.building" placeholder="请输入楼栋" />
          </NFormItem>

          <NFormItem label="楼层" path="floor">
            <NInputNumber v-model:value="formData.floor" :min="1" :max="50" class="w-full" />
          </NFormItem>

          <NFormItem label="房间号" path="roomNumber">
            <NInput v-model:value="formData.roomNumber" placeholder="请输入房间号" />
          </NFormItem>

          <NFormItem label="容纳人数" path="capacity">
            <NInputNumber v-model:value="formData.capacity" :min="1" :max="500" class="w-full" />
          </NFormItem>

          <NFormItem label="负责人" path="managerId">
            <NSelect
              v-model:value="formData.managerId"
              :options="userOptions"
              placeholder="请选择负责人"
              filterable
            />
          </NFormItem>

          <NFormItem label="开放时间" path="openTime">
            <NInput v-model:value="formData.openTime" placeholder="如 08:00" />
          </NFormItem>

          <NFormItem label="关闭时间" path="closeTime">
            <NInput v-model:value="formData.closeTime" placeholder="如 22:00" />
          </NFormItem>

          <NFormItem label="描述" path="description" class="sm:col-span-2">
            <NInput
              v-model:value="formData.description"
              type="textarea"
              placeholder="请输入实验室描述（选填）"
              :rows="3"
            />
          </NFormItem>
        </div>
      </NForm>

      <template #footer>
        <div class="flex justify-end gap-3">
          <NButton @click="showModal = false">取消</NButton>
          <NButton
            type="primary"
            :loading="saveMutation.isPending.value"
            @click="handleSave"
          >
            {{ editingLab ? '保存修改' : '创建' }}
          </NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>
