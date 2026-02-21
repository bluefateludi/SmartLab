<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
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
const loading = ref(true)
const user = ref<UserInfo | null>(null)
const records = ref<CreditRecord[]>([])
const total = ref(0)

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

const userId = Number(route.params.id)

async function fetchData() {
  loading.value = true
  try {
    const [userRes, creditRes] = await Promise.all([
      getUser(userId),
      getCreditRecords(userId, { page: 1, size: 50 }),
    ])
    user.value = userRes.data.data
    records.value = creditRes.data.data.records
    total.value = creditRes.data.data.total
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

async function handleAdjust() {
  try { await formRef.value?.validate() } catch { return }
  saving.value = true
  try {
    await adjustCredit(userId, adjustModel.value)
    message.success('积分已调整')
    showModal.value = false
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '操作失败')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="space-y-6">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      返回
    </NButton>

    <NSpin :show="loading">
      <template v-if="user">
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
