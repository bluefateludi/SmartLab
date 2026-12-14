<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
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
  <section class="min-w-0">
    <h1>账号登录</h1>
    <p class="text-sm text-nb-secondary mt-2 mb-7">使用已通过审核的学生、教师或管理员账号。</p>
    <NForm ref="formRef" :model="model" :rules="rules" label-placement="top" size="large">
      <NFormItem path="username" label="用户名">
        <NInput v-model:value="model.username" placeholder="请输入用户名" :input-props="{ autocomplete: 'username' }" @keydown.enter="handleSubmit" />
      </NFormItem>
      <NFormItem path="password" label="密码">
        <NInput
          v-model:value="model.password"
          type="password"
          show-password-on="click"
          placeholder="请输入密码"
          :input-props="{ autocomplete: 'current-password' }"
          @keydown.enter="handleSubmit"
        />
      </NFormItem>
      <NButton type="primary" block :loading="loading" @click="handleSubmit">
        登录
      </NButton>
    </NForm>
    <p class="text-center text-sm text-nb-secondary mt-6">
      还没有账号？<RouterLink to="/register" class="auth-link">立即注册</RouterLink>
    </p>
  </section>
</template>
