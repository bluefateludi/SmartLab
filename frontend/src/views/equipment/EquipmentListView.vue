<script setup lang="ts">
import { reactive, computed } from 'vue'
import { NInput, NSelect, NButton, NIcon, NSpin, NPagination, NResult } from 'naive-ui'
import { SearchOutline, AddOutline, HardwareChipOutline } from '@vicons/ionicons5'
import { useQuery } from '@tanstack/vue-query'
import { useRouter, useRoute } from 'vue-router'
import { getEquipmentList } from '@/api/modules/equipment'
import type { EquipmentStatus } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import { ROLE_ADMIN } from '@/constants/roles'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'
import { refDebounced } from '@vueuse/core'

const router = useRouter()
const route = useRoute()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const isAdmin = hasRole(ROLE_ADMIN)

const query = reactive({
  keyword: '',
  category: null as string | null,
  status: null as EquipmentStatus | null,
  page: 1,
  size: 12,
})

const keywordRef = computed(() => query.keyword)
const debouncedKeyword = refDebounced(keywordRef, 300)

const queryParams = computed(() => ({
  keyword: debouncedKeyword.value || undefined,
  category: query.category ?? undefined,
  status: query.status ?? undefined,
  page: query.page,
  size: query.size,
}))
const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['equipment', 'list', queryParams],
  queryFn: () => getEquipmentList(queryParams.value).then(r => r.data.data),
  placeholderData: (prev) => prev,
})
const equipment = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

const categoryOptions = dictStore.getDict('equipmentCategory').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const statusOptions = dictStore.getDict('equipmentStatus').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const hasActiveFilters = computed(() => query.category !== null || query.status !== null || debouncedKeyword.value)

function handleSearch() {
  query.page = 1
}

function handleCategoryChip(value: string | null) {
  query.category = value
  query.page = 1
}

function handleBook(id: number) {
  router.push(`/reservation/${id}`)
}

function handleDetail(id: number) {
  const prefix = route.path.startsWith('/admin') ? '/admin' : ''
  router.push(`${prefix}/equipment/${id}`)
}
</script>

<template>
  <div class="space-y-6">
    <!-- A. Hero Banner -->
    <div class="bg-gradient-to-r from-green-400 to-emerald-600 rounded-3xl p-8 relative overflow-hidden animate-fade-in-up">
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
      <div class="absolute -bottom-8 -left-8 w-32 h-32 bg-white/10 rounded-full" />
      <div class="absolute top-1/2 right-1/4 w-20 h-20 bg-white/5 rounded-full" />

      <div class="relative z-10">
        <div class="flex items-start justify-between mb-6">
          <div>
            <h1 class="text-3xl font-bold tracking-tight text-white">
              实验设备
            </h1>
            <p class="mt-2 text-white/70">
              共 {{ total }} 台设备
            </p>
          </div>
          <NButton
            v-if="isAdmin"
            ghost
            class="!text-white !border-white/50"
            @click="router.push('/admin/equipment/create')"
          >
            <template #icon><NIcon><AddOutline /></NIcon></template>
            添加设备
          </NButton>
        </div>

        <div class="bg-white/20 backdrop-blur-xl border border-white/30 rounded-2xl px-4 py-2 max-w-md">
          <NInput
            v-model:value="query.keyword"
            placeholder="搜索设备名称或型号..."
            clearable
            class="!bg-transparent"
            :bordered="false"
            @keydown.enter="handleSearch"
          >
            <template #prefix>
              <NIcon class="text-white/70"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>
      </div>
    </div>

    <!-- B. Filter Chips Row -->
    <div class="flex items-center gap-3 flex-wrap animate-fade-in-up" style="animation-delay: 60ms">
      <button
        class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200"
        :class="query.category === null
          ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
          : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
        @click="handleCategoryChip(null)"
      >
        全部类型
      </button>
      <button
        v-for="opt in categoryOptions"
        :key="opt.value"
        class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200"
        :class="query.category === opt.value
          ? 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
          : 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'"
        @click="handleCategoryChip(opt.value)"
      >
        {{ opt.label }}
      </button>

      <NSelect
        v-model:value="query.status"
        :options="statusOptions"
        placeholder="设备状态"
        clearable
        class="w-36 ml-auto"
        @update:value="handleSearch"
      />
    </div>

    <!-- C. Results Count -->
    <div class="text-sm text-gray-500">
      找到 <strong class="text-gray-900">{{ total }}</strong> 台设备
    </div>

    <!-- D. Equipment Grid -->
    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取设备列表，请稍后重试" />
      <div v-else-if="equipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
        <div
          v-for="(e, index) in equipment"
          :key="e.id"
          class="animate-fade-in-up"
          :style="{ animationDelay: `${(index + 1) * 50}ms` }"
        >
          <EquipmentCard
            :equipment="e"
            @book="handleBook"
            @detail="handleDetail"
          />
        </div>
      </div>

      <!-- E. Enhanced Empty State -->
      <div v-else class="py-20 flex flex-col items-center">
        <div class="w-20 h-20 rounded-3xl bg-green-50 flex items-center justify-center mb-4 animate-fade-in-scale">
          <NIcon :size="36" color="#22C55E"><HardwareChipOutline /></NIcon>
        </div>
        <p class="text-base font-medium text-gray-900 mb-2">暂无设备</p>
        <p class="text-sm text-gray-400 mb-4">
          {{ hasActiveFilters ? '没有找到符合条件的设备，试试其他筛选条件' : '还没有添加任何设备' }}
        </p>
        <NButton v-if="isAdmin" type="primary" size="small" @click="router.push('/admin/equipment/create')">
          <template #icon><NIcon><AddOutline /></NIcon></template>
          添加设备
        </NButton>
      </div>
    </NSpin>

    <!-- F. Pagination -->
    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p) => { query.page = p }"
      />
    </div>
  </div>
</template>
