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
    message.success('注册成功，待管理员审核后可登录')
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
    <div class="bg-surface border-4 border-nb rounded-none nb-shadow-8 overflow-hidden grid grid-cols-1 md:grid-cols-5">
      <!-- Left panel: brand/features (hidden on mobile), 2 cols -->
      <div class="hidden md:flex md:col-span-2 flex-col justify-center bg-[#8338ec] border-r-4 border-nb p-10 text-black">
        <div class="mb-8">
          <div class="inline-flex h-14 w-14 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-nb nb-shadow-3 mb-4">
            <span class="text-black text-2xl font-black">C</span>
          </div>
          <h2 class="text-2xl font-black uppercase tracking-tight text-white">Join Us</h2>
          <p class="text-white/70 mt-2 text-sm font-mono leading-relaxed">注册后需管理员审核</p>
        </div>
        <div class="space-y-4">
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><PersonOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm text-white">多角色支持</p>
              <p class="text-white/60 text-xs font-mono">学生与教师账号</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><FlashOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm text-white">快速上手</p>
              <p class="text-white/60 text-xs font-mono">审核通过后即可登录使用</p>
            </div>
          </div>
          <div class="flex items-start gap-3">
            <div class="w-8 h-8 rounded-none bg-surface border-4 border-nb flex items-center justify-center shrink-0 mt-0.5">
              <NIcon size="16" color="#000"><StarOutline /></NIcon>
            </div>
            <div>
              <p class="font-black text-sm text-white">初始信用</p>
              <p class="text-white/60 text-xs font-mono">注册赠送 100 信用积分</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Right panel: register form, 3 cols -->
      <div class="md:col-span-3 p-6 md:p-8">
        <div class="md:hidden h-3 bg-[#8338ec] border-b-4 border-nb -mx-6 -mt-6 mb-6" />
        <div class="text-center mb-6">
          <div class="md:hidden inline-flex h-12 w-12 items-center justify-center rounded-none bg-[#ffbe0b] border-4 border-nb nb-shadow-3 mb-3">
            <span class="text-black text-xl font-black">C</span>
          </div>
          <h1 class="text-4xl md:text-5xl font-black text-nb uppercase tracking-tight">
            <span class="bg-[#06d6a0] px-2 py-1 border-4 border-nb inline-block rotate-[1deg] nb-shadow-3">Sign Up</span>
          </h1>
          <p class="text-sm font-mono text-nb mt-3">校园实验室设备预约系统</p>
        </div>

        <NForm ref="formRef" :model="model" :rules="rules" label-placement="top" size="large">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-x-4">
            <NFormItem path="username" label="用户名">
              <NInput v-model:value="model.username" placeholder="请输入用户名" />
            </NFormItem>
            <NFormItem path="realName" label="真实姓名">
              <NInput v-model:value="model.realName" placeholder="请输入真实姓名" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-x-4">
            <NFormItem path="password" label="密码">
              <NInput v-model:value="model.password" type="password" show-password-on="click" placeholder="请输入密码" />
            </NFormItem>
            <NFormItem path="confirmPassword" label="确认密码">
              <NInput v-model:value="model.confirmPassword" type="password" show-password-on="click" placeholder="请再次输入密码" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-x-4">
            <NFormItem path="email" label="邮箱">
              <NInput v-model:value="model.email" placeholder="请输入邮箱" />
            </NFormItem>
            <NFormItem path="phone" label="手机号">
              <NInput v-model:value="model.phone" placeholder="请输入手机号" />
            </NFormItem>
          </div>
          <div class="grid grid-cols-1 md:grid-cols-2 gap-x-4">
            <NFormItem path="role" label="身份">
              <NSelect v-model:value="model.role" :options="roleOptions" placeholder="请选择身份" />
            </NFormItem>
            <NFormItem path="department" label="所属院系">
              <NInput v-model:value="model.department" placeholder="请输入所属院系" />
            </NFormItem>
          </div>
          <NFormItem v-if="showStudentId" path="studentId" label="学号">
            <NInput v-model:value="model.studentId" placeholder="请输入学号" />
          </NFormItem>
          <NButton type="primary" block :loading="loading" @click="handleSubmit">
            注册
          </NButton>
        </NForm>

        <p class="text-center text-sm font-mono text-nb mt-6">
          已有账号？
          <RouterLink to="/login" class="font-black underline decoration-4 decoration-[#ff006e] hover:bg-[#ff006e] hover:text-white transition-all">去登录</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
