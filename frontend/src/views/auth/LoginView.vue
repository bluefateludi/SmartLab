<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NCheckbox,
  type FormInst,
  type FormRules,
} from 'naive-ui'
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
  <div class="w-full max-w-md">
    <div class="bg-white rounded-2xl shadow-xl shadow-indigo-100/50 overflow-hidden">
      <div class="h-2 bg-gradient-to-r from-[#4F46E5] to-[#818CF8]" />
      <div class="p-8 pt-6">
        <div class="text-center mb-8">
          <div class="inline-flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-tr from-[#4F46E5] to-[#818CF8] shadow-lg shadow-indigo-200 mb-3">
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
          <RouterLink to="/register" class="text-[#4F46E5] font-medium hover:underline">立即注册</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
