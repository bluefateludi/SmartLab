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
    <div class="bg-white/80 border border-green-200 rounded-3xl shadow-2xl shadow-green-100/40 overflow-hidden grid grid-cols-1 md:grid-cols-2">
      <!-- Left panel: brand/features (hidden on mobile) -->
      <div class="hidden md:flex flex-col justify-center bg-gradient-to-br from-green-400 to-emerald-600 p-10 text-white">
        <div class="mb-8">
          <div class="inline-flex h-14 w-14 items-center justify-center rounded-2xl bg-white/20 backdrop-blur mb-4">
            <span class="text-white text-2xl font-bold">C</span>
          </div>
          <h2 class="text-2xl font-bold tracking-tight">校园实验室设备预约系统</h2>
          <p class="text-green-100 mt-2 text-sm leading-relaxed">便捷管理实验室设备资源，优化预约流程，提高设备使用效率</p>
        </div>
        <div class="space-y-4">
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><CalendarOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">在线预约</p>
              <p class="text-green-200 text-xs">随时随地预约实验室设备，自动检测时段冲突</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><ShieldCheckmarkOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">信用体系</p>
              <p class="text-green-200 text-xs">信用积分管理，规范设备使用行为</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><PulseOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">实时状态</p>
              <p class="text-green-200 text-xs">设备状态实时推送，掌握设备动态</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right panel: login form -->
      <div class="p-8 pt-6 flex flex-col justify-center">
        <div class="md:hidden h-2 bg-gradient-to-r from-green-400 to-emerald-600 -mx-8 -mt-6 mb-6" />
        <div class="text-center mb-8">
          <div class="md:hidden inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-tr from-green-400 to-emerald-600 shadow-lg shadow-green-200/40 mb-3">
            <span class="text-white text-xl font-bold">C</span>
          </div>
          <h1 class="text-2xl font-bold text-gray-900 tracking-tight">欢迎回来</h1>
          <p class="text-sm text-gray-500 mt-1">登录校园实验室设备预约系统</p>
        </div>

        <NForm ref="formRef" :model="model" :rules="rules" label-placement="left" size="large">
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

        <p class="text-center text-sm text-gray-500 mt-6">
          还没有账号？
          <RouterLink to="/register" class="text-green-700 font-medium hover:underline">立即注册</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
