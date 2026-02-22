<script setup lang="ts">
import { reactive, computed, ref } from 'vue'
import { NInput, NSelect, NButton, NIcon, NSpin, NEmpty, NPagination, NResult } from 'naive-ui'
import { SearchOutline } from '@vicons/ionicons5'
import { useQuery } from '@tanstack/vue-query'
import { useRouter, useRoute } from 'vue-router'
import { getEquipmentList } from '@/api/modules/equipment'
import type { EquipmentStatus } from '@/api/types/equipment'
import { useDictStore } from '@/stores/dict'
import { usePermission } from '@/composables/usePermission'
import EquipmentCard from '@/components/equipment/EquipmentCard.vue'
import { refDebounced } from '@vueuse/core'

const router = useRouter()
const route = useRoute()
const dictStore = useDictStore()
const { hasRole } = usePermission()
const isAdmin = hasRole('admin')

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

function handleSearch() {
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
    <div class="flex items-center justify-between flex-wrap gap-4">
      <h1 class="text-2xl font-bold text-gray-900">设备列表</h1>
      <NButton v-if="isAdmin" type="primary" @click="router.push('/admin/equipment/create')">
        添加设备
      </NButton>
    </div>

    <div class="bg-white/80 border border-green-200 rounded-2xl shadow-md shadow-green-100/40 p-4 flex gap-3 flex-wrap">
      <NInput v-model:value="query.keyword" placeholder="搜索设备..." clearable class="w-52" @keydown.enter="handleSearch">
        <template #prefix><NIcon><SearchOutline /></NIcon></template>
      </NInput>
      <NSelect v-model:value="query.category" :options="categoryOptions" placeholder="设备类型" clearable class="w-36" @update:value="handleSearch" />
      <NSelect v-model:value="query.status" :options="statusOptions" placeholder="设备状态" clearable class="w-36" @update:value="handleSearch" />
    </div>

    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取设备列表，请稍后重试" />
      <div v-else-if="equipment.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        <EquipmentCard
          v-for="e in equipment"
          :key="e.id"
          :equipment="e"
          @book="handleBook"
          @detail="handleDetail"
        />
      </div>
      <NEmpty v-else description="暂无设备" />
    </NSpin>

    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p) => { query.page = p }"
      />
    </div>
  </div>
</template>
