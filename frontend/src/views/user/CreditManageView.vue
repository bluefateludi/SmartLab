<script setup lang="ts">
import { ref, computed, h, watch } from 'vue'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { useRoute, useRouter } from 'vue-router'
import {
  NDataTable,
  NIcon,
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
import { useOverlayScrollLock } from '@/composables/useOverlayScrollLock'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const queryClient = useQueryClient()

const showModal = ref(false)
const formRef = ref<FormInst | null>(null)
const saving = ref(false)
const adjustModel = ref({ change: 0, reason: '' })
const { lock: lockOverlayScroll, unlock: unlockOverlayScroll } = useOverlayScrollLock('credit-manage-modal')

watch(showModal, (visible) => {
  if (visible) {
    lockOverlayScroll()
    return
  }
  unlockOverlayScroll()
})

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
  <div class="space-y-6">
    <!-- Back button -->
    <button
      class="bg-surface border-4 border-nb rounded-none px-4 py-2 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all flex items-center gap-2"
      @click="router.back()"
    >
      <NIcon><ArrowBackOutline /></NIcon>
      返回
    </button>

    <NSpin :show="loading">
      <NResult v-if="hasError" status="error" title="加载失败" description="无法获取信用信息，请稍后重试" />
      <template v-else-if="user">
        <!-- Header -->
        <div class="flex items-center justify-between mb-6">
          <h1 class="text-3xl font-black uppercase tracking-tight text-nb">{{ user.realName }} 的信用管理</h1>
          <button
            class="bg-[#ff006e] text-white border-4 border-nb rounded-none px-5 py-2.5 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all flex items-center gap-2"
            @click="showModal = true; adjustModel = { change: 0, reason: '' }"
          >
            <NIcon><AddOutline /></NIcon>
            调整积分
          </button>
        </div>

        <!-- Stat Cards -->
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-5 mb-6">
          <!-- Credit Score Card -->
          <div class="bg-[#ffbe0b] border-4 border-nb rounded-none nb-shadow-6 p-6">
            <p class="font-black uppercase text-sm text-black/70 tracking-wide">当前积分</p>
            <p class="text-5xl font-black text-black mt-2">{{ user.creditScore }}</p>
            <span v-if="user.creditScore >= 80" class="inline-block mt-2 px-2 py-0.5 bg-[#06d6a0] text-black border-2 border-nb rounded-none text-xs font-black uppercase">信用良好</span>
            <span v-else-if="user.creditScore >= 60" class="inline-block mt-2 px-2 py-0.5 bg-[#ffbe0b] text-black border-2 border-nb rounded-none text-xs font-black uppercase">信用一般</span>
            <span v-else class="inline-block mt-2 px-2 py-0.5 bg-[#ff006e] text-white border-2 border-nb rounded-none text-xs font-black uppercase">信用较低</span>
          </div>
          <!-- Role Card -->
          <div class="bg-[#00b4d8] border-4 border-nb rounded-none nb-shadow-6 p-6">
            <p class="font-black uppercase text-sm text-black/70 tracking-wide">用户角色</p>
            <p class="text-3xl font-black text-black mt-2 uppercase">{{ user.role }}</p>
          </div>
          <!-- Records Count Card -->
          <div class="bg-[#8338ec] border-4 border-nb rounded-none nb-shadow-6 p-6">
            <p class="font-black uppercase text-sm text-white/70 tracking-wide">变动记录</p>
            <p class="text-5xl font-black text-white mt-2">{{ total }}</p>
          </div>
        </div>

        <!-- Credit History Table -->
        <div class="bg-surface border-4 border-nb rounded-none nb-shadow-6">
          <div class="bg-[#06d6a0] border-b-4 border-nb px-6 py-3">
            <h3 class="font-black text-black uppercase tracking-wide">积分变动记录</h3>
          </div>
          <div class="p-0">
            <NDataTable
              :columns="columns"
              :data="records"
              :bordered="false"
              class="nb-table"
            />
          </div>
        </div>
      </template>
    </NSpin>

    <!-- Adjust Modal -->
    <NModal v-model:show="showModal" :auto-focus="false" transform-origin="center" class="max-w-md">
      <div class="bg-surface border-4 border-nb rounded-none nb-shadow-8">
        <div class="bg-[#ff006e] border-b-4 border-nb px-6 py-3">
          <h3 class="font-black text-white uppercase tracking-wide">调整信用积分</h3>
        </div>
        <div class="p-6">
          <NForm ref="formRef" :model="adjustModel" :rules="formRules" label-placement="top">
            <NFormItem path="change" label="积分变动（正数加分，负数扣分）">
              <NInputNumber v-model:value="adjustModel.change" class="w-full !rounded-none !border-4 !border-nb font-mono" />
            </NFormItem>
            <NFormItem path="reason" label="原因">
              <NInput v-model:value="adjustModel.reason" type="textarea" :rows="3" placeholder="请输入调整原因" class="!rounded-none !border-4 !border-nb font-mono" />
            </NFormItem>
            <div class="flex gap-3 justify-end">
              <button
                type="button"
                class="bg-surface text-nb border-4 border-nb rounded-none px-5 py-2 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="showModal = false"
              >
                取消
              </button>
              <button
                type="button"
                class="bg-[#ff006e] text-white border-4 border-nb rounded-none px-5 py-2 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
                :disabled="saving"
                @click="handleAdjust"
              >
                {{ saving ? '处理中...' : '确认' }}
              </button>
            </div>
          </NForm>
        </div>
      </div>
    </NModal>
  </div>
</template>
