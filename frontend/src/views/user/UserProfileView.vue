<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  NCard,
  NForm,
  NFormItem,
  NInput,
  NButton,
  NAvatar,
  NDescriptions,
  NDescriptionsItem,
  NTag,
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
  <div class="space-y-4">
    <h1 class="text-2xl font-bold text-gray-900">个人中心</h1>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div class="space-y-4">
        <NCard>
          <div class="flex items-center gap-4 mb-6">
            <NAvatar :size="64" round>{{ authStore.user?.realName?.charAt(0) ?? 'U' }}</NAvatar>
            <div>
              <h2 class="text-lg font-semibold text-gray-900">{{ authStore.user?.realName }}</h2>
              <div class="flex items-center gap-2 mt-1">
                <NTag size="small" :bordered="false" type="info">{{ authStore.user?.role }}</NTag>
                <span class="text-sm text-gray-500">{{ authStore.user?.department }}</span>
              </div>
            </div>
          </div>
          <NDescriptions :column="1" label-placement="left" bordered>
            <NDescriptionsItem label="用户名">{{ authStore.user?.username }}</NDescriptionsItem>
            <NDescriptionsItem label="邮箱">{{ authStore.user?.email }}</NDescriptionsItem>
            <NDescriptionsItem label="手机号">{{ authStore.user?.phone }}</NDescriptionsItem>
            <NDescriptionsItem label="信用积分">{{ authStore.user?.creditScore }}</NDescriptionsItem>
          </NDescriptions>
        </NCard>
      </div>

      <div class="space-y-4">
        <NCard title="编辑信息">
          <NForm ref="profileRef" :model="profileModel" :rules="profileRules" label-placement="top">
            <NFormItem path="realName" label="姓名">
              <NInput v-model:value="profileModel.realName" />
            </NFormItem>
            <NFormItem path="email" label="邮箱">
              <NInput v-model:value="profileModel.email" />
            </NFormItem>
            <NFormItem path="phone" label="手机号">
              <NInput v-model:value="profileModel.phone" />
            </NFormItem>
            <NButton type="primary" :loading="savingProfile" @click="handleSaveProfile">保存</NButton>
          </NForm>
        </NCard>

        <NCard title="修改密码">
          <NForm ref="passwordRef" :model="passwordModel" :rules="passwordRules" label-placement="top">
            <NFormItem path="oldPassword" label="当前密码">
              <NInput v-model:value="passwordModel.oldPassword" type="password" show-password-on="click" />
            </NFormItem>
            <NFormItem path="newPassword" label="新密码">
              <NInput v-model:value="passwordModel.newPassword" type="password" show-password-on="click" />
            </NFormItem>
            <NFormItem path="confirmPassword" label="确认新密码">
              <NInput v-model:value="passwordModel.confirmPassword" type="password" show-password-on="click" />
            </NFormItem>
            <NButton type="primary" :loading="savingPassword" @click="handleChangePassword">修改密码</NButton>
          </NForm>
        </NCard>
      </div>
    </div>
  </div>
</template>
