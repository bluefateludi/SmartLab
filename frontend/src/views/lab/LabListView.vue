<script setup lang="ts">
import { ref, computed } from 'vue'
import { NCard, NButton, NIcon, NTag, NInput, NSpin, NEmpty, NPagination, NResult } from 'naive-ui'
import { SearchOutline, LocationOutline, TimeOutline } from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { useQuery } from '@tanstack/vue-query'
import { getLabList } from '@/api/modules/lab'
import type { Lab } from '@/api/types/lab'

const router = useRouter()
const page = ref(1)
const keyword = ref('')

const statusTag: Record<string, { type: 'success' | 'error' | 'warning'; text: string }> = {
  open: { type: 'success', text: '开放中' },
  closed: { type: 'error', text: '已关闭' },
  maintenance: { type: 'warning', text: '维护中' },
}

const queryParams = computed(() => ({ page: page.value, size: 12 }))
const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['labs', 'list', queryParams],
  queryFn: () => getLabList(queryParams.value).then(r => r.data.data),
  placeholderData: (prev: unknown) => prev,
})
const labs = computed<Lab[]>(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

function handlePageChange(p: number) {
  page.value = p
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-900">实验室列表</h1>
      <NInput v-model:value="keyword" placeholder="搜索实验室..." clearable class="w-64">
        <template #prefix><NIcon><SearchOutline /></NIcon></template>
      </NInput>
    </div>

    <NSpin :show="loading">
      <NResult v-if="isError" status="error" title="加载失败" description="无法获取实验室列表，请稍后重试" />
      <div v-else-if="labs.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <NCard
          v-for="lab in labs"
          :key="lab.id"
          hoverable
          class="cursor-pointer transition-all hover:-translate-y-0.5"
          @click="router.push(`${$route.path.startsWith('/admin') ? '/admin' : ''}/labs/${lab.id}`)"
        >
          <div class="space-y-3">
            <div class="flex items-start justify-between">
              <h3 class="font-semibold text-gray-900">{{ lab.name }}</h3>
              <NTag :type="statusTag[lab.status]?.type ?? 'default'" size="small" round :bordered="false">
                {{ statusTag[lab.status]?.text ?? lab.status }}
              </NTag>
            </div>
            <div class="space-y-1 text-sm text-gray-500">
              <div class="flex items-center gap-1.5">
                <NIcon size="14"><LocationOutline /></NIcon>
                {{ lab.building }} {{ lab.roomNumber }}
              </div>
              <div class="flex items-center gap-1.5">
                <NIcon size="14"><TimeOutline /></NIcon>
                {{ lab.openTime }} - {{ lab.closeTime }}
              </div>
            </div>
            <div class="flex items-center justify-between text-xs text-gray-400">
              <span>负责人：{{ lab.manager }}</span>
              <span>容量：{{ lab.capacity }} 人 · {{ lab.equipmentCount }} 台设备</span>
            </div>
          </div>
        </NCard>
      </div>
      <NEmpty v-else description="暂无实验室数据" />
    </NSpin>

    <div v-if="total > 12" class="flex justify-center">
      <NPagination :page="page" :page-count="Math.ceil(total / 12)" @update:page="handlePageChange" />
    </div>
  </div>
</template>
