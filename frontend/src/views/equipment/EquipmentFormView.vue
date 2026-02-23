<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import {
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
import { ArrowBackOutline, ImageOutline } from '@vicons/ionicons5'
import { useRoute, useRouter } from 'vue-router'
import { getEquipmentDetail, createEquipment, updateEquipment, uploadEquipmentImage } from '@/api/modules/equipment'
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
const pageSubtitle = computed(() => (isEdit.value ? '修改设备的详细信息' : '添加新的实验设备'))

const imageFile = ref<File | null>(null)
const imagePreview = ref<string>('')
const fileInputRef = ref<HTMLInputElement | null>(null)

function handleFileSelect(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  imageFile.value = file
  imagePreview.value = URL.createObjectURL(file)
}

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
  if (e.image) imagePreview.value = e.image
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
    let resultId: number
    if (isEdit.value) {
      await updateEquipment(Number(route.params.id), params)
      resultId = Number(route.params.id)
      message.success('设备更新成功')
    } else {
      const response = await createEquipment(params)
      resultId = response.data.data.id
      message.success('设备创建成功')
    }
    if (imageFile.value) {
      try {
        await uploadEquipmentImage(resultId, imageFile.value)
      } catch {
        message.warning('设备已保存，但图片上传失败')
      }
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
  <div class="max-w-4xl mx-auto">
    <!-- Breadcrumb -->
    <nav class="flex items-center gap-2 text-sm font-mono">
      <button
        class="flex items-center gap-1 text-black font-bold hover:text-[#ff006e] transition-colors uppercase"
        @click="router.push('/admin/equipment')"
      >
        <NIcon :size="16"><ArrowBackOutline /></NIcon>
        设备列表
      </button>
      <span class="text-black font-black">/</span>
      <span class="text-black/60 font-bold">{{ pageTitle }}</span>
    </nav>

    <!-- Page Header -->
    <div class="mt-4">
      <h1 class="text-2xl lg:text-3xl font-black uppercase text-black font-mono">{{ pageTitle }}</h1>
      <p class="font-mono text-black/60 mt-1 font-bold">{{ pageSubtitle }}</p>
    </div>

    <!-- Form Card -->
    <div
      class="bg-white border-2 md:border-4 border-black rounded-none p-6 lg:p-8 mt-6 shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]"
    >
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="top">
        <!-- Section: Image -->
        <div>
          <h3 class="text-sm font-black text-black uppercase tracking-wider mb-4 font-mono bg-[#ffbe0b] border-2 border-black rounded-none inline-block px-3 py-1">设备图片</h3>
          <div
            class="w-48 h-36 rounded-none border-2 md:border-4 border-dashed border-black hover:border-[#ff006e] transition-colors cursor-pointer flex items-center justify-center overflow-hidden relative group"
            @click="fileInputRef?.click()"
          >
            <template v-if="imagePreview">
              <img :src="imagePreview" class="w-full h-full object-cover" />
              <div class="absolute inset-0 bg-black/60 flex flex-col items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                <NIcon :size="24" color="#fff"><ImageOutline /></NIcon>
                <span class="text-xs text-white mt-1 font-mono font-bold uppercase">更换图片</span>
              </div>
            </template>
            <template v-else>
              <div class="flex flex-col items-center">
                <NIcon :size="32" class="text-black/30"><ImageOutline /></NIcon>
                <span class="text-xs font-mono font-bold text-black/50 mt-2 uppercase">点击上传图片</span>
                <span class="text-xs font-mono text-black/30 mt-0.5">支持 JPG、PNG，最大 10MB</span>
              </div>
            </template>
          </div>
          <input
            ref="fileInputRef"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleFileSelect"
          />
        </div>

        <div class="border-t-2 border-black/20 my-6" />

        <!-- Section: Basic Info -->
        <div>
          <h3 class="text-sm font-black text-black uppercase tracking-wider mb-4 font-mono bg-[#00b4d8] border-2 border-black rounded-none inline-block px-3 py-1">基本信息</h3>
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-1">
            <NFormItem path="name" label="设备名称">
              <NInput v-model:value="model.name" placeholder="请输入设备名称" />
            </NFormItem>
            <NFormItem path="model" label="设备型号">
              <NInput v-model:value="model.model" placeholder="请输入设备型号" />
            </NFormItem>
            <NFormItem path="serialNumber" label="序列号">
              <NInput v-model:value="model.serialNumber" placeholder="请输入序列号" />
            </NFormItem>
            <NFormItem path="category" label="设备类型">
              <NSelect v-model:value="model.category" :options="categoryOptions" placeholder="请选择类型" />
            </NFormItem>
          </div>
        </div>

        <div class="border-t-2 border-black/20 my-6" />

        <!-- Section: Affiliation -->
        <div>
          <h3 class="text-sm font-black text-black uppercase tracking-wider mb-4 font-mono bg-[#8338ec] text-white border-2 border-black rounded-none inline-block px-3 py-1">归属与来源</h3>
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-x-6 gap-y-1">
            <NFormItem path="labId" label="所属实验室">
              <NSelect v-model:value="model.labId" :options="labOptions" filterable placeholder="请选择实验室" />
            </NFormItem>
            <NFormItem path="manufacturer" label="制造商">
              <NInput v-model:value="model.manufacturer" placeholder="请输入制造商" />
            </NFormItem>
            <NFormItem path="purchaseDate" label="购入日期">
              <NDatePicker v-model:value="model.purchaseDate" type="date" class="w-full" clearable />
            </NFormItem>
            <NFormItem path="value" label="设备价值">
              <NInputNumber v-model:value="model.value" :min="0" prefix="¥" placeholder="请输入价值" class="w-full" clearable />
            </NFormItem>
          </div>
        </div>

        <div class="border-t-2 border-black/20 my-6" />

        <!-- Section: Description -->
        <div>
          <h3 class="text-sm font-black text-black uppercase tracking-wider mb-4 font-mono bg-[#06d6a0] border-2 border-black rounded-none inline-block px-3 py-1">描述信息</h3>
          <NFormItem path="description" label="设备描述">
            <NInput v-model:value="model.description" type="textarea" :rows="4" placeholder="请输入设备描述" />
          </NFormItem>
        </div>

        <!-- Submit Row -->
        <div class="border-t-2 border-black pt-6 mt-6">
          <div class="flex justify-end gap-3">
            <NButton
              size="large"
              class="!bg-white !text-black !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
              @click="router.back()"
            >
              取消
            </NButton>
            <NButton
              size="large"
              class="!bg-[#ff006e] !text-white !border-2 md:!border-4 !border-black !rounded-none !font-black !uppercase !font-mono !shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:!shadow-none hover:!translate-x-[3px] hover:!translate-y-[3px] !transition-all"
              :loading="saving"
              @click="handleSubmit"
            >
              {{ isEdit ? '保存修改' : '创建设备' }}
            </NButton>
          </div>
        </div>
      </NForm>
    </div>
  </div>
</template>
