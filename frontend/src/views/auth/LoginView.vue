<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NCheckbox,
  NIcon,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { CalendarOutline, ShieldCheckmarkOutline, PulseOutline } from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
import { useAuth } from '@/composables/useAuth'

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const { login } = useAuth()

const model = reactive({
  username: '',
  password: '',
  remember: false,
})

const rules: FormRules = {
  username: { required: true, message: '请输入用户名', trigger: 'blur' },
  password: { required: true, message: '请输入密码', trigger: 'blur' },
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await login({ username: model.username, password: model.password })
  } catch {
    // error handled in useAuth
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="w-full max-w-4xl">
    <div class="bg-white border-4 border-black rounded-none shadow-[8px_8px_0px_0px_rgba(0,0,0,1)] overflow-hidden grid grid-cols-1 md:grid-cols-2">
      <!-- Left panel: brand/features (hidden on mobile) -->
      <div class="hidden md:flex flex-col justify-center bg-[#00b4d8] border-r-4 border-black p-10 text-black">
        <div class="mb-8">
          <div class="inline-flex h-14 w-14 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-black shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] mb-4">
            <span class="text-black text-2xl font-black">C</span>
          </div>
          <h2 class="text-2xl font-black uppercase tracking-tight">Campus Lab</h2>
          <p class="text-black/70 mt-2 text-sm font-mono leading-relaxed">Equipment Reservation System</p>
        </div>
        <div class="space-y-4">
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-white border-4 border-black flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><CalendarOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm uppercase">Online Booking</p>
              <p class="text-black/60 text-xs font-mono">Auto conflict detection</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-white border-4 border-black flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><ShieldCheckmarkOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm uppercase">Credit System</p>
              <p class="text-black/60 text-xs font-mono">Track usage behavior</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-white border-4 border-black flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><PulseOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm uppercase">Realtime Status</p>
              <p class="text-black/60 text-xs font-mono">Live equipment updates</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right panel: login form -->
      <div class="p-6 md:p-8 flex flex-col justify-center">
        <div class="md:hidden h-3 bg-[#ff006e] border-b-4 border-black -mx-6 -mt-6 mb-6" />
        <div class="text-center mb-8">
          <div class="md:hidden inline-flex h-12 w-12 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-black shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] mb-3">
            <span class="text-black text-xl font-black">C</span>
          </div>
          <h1 class="text-4xl md:text-5xl font-black text-black uppercase tracking-tight">
            <span class="bg-[#ffbe0b] px-2 py-1 border-4 border-black inline-block rotate-[-1deg] shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]">Login</span>
          </h1>
          <p class="text-sm font-mono text-black mt-3">Campus Lab Equipment Reservation</p>
        </div>

        <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" size="large">
          <NFormItem path="username" label="Username">
            <NInput v-model:value="model.username" placeholder="Enter username" @keydown.enter="handleSubmit" />
          </NFormItem>
          <NFormItem path="password" label="Password">
            <NInput
              v-model:value="model.password"
              type="password"
              show-password-on="click"
              placeholder="Enter password"
              @keydown.enter="handleSubmit"
            />
          </NFormItem>
          <div class="flex items-center justify-between mb-6">
            <NCheckbox v-model:checked="model.remember">Remember me</NCheckbox>
          </div>
          <NButton type="primary" block :loading="loading" @click="handleSubmit">
            LOGIN
          </NButton>
        </NForm>

        <p class="text-center text-sm font-mono text-black mt-6">
          No account yet?
          <RouterLink to="/register" class="font-black underline decoration-4 decoration-[#ff006e] hover:bg-[#ff006e] hover:text-white transition-all">Sign Up</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
