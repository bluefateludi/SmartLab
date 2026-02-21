<script setup lang="ts">
import { ref, onMounted, h } from 'vue'
import {
  NCard,
  NDataTable,
  NButton,
  NTag,
  NIcon,
  NSwitch,
  NModal,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NSelect,
  useMessage,
  type DataTableColumns,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { AddOutline, TrashOutline, CreateOutline } from '@vicons/ionicons5'
import { getRuleList, createRule, updateRule, deleteRule, toggleRule } from '@/api/modules/rules'
import type { ReservationRule, RuleCreateParams } from '@/api/types/rules'

const message = useMessage()
const loading = ref(true)
const rules = ref<ReservationRule[]>([])

const showModal = ref(false)
const editingRule = ref<ReservationRule | null>(null)
const formRef = ref<FormInst | null>(null)
const saving = ref(false)

const model = ref<RuleCreateParams>({
  name: '',
  targetRole: 'all',
  maxDuration: 4,
  maxAdvanceDays: 7,
  minCancelHours: 24,
  maxActiveReservations: 3,
  priority: 0,
  minCreditScore: 60,
})

const formRules: FormRules = {
  name: { required: true, message: '请输入规则名称', trigger: 'blur' },
}

const roleOptions = [
  { label: '所有人', value: 'all' },
  { label: '教师', value: 'teacher' },
  { label: '学生', value: 'student' },
]

const columns: DataTableColumns<ReservationRule> = [
  { title: '规则名称', key: 'name', width: 180 },
  { title: '适用角色', key: 'targetRole', width: 100, render: (row) => {
    const m: Record<string, string> = { all: '所有人', teacher: '教师', student: '学生' }
    return m[row.targetRole] ?? row.targetRole
  }},
  { title: '最长时长(h)', key: 'maxDuration', width: 110 },
  { title: '提前天数', key: 'maxAdvanceDays', width: 100 },
  { title: '取消限制(h)', key: 'minCancelHours', width: 110 },
  { title: '最大预约数', key: 'maxActiveReservations', width: 110 },
  { title: '最低信用', key: 'minCreditScore', width: 100 },
  {
    title: '状态',
    key: 'enabled',
    width: 80,
    render: (row) => h(NSwitch, {
      value: row.enabled,
      onUpdateValue: (v: boolean) => handleToggle(row.id, v),
    }),
  },
  {
    title: '操作',
    key: 'actions',
    width: 120,
    render: (row) => h('div', { class: 'flex gap-1' }, [
      h(NButton, { size: 'tiny', onClick: () => openEdit(row) }, { icon: () => h(NIcon, null, () => h(CreateOutline)) }),
      h(NButton, { size: 'tiny', type: 'error', onClick: () => handleDelete(row.id) }, { icon: () => h(NIcon, null, () => h(TrashOutline)) }),
    ]),
  },
]

async function fetchData() {
  loading.value = true
  try {
    const { data } = await getRuleList({ page: 1, size: 100 })
    rules.value = data.data.records
  } catch {
    // API not available
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)

function openCreate() {
  editingRule.value = null
  model.value = { name: '', targetRole: 'all', maxDuration: 4, maxAdvanceDays: 7, minCancelHours: 24, maxActiveReservations: 3, priority: 0, minCreditScore: 60 }
  showModal.value = true
}

function openEdit(rule: ReservationRule) {
  editingRule.value = rule
  model.value = {
    name: rule.name,
    equipmentId: rule.equipmentId,
    labId: rule.labId,
    targetRole: rule.targetRole,
    maxDuration: rule.maxDuration,
    maxAdvanceDays: rule.maxAdvanceDays,
    minCancelHours: rule.minCancelHours,
    maxActiveReservations: rule.maxActiveReservations,
    priority: rule.priority,
    minCreditScore: rule.minCreditScore,
  }
  showModal.value = true
}

async function handleSave() {
  try { await formRef.value?.validate() } catch { return }
  saving.value = true
  try {
    if (editingRule.value) {
      await updateRule(editingRule.value.id, model.value)
      message.success('规则已更新')
    } else {
      await createRule(model.value)
      message.success('规则已创建')
    }
    showModal.value = false
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '操作失败')
  } finally {
    saving.value = false
  }
}

async function handleToggle(id: number, enabled: boolean) {
  try {
    await toggleRule(id, enabled)
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function handleDelete(id: number) {
  try {
    await deleteRule(id)
    message.success('规则已删除')
    fetchData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '删除失败')
  }
}
</script>

<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-900">预约规则管理</h1>
      <NButton type="primary" @click="openCreate">
        <template #icon><NIcon><AddOutline /></NIcon></template>
        新增规则
      </NButton>
    </div>

    <NCard>
      <NDataTable :columns="columns" :data="rules" :loading="loading" :bordered="false" />
    </NCard>

    <NModal v-model:show="showModal" preset="card" :title="editingRule ? '编辑规则' : '新增规则'" class="max-w-lg">
      <NForm ref="formRef" :model="model" :rules="formRules" label-placement="top">
        <NFormItem path="name" label="规则名称">
          <NInput v-model:value="model.name" placeholder="请输入规则名称" />
        </NFormItem>
        <NFormItem label="适用角色">
          <NSelect v-model:value="model.targetRole" :options="roleOptions" />
        </NFormItem>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem label="最长预约时长 (小时)">
            <NInputNumber v-model:value="model.maxDuration" :min="1" class="w-full" />
          </NFormItem>
          <NFormItem label="最大提前天数">
            <NInputNumber v-model:value="model.maxAdvanceDays" :min="1" class="w-full" />
          </NFormItem>
        </div>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem label="最短取消时间 (小时)">
            <NInputNumber v-model:value="model.minCancelHours" :min="0" class="w-full" />
          </NFormItem>
          <NFormItem label="最大活跃预约数">
            <NInputNumber v-model:value="model.maxActiveReservations" :min="1" class="w-full" />
          </NFormItem>
        </div>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem label="优先级">
            <NInputNumber v-model:value="model.priority" :min="0" class="w-full" />
          </NFormItem>
          <NFormItem label="最低信用积分">
            <NInputNumber v-model:value="model.minCreditScore" :min="0" class="w-full" />
          </NFormItem>
        </div>
        <div class="flex gap-3 justify-end">
          <NButton @click="showModal = false">取消</NButton>
          <NButton type="primary" :loading="saving" @click="handleSave">保存</NButton>
        </div>
      </NForm>
    </NModal>
  </div>
</template>
