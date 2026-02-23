<script setup lang="ts">
import { ref, computed, h } from 'vue'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { useRoute, useRouter } from 'vue-router'
import {
  NCard,
  NDataTable,
  NButton,
  NIcon,
  NStatistic,
  NModal,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NTag,
  NSpin,
  NResult,
  useMessage,
  type DataTableColumns,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { ArrowBackOutline, AddOutline } from '@vicons/ionicons5'
import { getUser, getCreditRecords, adjustCredit } from '@/api/modules/user'
import type { UserInfo, CreditRecord } from '@/api/types/user'
import { formatDateTime } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const queryClient = useQueryClient()

const showModal = ref(false)
const formRef = ref<FormInst | null>(null)
const saving = ref(false)
const adjustModel = ref({ change: 0, reason: '' })

const formRules: FormRules = {
  change: { required: true, type: 'number', message: '请输入变动值', trigger: 'blur' },
  reason: { required: true, message: '请输入原因', trigger: 'blur' },
}

const columns: DataTableColumns<CreditRecord> = [
  {
    title: '变动',
    key: 'change',
    width: 100,
    render: (row) => h(NTag, { type: row.change > 0 ? 'success' : 'error', size: 'small', bordered: false }, () => `${row.change > 0 ? '+' : ''}${row.change}`),
  },
  { title: '原因', key: 'reason' },
  { title: '时间', key: 'createdAt', width: 180, render: (row) => formatDateTime(row.createdAt) },
]

const userId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})

const { data: user, isLoading: userLoading, isError: userError } = useQuery({
  queryKey: ['users', 'detail', userId],
  queryFn: () => getUser(userId.value).then(r => r.data.data),
})

const { data: creditData, isLoading: creditLoading, isError: creditError } = useQuery({
  queryKey: ['users', 'credit-records', userId, { page: 1, size: 50 }],
  queryFn: () => getCreditRecords(userId.value, { page: 1, size: 50 }).then(r => r.data.data),
})

const records = computed(() => creditData.value?.records ?? [])
const total = computed(() => creditData.value?.total ?? 0)
const loading = computed(() => userLoading.value || creditLoading.value)
const hasError = computed(() => userError.value || creditError.value)

const adjustMutation = useMutation({
  mutationFn: (params: { change: number; reason: string }) => adjustCredit(userId.value, params),
  onSuccess: () => {
    message.success('积分已调整')
    showModal.value = false
    queryClient.invalidateQueries({ queryKey: ['users'] })
  },
  onError: () => {
    message.error('操作失败')
  },
  onSettled: () => {
    saving.value = false
  },
})

async function handleAdjust() {
  try { await formRef.value?.validate() } catch { return }
  saving.value = true
  adjustMutation.mutate(adjustModel.value)
}
</script>

<template>
  <div class="space-y-4">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取信用信息，请稍后重试" />
      <template v-else-if="user">
        <div class="flex items-center justify-between">
          <h1 class="text-2xl font-bold text-gray-900">{{ user.realName }} 的信用管理</h1>
          <NButton type="primary" @click="showModal = true; adjustModel = { change: 0, reason: '' }">
            <template #icon><NIcon><AddOutline /></NIcon></template>
            调整积分
          </NButton>
        </div>

        <div class="grid grid-cols-3 gap-4">
          <NCard>
            <NStatistic label="当前积分" :value="user.creditScore" />
            <span v-if="user.creditScore >= 80" class="text-xs text-green-600">信用良好</span>
            <span v-else-if="user.creditScore >= 60" class="text-xs text-yellow-600">信用一般</span>
            <span v-else class="text-xs text-red-600">信用较低</span>
          </NCard>
          <NCard>
            <NStatistic label="用户角色" :value="user.role" />
          </NCard>
          <NCard>
            <NStatistic label="变动记录" :value="total" />
          </NCard>
        </div>

        <NCard title="积分变动记录">
          <NDataTable :columns="columns" :data="records" :bordered="false" />
        </NCard>
      </template>
    </NSpin>

    <NModal v-model:show="showModal" preset="card" title="调整信用积分" class="max-w-md">
      <NForm ref="formRef" :model="adjustModel" :rules="formRules" label-placement="top">
        <NFormItem path="change" label="积分变动（正数加分，负数扣分）">
          <NInputNumber v-model:value="adjustModel.change" class="w-full" />
        </NFormItem>
        <NFormItem path="reason" label="原因">
          <NInput v-model:value="adjustModel.reason" type="textarea" :rows="3" placeholder="请输入调整原因" />
        </NFormItem>
        <div class="flex gap-3 justify-end">
          <NButton @click="showModal = false">取消</NButton>
          <NButton type="primary" :loading="saving" @click="handleAdjust">确认</NButton>
        </div>
      </NForm>
    </NModal>
  </div>
</template>
