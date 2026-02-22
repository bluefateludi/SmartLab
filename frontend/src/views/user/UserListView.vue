<script setup lang="ts">
import { ref, reactive, computed, h } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import {
  NCard,
  NDataTable,
  NButton,
  NTag,
  NInput,
  NSelect,
  NIcon,
  NPagination,
  NResult,
  type DataTableColumns,
} from 'naive-ui'
import { SearchOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { getUserList } from '@/api/modules/user'
import type { UserInfo } from '@/api/types/user'
import { useDictStore } from '@/stores/dict'
import { refDebounced } from '@vueuse/core'

const router = useRouter()
const dictStore = useDictStore()

const query = reactive({
  keyword: '',
  role: null as string | null,
  page: 1,
  size: 20,
})

const keywordRef = computed(() => query.keyword)
const debouncedKeyword = refDebounced(keywordRef, 300)

const queryParams = computed(() => ({
  keyword: debouncedKeyword.value || undefined,
  role: query.role ?? undefined,
  page: query.page,
  size: query.size,
}))

const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['users', 'list', queryParams],
  queryFn: () => getUserList(queryParams.value).then(r => r.data.data),
  placeholderData: (prev: unknown) => prev,
})

const users = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

const roleOptions = dictStore.getDict('userRole').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const columns: DataTableColumns<UserInfo> = [
  { title: '用户名', key: 'username', width: 120 },
  { title: '姓名', key: 'realName', width: 100 },
  {
    title: '角色',
    key: 'role',
    width: 80,
    render: (row) => {
      const typeMap: Record<string, 'info' | 'success' | 'warning'> = { admin: 'info', teacher: 'success', student: 'warning' }
      return h(NTag, { type: typeMap[row.role] ?? 'default', size: 'small', round: true, bordered: false }, () => dictStore.getDictLabel('userRole', row.role))
    },
  },
  { title: '院系', key: 'department', width: 120 },
  { title: '邮箱', key: 'email', ellipsis: { tooltip: true } },
  { title: '信用积分', key: 'creditScore', width: 100 },
  {
    title: '状态',
    key: 'status',
    width: 80,
    render: (row) => h(NTag, { type: row.status === 'active' ? 'success' : 'error', size: 'small', round: true, bordered: false }, () => row.status === 'active' ? '正常' : '禁用'),
  },
  {
    title: '操作',
    key: 'actions',
    width: 100,
    render: (row) => h(NButton, { size: 'tiny', onClick: () => router.push(`/admin/users/${row.id}/credit`) }, () => '信用管理'),
  },
]

function handleSearch() {
  query.page = 1
}
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-2xl font-bold text-gray-900">用户管理</h1>

    <div class="flex gap-3">
      <NInput v-model:value="query.keyword" placeholder="搜索用户..." clearable class="w-52" @keydown.enter="handleSearch">
        <template #prefix><NIcon><SearchOutline /></NIcon></template>
      </NInput>
      <NSelect v-model:value="query.role" :options="roleOptions" placeholder="角色" clearable class="w-32" @update:value="handleSearch" />
    </div>

    <NCard>
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取用户列表，请稍后重试" />
      <NDataTable v-else :columns="columns" :data="users" :loading="loading" :bordered="false" />
    </NCard>

    <div v-if="total > query.size" class="flex justify-center">
      <NPagination :page="query.page" :page-count="Math.ceil(total / query.size)" @update:page="(p) => { query.page = p }" />
    </div>
  </div>
</template>
