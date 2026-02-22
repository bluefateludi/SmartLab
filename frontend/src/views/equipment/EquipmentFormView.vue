<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NSelect,
  NInputNumber,
  NDatePicker,
  NButton,
  NIcon,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { useRoute, useRouter } from 'vue-router'
import { getEquipmentDetail, createEquipment, updateEquipment } from '@/api/modules/equipment'
import { getLabList } from '@/api/modules/lab'
import { useDictStore } from '@/stores/dict'
import { useQuery, useQueryClient } from '@tanstack/vue-query'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const dictStore = useDictStore()
const queryClient = useQueryClient()
const formRef = ref<FormInst | null>(null)
const saving = ref(false)

const isEdit = computed(() => !!route.params.id)
const pageTitle = computed(() => (isEdit.value ? '编辑设备' : '新增设备'))

const model = reactive({
  name: '',
  model: '',
  serialNumber: '',
  category: null as string | null,
  labId: null as number | null,
  description: '',
  manufacturer: '',
  purchaseDate: null as number | null,
  value: null as number | null,
})

const { data: labData, isLoading: labLoading } = useQuery({
  queryKey: ['labs', 'list', { page: 1, size: 100 }],
  queryFn: () => getLabList({ page: 1, size: 100 }).then(r => r.data.data),
})
const labOptions = computed(() =>
  (labData.value?.records ?? []).map((l) => ({ label: l.name, value: l.id }))
)

const equipmentId = computed(() => {
  const n = Number(route.params.id)
  return Number.isFinite(n) ? n : 0
})
const { data: equipmentData, isLoading: equipLoading } = useQuery({
  queryKey: ['equipment', 'detail', equipmentId],
  queryFn: () => getEquipmentDetail(equipmentId.value).then(r => r.data.data),
  enabled: isEdit,
})

const loading = computed(() => labLoading.value || (isEdit.value && equipLoading.value))

watch(equipmentData, (e) => {
  if (!e) return
  model.name = e.name
  model.model = e.model
  model.serialNumber = e.serialNumber
  model.category = e.category
  model.labId = e.labId
  model.description = e.description ?? ''
  model.manufacturer = e.manufacturer ?? ''
  model.purchaseDate = e.purchaseDate ? new Date(e.purchaseDate).getTime() : null
  model.value = e.value ?? null
}, { immediate: true })

const categoryOptions = dictStore.getDict('equipmentCategory').map((d) => ({
  label: d.label,
  value: d.value as string,
}))

const rules: FormRules = {
  name: { required: true, message: '请输入设备名称', trigger: 'blur' },
  model: { required: true, message: '请输入设备型号', trigger: 'blur' },
  serialNumber: { required: true, message: '请输入序列号', trigger: 'blur' },
  category: { required: true, message: '请选择设备类型', trigger: 'change' },
  labId: { required: true, type: 'number', message: '请选择所属实验室', trigger: 'change' },
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    const params = {
      name: model.name,
      model: model.model,
      serialNumber: model.serialNumber,
      category: model.category!,
      labId: model.labId!,
      description: model.description || undefined,
      manufacturer: model.manufacturer || undefined,
      purchaseDate: model.purchaseDate ? new Date(model.purchaseDate).toISOString().slice(0, 10) : undefined,
      value: model.value ?? undefined,
    }
    if (isEdit.value) {
      await updateEquipment(Number(route.params.id), params)
      message.success('设备更新成功')
    } else {
      await createEquipment(params)
      message.success('设备创建成功')
    }
    queryClient.invalidateQueries({ queryKey: ['equipment'] })
    router.push('/admin/equipment')
  } catch (error) {
    message.error('操作失败')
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

    <NCard :title="pageTitle">
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="top" class="max-w-2xl">
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem path="name" label="设备名称">
            <NInput v-model:value="model.name" placeholder="请输入设备名称" />
          </NFormItem>
          <NFormItem path="model" label="设备型号">
            <NInput v-model:value="model.model" placeholder="请输入设备型号" />
          </NFormItem>
        </div>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem path="serialNumber" label="序列号">
            <NInput v-model:value="model.serialNumber" placeholder="请输入序列号" />
          </NFormItem>
          <NFormItem path="category" label="设备类型">
            <NSelect v-model:value="model.category" :options="categoryOptions" placeholder="请选择类型" />
          </NFormItem>
        </div>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem path="labId" label="所属实验室">
            <NSelect v-model:value="model.labId" :options="labOptions" placeholder="请选择实验室" />
          </NFormItem>
          <NFormItem path="manufacturer" label="制造商">
            <NInput v-model:value="model.manufacturer" placeholder="请输入制造商" />
          </NFormItem>
        </div>
        <div class="grid grid-cols-2 gap-x-4">
          <NFormItem path="purchaseDate" label="购入日期">
            <NDatePicker v-model:value="model.purchaseDate" type="date" class="w-full" clearable />
          </NFormItem>
          <NFormItem path="value" label="设备价值 (元)">
            <NInputNumber v-model:value="model.value" :min="0" placeholder="请输入价值" class="w-full" clearable />
          </NFormItem>
        </div>
        <NFormItem path="description" label="设备描述">
          <NInput v-model:value="model.description" type="textarea" :rows="3" placeholder="请输入设备描述" />
        </NFormItem>
        <div class="flex gap-3">
          <NButton type="primary" :loading="saving" @click="handleSubmit">
            {{ isEdit ? '更新' : '创建' }}
          </NButton>
          <NButton @click="router.back()">取消</NButton>
        </div>
      </NForm>
    </NCard>
  </div>
</template>
