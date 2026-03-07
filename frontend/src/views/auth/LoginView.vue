<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NCheckbox,
  NIcon,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { CalendarOutline, ShieldCheckmarkOutline, PulseOutline } from '@vicons/ionicons5'
import { RouterLink, useRouter } from 'vue-router'
import { useAuth } from '@/composables/useAuth'
import { BusinessError } from '@/utils/error-codes'

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const { login } = useAuth()
const router = useRouter()
const message = useMessage()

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
  } catch (error) {
    if (error instanceof BusinessError && error.code === 1005) {
      router.push('/pending-approval')
      return
    }
    message.error(error instanceof Error ? error.message : '登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="w-full max-w-4xl">
    <div class="bg-surface border-4 border-nb rounded-none nb-shadow-8 overflow-hidden grid grid-cols-1 md:grid-cols-2">
      <!-- Left panel: brand/features (hidden on mobile) -->
      <div class="hidden md:flex flex-col justify-center bg-[#00b4d8] border-r-4 border-nb p-10 text-black">
        <div class="mb-8">
          <div class="inline-flex h-14 w-14 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-nb nb-shadow-3 mb-4">
            <span class="text-black text-2xl font-black">C</span>
          </div>
          <h2 class="text-2xl font-black tracking-tight">校园实验室</h2>
          <p class="text-black/70 mt-2 text-sm font-mono leading-relaxed">设备预约管理系统</p>
        </div>
        <div class="space-y-4">
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><CalendarOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm">在线预约</p>
              <p class="text-black/60 text-xs font-mono">自动冲突检测</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><ShieldCheckmarkOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm">信用体系</p>
              <p class="text-black/60 text-xs font-mono">追踪使用行为</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><PulseOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm">实时状态</p>
              <p class="text-black/60 text-xs font-mono">设备状态实时更新</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right panel: login form -->
      <div class="p-6 md:p-8 flex flex-col justify-center">
        <div class="md:hidden h-3 bg-[#ff006e] border-b-4 border-nb -mx-6 -mt-6 mb-6" />
        <div class="text-center mb-8">
          <div class="md:hidden inline-flex h-12 w-12 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-nb nb-shadow-3 mb-3">
            <span class="text-black text-xl font-black">C</span>
          </div>
          <h1 class="text-4xl md:text-5xl font-black text-nb tracking-tight">
            <span class="bg-[#ffbe0b] px-2 py-1 border-4 border-nb inline-block rotate-[-1deg] nb-shadow-3">Login</span>
          </h1>
          <p class="text-sm font-mono text-nb mt-3">校园实验室设备预约系统</p>
        </div>

        <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" label-width="80" label-align="center" size="large">
          <NFormItem path="username" label="用户名">
            <NInput v-model:value="model.username" placeholder="请输入用户名" @keydown.enter="handleSubmit" />
          </NFormItem>
          <NFormItem path="password" label="密码">
            <NInput
              v-model:value="model.password"
              type="password"
              show-password-on="click"
              placeholder="请输入密码"
              @keydown.enter="handleSubmit"
            />
          </NFormItem>
          <div class="flex items-center justify-between mb-6">
            <NCheckbox v-model:checked="model.remember">记住我</NCheckbox>
          </div>
          <NButton type="primary" block :loading="loading" @click="handleSubmit">
            登录
          </NButton>
        </NForm>

        <p class="text-center text-sm font-mono text-nb mt-6">
          还没有账号？
          <RouterLink to="/register" class="font-black underline decoration-4 decoration-[#ff006e] hover:bg-[#ff006e] hover:text-white transition-all">立即注册</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
