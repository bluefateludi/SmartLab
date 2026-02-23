<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  NButton,
  NSelect,
  NIcon,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { PersonOutline, FlashOutline, StarOutline } from '@vicons/ionicons5'
import { RouterLink, useRouter } from 'vue-router'
import { register } from '@/api/modules/auth'
import { ROLE_STUDENT, ROLE_TEACHER } from '@/constants/roles'

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const router = useRouter()
const message = useMessage()

const model = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: '',
  role: null as typeof ROLE_TEACHER | typeof ROLE_STUDENT | null,
  department: '',
  studentId: '',
})

const showStudentId = computed(() => model.role === ROLE_STUDENT)

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度 3-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule, value: string) =>
        value === model.password ? true : new Error('两次密码输入不一致'),
      trigger: 'blur',
    },
  ],
  realName: { required: true, message: '请输入真实姓名', trigger: 'blur' },
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' },
  ],
  phone: { required: true, message: '请输入手机号', trigger: 'blur' },
  role: { required: true, message: '请选择身份', trigger: 'change' },
  department: { required: true, message: '请输入所属院系', trigger: 'blur' },
}

const roleOptions = [
  { label: '学生', value: ROLE_STUDENT },
  { label: '教师', value: ROLE_TEACHER },
]

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }
  loading.value = true
  try {
    await register({
      username: model.username,
      password: model.password,
      realName: model.realName,
      email: model.email,
      phone: model.phone,
      role: model.role!,
      department: model.department,
      studentId: showStudentId.value ? model.studentId : undefined,
    })
    message.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    message.error(error instanceof Error ? error.message : '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="w-full max-w-5xl">
    <div class="bg-white/80 border border-green-200 rounded-3xl shadow-2xl shadow-green-100/40 overflow-hidden grid grid-cols-1 md:grid-cols-5">
      <!-- Left panel: brand/features (hidden on mobile), 2 cols -->
      <div class="hidden md:flex md:col-span-2 flex-col justify-center bg-gradient-to-br from-green-400 to-emerald-600 p-10 text-white">
        <div class="mb-8">
          <div class="inline-flex h-14 w-14 items-center justify-center rounded-2xl bg-white/20 backdrop-blur mb-4">
            <span class="text-white text-2xl font-bold">C</span>
          </div>
          <h2 class="text-2xl font-bold tracking-tight">加入我们</h2>
          <p class="text-green-100 mt-2 text-sm leading-relaxed">注册即可开始预约实验室设备</p>
        </div>
        <div class="space-y-4">
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><PersonOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">多角色支持</p>
              <p class="text-green-200 text-xs">支持学生和教师身份注册</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><FlashOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">快速开始</p>
              <p class="text-green-200 text-xs">注册后即可浏览和预约设备</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-lg bg-white/20 flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#fff"><StarOutline /></NIcon>
            </div>
            <div>
              <p class="font-medium text-sm">信用初始</p>
              <p class="text-green-200 text-xs">新用户默认 100 信用积分</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right panel: register form, 3 cols -->
      <div class="md:col-span-3 p-8 pt-6">
        <div class="md:hidden h-2 bg-gradient-to-r from-green-400 to-emerald-600 -mx-8 -mt-6 mb-6" />
        <div class="text-center mb-6">
          <div class="md:hidden inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-tr from-green-400 to-emerald-600 shadow-lg shadow-green-200/40 mb-3">
            <span class="text-white text-xl font-bold">C</span>
          </div>
          <h1 class="text-2xl font-bold text-gray-900 tracking-tight">创建账号</h1>
          <p class="text-sm text-gray-500 mt-1">注册校园实验室设备预约系统</p>
        </div>

        <NForm ref="formRef" :model="model" :rules="rules" label-placement="top" size="large">
          <div class="grid grid-cols-2 gap-x-4">
            <NFormItem path="username" label="用户名">
              <NInput v-model:value="model.username" placeholder="请输入用户名" />
            </NFormItem>
            <NFormItem path="realName" label="真实姓名">
              <NInput v-model:value="model.realName" placeholder="请输入真实姓名" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-2 gap-x-4">
            <NFormItem path="password" label="密码">
              <NInput v-model:value="model.password" type="password" show-password-on="click" placeholder="请输入密码" />
            </NFormItem>
            <NFormItem path="confirmPassword" label="确认密码">
              <NInput v-model:value="model.confirmPassword" type="password" show-password-on="click" placeholder="再次输入密码" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-2 gap-x-4">
            <NFormItem path="email" label="邮箱">
              <NInput v-model:value="model.email" placeholder="请输入邮箱" />
            </NFormItem>
            <NFormItem path="phone" label="手机号">
              <NInput v-model:value="model.phone" placeholder="请输入手机号" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-2 gap-x-4">
            <NFormItem path="role" label="身份">
              <NSelect v-model:value="model.role" :options="roleOptions" placeholder="请选择身份" />
            </NFormItem>
            <NFormItem path="department" label="所属院系">
              <NInput v-model:value="model.department" placeholder="请输入院系" />
            </NFormItem>
          </div>
          <NFormItem v-if="showStudentId" path="studentId" label="学号">
            <NInput v-model:value="model.studentId" placeholder="请输入学号" />
          </NFormItem>
          <NButton type="primary" block :loading="loading" @click="handleSubmit">
            注册
          </NButton>
        </NForm>

        <p class="text-center text-sm text-gray-500 mt-6">
          已有账号？
          <RouterLink to="/login" class="text-green-700 font-medium hover:underline">立即登录</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
