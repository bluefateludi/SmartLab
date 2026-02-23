<script setup lang="ts">
import { ref, reactive } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { useAuthStore } from '@/stores/auth'
import { updateProfile, changePassword } from '@/api/modules/user'

const authStore = useAuthStore()
const message = useMessage()
const profileRef = ref<FormInst | null>(null)
const passwordRef = ref<FormInst | null>(null)
const savingProfile = ref(false)
const savingPassword = ref(false)

const profileModel = reactive({
  realName: authStore.user?.realName ?? '',
  email: authStore.user?.email ?? '',
  phone: authStore.user?.phone ?? '',
})

const passwordModel = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const profileRules: FormRules = {
  realName: { required: true, message: '请输入姓名', trigger: 'blur' },
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效邮箱', trigger: 'blur' },
  ],
  phone: { required: true, message: '请输入手机号', trigger: 'blur' },
}

const passwordRules: FormRules = {
  oldPassword: { required: true, message: '请输入当前密码', trigger: 'blur' },
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule, value: string) =>
        value === passwordModel.newPassword ? true : new Error('两次密码不一致'),
      trigger: 'blur',
    },
  ],
}

async function handleSaveProfile() {
  try { await profileRef.value?.validate() } catch { return }
  savingProfile.value = true
  try {
    const { data } = await updateProfile(profileModel)
    authStore.setUser(data.data)
    message.success('个人信息已更新')
  } catch (error) {
    message.error(error instanceof Error ? error.message : '更新失败')
  } finally {
    savingProfile.value = false
  }
}

async function handleChangePassword() {
  try { await passwordRef.value?.validate() } catch { return }
  savingPassword.value = true
  try {
    await changePassword({ oldPassword: passwordModel.oldPassword, newPassword: passwordModel.newPassword })
    message.success('密码已修改')
    passwordModel.oldPassword = ''
    passwordModel.newPassword = ''
    passwordModel.confirmPassword = ''
  } catch (error) {
    message.error(error instanceof Error ? error.message : '修改失败')
  } finally {
    savingPassword.value = false
  }
}
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-4xl font-black uppercase tracking-tight text-black">个人中心</h1>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- Profile Info Card -->
      <div class="space-y-6">
        <div class="bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] p-6">
          <div class="flex items-center gap-4 mb-6">
            <!-- Avatar with thick border -->
            <div class="w-16 h-16 border-4 border-black rounded-none bg-[#8338ec] flex items-center justify-center shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
              <span class="text-2xl font-black text-white uppercase">{{ authStore.user?.realName?.charAt(0) ?? 'U' }}</span>
            </div>
            <div>
              <h2 class="text-xl font-black text-black uppercase">{{ authStore.user?.realName }}</h2>
              <div class="flex items-center gap-2 mt-1">
                <span class="px-2 py-0.5 bg-[#00b4d8] text-white border-2 border-black rounded-none text-xs font-black uppercase">{{ authStore.user?.role }}</span>
                <span class="text-sm font-mono text-black/70">{{ authStore.user?.department }}</span>
              </div>
            </div>
          </div>

          <!-- Info table -->
          <div class="border-4 border-black rounded-none overflow-hidden">
            <div class="flex border-b-2 border-black">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-black">用户名</div>
              <div class="flex-1 px-4 py-3 font-mono text-black">{{ authStore.user?.username }}</div>
            </div>
            <div class="flex border-b-2 border-black">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-black">邮箱</div>
              <div class="flex-1 px-4 py-3 font-mono text-black">{{ authStore.user?.email }}</div>
            </div>
            <div class="flex border-b-2 border-black">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-black">手机号</div>
              <div class="flex-1 px-4 py-3 font-mono text-black">{{ authStore.user?.phone }}</div>
            </div>
            <div class="flex">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-black">信用积分</div>
              <div class="flex-1 px-4 py-3 font-black text-2xl text-black">{{ authStore.user?.creditScore }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- Forms Column -->
      <div class="space-y-6">
        <!-- Edit Profile Card -->
        <div class="bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="bg-[#00b4d8] border-b-4 border-black px-6 py-3">
            <h3 class="font-black text-white uppercase tracking-wide">编辑信息</h3>
          </div>
          <div class="p-6">
            <NForm ref="profileRef" :model="profileModel" :rules="profileRules" label-placement="top">
              <NFormItem path="realName" label="姓名">
                <NInput v-model:value="profileModel.realName" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <NFormItem path="email" label="邮箱">
                <NInput v-model:value="profileModel.email" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <NFormItem path="phone" label="手机号">
                <NInput v-model:value="profileModel.phone" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <button
                type="button"
                class="w-full bg-[#ff006e] text-white border-4 border-black rounded-none px-6 py-3 font-black uppercase tracking-wide shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
                :disabled="savingProfile"
                @click="handleSaveProfile"
              >
                {{ savingProfile ? '保存中...' : '保存' }}
              </button>
            </NForm>
          </div>
        </div>

        <!-- Change Password Card -->
        <div class="bg-white border-4 border-black rounded-none shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
          <div class="bg-[#8338ec] border-b-4 border-black px-6 py-3">
            <h3 class="font-black text-white uppercase tracking-wide">修改密码</h3>
          </div>
          <div class="p-6">
            <NForm ref="passwordRef" :model="passwordModel" :rules="passwordRules" label-placement="top">
              <NFormItem path="oldPassword" label="当前密码">
                <NInput v-model:value="passwordModel.oldPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <NFormItem path="newPassword" label="新密码">
                <NInput v-model:value="passwordModel.newPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <NFormItem path="confirmPassword" label="确认新密码">
                <NInput v-model:value="passwordModel.confirmPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-black font-mono" />
              </NFormItem>
              <button
                type="button"
                class="w-full bg-[#8338ec] text-white border-4 border-black rounded-none px-6 py-3 font-black uppercase tracking-wide shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
                :disabled="savingPassword"
                @click="handleChangePassword"
              >
                {{ savingPassword ? '修改中...' : '修改密码' }}
              </button>
            </NForm>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
