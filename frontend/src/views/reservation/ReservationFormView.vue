<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NIcon,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { ArrowBackOutline } from '@vicons/ionicons5'
import { useRoute, useRouter } from 'vue-router'
import { useReservation } from '@/composables/useReservation'
import { RESERVATION_FORM_TEXT } from '@/constants/reservation'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

useScrollAnimation()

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
    <button
      class="inline-flex items-center gap-2 border-4 border-black bg-white px-4 py-2 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
      @click="router.back()"
    >
      <NIcon size="18"><ArrowBackOutline /></NIcon>
      {{ RESERVATION_FORM_TEXT.back }}
    </button>

    <div class="scroll-reveal border-4 border-black bg-white p-6 rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <h2 class="text-xl font-black uppercase font-mono text-black bg-[#8338ec] text-white inline-block px-3 py-1 border-4 border-black mb-6">{{ RESERVATION_FORM_TEXT.cardTitle }}</h2>

      <div class="mb-6 border-4 border-black bg-[#06d6a0] px-4 py-3 rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <p class="font-black uppercase font-mono text-black text-sm">{{ RESERVATION_FORM_TEXT.selectedSlotLabel }}</p>
        <p class="font-black font-mono text-black">{{ selectedPeriod }}</p>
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
          <button
            type="button"
            :disabled="!canSubmit || submitting"
            class="border-4 border-black bg-[#ff006e] text-white px-6 py-3 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] disabled:hover:translate-x-0 disabled:hover:translate-y-0"
            @click="handleSubmit"
          >
            {{ RESERVATION_FORM_TEXT.submitButton }}
          </button>
          <button
            type="button"
            class="border-4 border-black bg-white text-black px-6 py-3 font-black uppercase font-mono rounded-none shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="router.back()"
          >
            {{ RESERVATION_FORM_TEXT.cancelButton }}
          </button>
        </div>
      </NForm>
    </div>
  </div>
</template>
