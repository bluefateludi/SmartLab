<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NButton,
  NIcon,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { useRoute, useRouter } from 'vue-router'
import { useReservation } from '@/composables/useReservation'
import { RESERVATION_FORM_TEXT } from '@/constants/reservation'

const route = useRoute()
const router = useRouter()
const message = useMessage()
const { submit, submitting } = useReservation()
const formRef = ref<FormInst | null>(null)

const model = reactive({
  equipmentId: null as number | null,
  date: '',
  startTime: '',
  endTime: '',
  purpose: '',
  participants: 1,
  remark: '',
})

const rules: FormRules = {
  purpose: { required: true, message: RESERVATION_FORM_TEXT.purposeRequired, trigger: 'blur' },
  participants: { required: true, type: 'number', min: 1, message: RESERVATION_FORM_TEXT.participantsRequired, trigger: 'blur' },
}

const selectedPeriod = computed(() =>
  model.date && model.startTime && model.endTime
    ? `${model.date} ${model.startTime} - ${model.endTime}`
    : RESERVATION_FORM_TEXT.noSelectedPeriod,
)

const canSubmit = computed(() => !!model.equipmentId && !!model.date && !!model.startTime && !!model.endTime)

onMounted(() => {
  const eqId = Number(route.query.equipmentId)
  model.equipmentId = Number.isFinite(eqId) && eqId > 0 ? eqId : null
  model.date = typeof route.query.date === 'string' ? route.query.date : ''
  model.startTime = typeof route.query.startTime === 'string' ? route.query.startTime : ''
  model.endTime = typeof route.query.endTime === 'string' ? route.query.endTime : ''
})

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  if (!model.equipmentId || !model.date || !model.startTime || !model.endTime) {
    message.warning(RESERVATION_FORM_TEXT.missingParamsWarning)
    return
  }
  await submit({
    equipmentId: model.equipmentId,
    date: model.date,
    startTime: model.startTime,
    endTime: model.endTime,
    purpose: model.purpose,
    participants: model.participants,
    remark: model.remark || undefined,
  })
}
</script>

<template>
  <div class="space-y-4">
    <NButton text @click="router.back()">
      <template #icon><NIcon><ArrowBackOutline /></NIcon></template>
      {{ RESERVATION_FORM_TEXT.back }}
    </NButton>

    <NCard :title="RESERVATION_FORM_TEXT.cardTitle">
      <div class="mb-4 rounded-2xl bg-green-50 px-4 py-3 text-sm">
        <p class="text-green-700">{{ RESERVATION_FORM_TEXT.selectedSlotLabel }}</p>
        <p class="font-medium text-green-800">{{ selectedPeriod }}</p>
      </div>
      <NForm ref="formRef" :model="model" :rules="rules" label-placement="top" class="max-w-2xl">
        <NFormItem path="purpose" :label="RESERVATION_FORM_TEXT.purposeLabel">
          <NInput v-model:value="model.purpose" type="textarea" :rows="3" :placeholder="RESERVATION_FORM_TEXT.purposePlaceholder" />
        </NFormItem>
        <NFormItem path="participants" :label="RESERVATION_FORM_TEXT.participantsLabel">
          <NInputNumber v-model:value="model.participants" :min="1" :max="50" class="w-full" />
        </NFormItem>
        <NFormItem path="remark" :label="RESERVATION_FORM_TEXT.remarkLabel">
          <NInput v-model:value="model.remark" type="textarea" :rows="2" :placeholder="RESERVATION_FORM_TEXT.remarkPlaceholder" />
        </NFormItem>
        <div class="flex gap-3">
          <NButton type="primary" :loading="submitting" :disabled="!canSubmit" @click="handleSubmit">{{ RESERVATION_FORM_TEXT.submitButton }}</NButton>
          <NButton @click="router.back()">{{ RESERVATION_FORM_TEXT.cancelButton }}</NButton>
        </div>
      </NForm>
    </NCard>
  </div>
</template>
