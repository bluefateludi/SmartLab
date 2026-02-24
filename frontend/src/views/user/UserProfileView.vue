<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import {
  NForm,
  NFormItem,
  NInput,
  useMessage,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { useAuthStore } from '@/stores/auth'
import { updateProfile, changePassword, uploadAvatar, getUserStats, type UserStats } from '@/api/modules/user'

const authStore = useAuthStore()
const message = useMessage()
const profileRef = ref<FormInst | null>(null)
const passwordRef = ref<FormInst | null>(null)
const savingProfile = ref(false)
const savingPassword = ref(false)
const avatarUploading = ref(false)
const avatarInputRef = ref<HTMLInputElement | null>(null)

const stats = ref<UserStats | null>(null)
const statsLoading = ref(true)

onMounted(async () => {
  try {
    const { data } = await getUserStats()
    stats.value = data.data
  } catch {
    // stats card will show fallback dashes
  } finally {
    statsLoading.value = false
  }
})

const successRate = computed(() => {
  if (!stats.value || stats.value.totalReservations === 0) return 0
  return Math.round(
    ((stats.value.completedReservations + stats.value.approvedReservations) /
      stats.value.totalReservations) *
      100,
  )
})

const creditLevel = computed(() => {
  const score = authStore.user?.creditScore ?? 0
  if (score >= 90) return { label: '优秀', color: '#06d6a0' }
  if (score >= 70) return { label: '良好', color: '#00b4d8' }
  if (score >= 50) return { label: '一般', color: '#ffbe0b' }
  return { label: '较低', color: '#ff006e' }
})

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

async function handleAvatarSelect(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  avatarUploading.value = true
  try {
    const { data } = await uploadAvatar(file)
    if (authStore.user) {
      authStore.setUser({ ...authStore.user, avatar: data.data.url })
    }
    message.success('头像已更新')
  } catch (error) {
    message.error(error instanceof Error ? error.message : '上传失败')
  } finally {
    avatarUploading.value = false
    if (avatarInputRef.value) avatarInputRef.value.value = ''
  }
}
</script>

<template>
  <div class="space-y-6">
    <h1 class="text-4xl font-black uppercase tracking-tight text-nb">个人中心</h1>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- Profile Info Card -->
      <div class="flex flex-col gap-6">
        <div class="bg-surface border-4 border-nb rounded-none nb-shadow-6 p-6">
          <div class="flex items-center gap-4 mb-6">
            <!-- Avatar with thick border -->
            <div
              class="relative w-16 h-16 border-4 border-nb rounded-none nb-shadow-4 cursor-pointer group overflow-hidden focus:outline-none focus:ring-4 focus:ring-[#ff006e]"
              :class="avatarUploading ? 'opacity-50 pointer-events-none' : ''"
              tabindex="0"
              role="button"
              aria-label="上传或更换头像"
              @click="avatarInputRef?.click()"
              @keydown.enter="avatarInputRef?.click()"
              @keydown.space.prevent="avatarInputRef?.click()"
            >
              <img
                v-if="authStore.user?.avatar"
                :src="authStore.user.avatar"
                class="w-full h-full object-cover"
              />
              <div
                v-else
                class="w-full h-full bg-[#8338ec] flex items-center justify-center"
              >
                <span class="text-2xl font-black text-white uppercase">{{ authStore.user?.realName?.charAt(0) ?? 'U' }}</span>
              </div>
              <div class="absolute inset-0 bg-black/50 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                <span class="text-xs font-black text-white uppercase">更换</span>
              </div>
            </div>
            <input
              ref="avatarInputRef"
              type="file"
              accept="image/jpeg,image/png,image/gif,image/webp"
              class="hidden"
              @change="handleAvatarSelect"
            />
            <div>
              <h2 class="text-xl font-black text-nb uppercase">{{ authStore.user?.realName }}</h2>
              <div class="flex items-center gap-2 mt-1">
                <span class="px-2 py-0.5 bg-[#00b4d8] text-white border-2 border-nb rounded-none text-xs font-black uppercase">{{ authStore.user?.role }}</span>
                <span class="text-sm font-mono text-nb-secondary">{{ authStore.user?.department }}</span>
              </div>
            </div>
          </div>

          <!-- Info table -->
          <div class="border-4 border-nb rounded-none overflow-hidden">
            <div class="flex border-b-2 border-nb">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-nb">用户名</div>
              <div class="flex-1 px-4 py-3 font-mono text-nb">{{ authStore.user?.username }}</div>
            </div>
            <div class="flex border-b-2 border-nb">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-nb">邮箱</div>
              <div class="flex-1 px-4 py-3 font-mono text-nb">{{ authStore.user?.email }}</div>
            </div>
            <div class="flex border-b-2 border-nb">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-nb">手机号</div>
              <div class="flex-1 px-4 py-3 font-mono text-nb">{{ authStore.user?.phone }}</div>
            </div>
            <div class="flex">
              <div class="w-28 bg-[#ffbe0b] px-4 py-3 font-black text-black text-sm uppercase border-r-2 border-nb">信用积分</div>
              <div class="flex-1 px-4 py-3 font-black text-2xl text-nb">{{ authStore.user?.creditScore }}</div>
            </div>
          </div>
        </div>

        <!-- Stats Card -->
        <div class="bg-surface border-4 border-nb rounded-none nb-shadow-6 flex-1 flex flex-col">
          <div class="bg-[#06d6a0] border-b-4 border-nb px-6 py-3">
            <h3 class="font-black text-white uppercase tracking-wide">我的统计</h3>
          </div>
          <div v-if="statsLoading" class="p-6 flex-1 flex items-center justify-center font-black text-nb-secondary uppercase">
            加载中...
          </div>
          <div v-else class="px-5 py-4 flex-1 flex flex-col justify-between">
            <!-- Stat Grid -->
            <div class="grid grid-cols-2 gap-3 mb-3">
              <div class="border-4 border-nb px-3 py-2.5 text-center">
                <div class="text-2xl font-black text-nb">{{ stats?.totalReservations ?? '-' }}</div>
                <div class="text-xs font-black uppercase text-nb-secondary mt-0.5">总预约</div>
              </div>
              <div class="border-4 border-nb px-3 py-2.5 text-center">
                <div class="text-2xl font-black text-[#06d6a0]">{{ stats?.completedReservations ?? '-' }}</div>
                <div class="text-xs font-black uppercase text-nb-secondary mt-0.5">已完成</div>
              </div>
              <div class="border-4 border-nb px-3 py-2.5 text-center">
                <div class="text-2xl font-black text-[#ffbe0b]">{{ stats?.pendingReservations ?? '-' }}</div>
                <div class="text-xs font-black uppercase text-nb-secondary mt-0.5">待审核</div>
              </div>
              <div class="border-4 border-nb px-3 py-2.5 text-center">
                <div class="text-2xl font-black text-[#ff006e]">{{ stats?.rejectedReservations ?? '-' }}</div>
                <div class="text-xs font-black uppercase text-nb-secondary mt-0.5">已拒绝</div>
              </div>
            </div>

            <!-- Credit Score Bar -->
            <div class="border-4 border-nb px-3 py-2.5 mb-3">
              <div class="flex items-center justify-between mb-1.5">
                <span class="text-sm font-black uppercase text-nb">信用评级</span>
                <span
                  class="px-2 py-0.5 border-2 border-nb text-xs font-black uppercase text-white"
                  :style="{ backgroundColor: creditLevel.color }"
                >{{ creditLevel.label }}</span>
              </div>
              <div class="w-full h-3 border-2 border-nb bg-gray-100">
                <div
                  class="h-full transition-all duration-500"
                  :style="{
                    width: Math.min(authStore.user?.creditScore ?? 0, 100) + '%',
                    backgroundColor: creditLevel.color,
                  }"
                />
              </div>
              <div class="flex justify-between mt-0.5">
                <span class="text-xs font-mono text-nb-secondary">0</span>
                <span class="text-xs font-black font-mono text-nb">{{ authStore.user?.creditScore ?? 0 }}</span>
                <span class="text-xs font-mono text-nb-secondary">100</span>
              </div>
            </div>

            <!-- Success Rate + Details -->
            <div class="border-4 border-nb overflow-hidden">
              <div class="flex border-b-2 border-nb">
                <div class="w-24 bg-[#00b4d8] px-3 py-2 font-black text-white text-sm uppercase border-r-2 border-nb">通过率</div>
                <div class="flex-1 px-3 py-2 font-black text-nb">{{ successRate }}%</div>
              </div>
              <div class="flex border-b-2 border-nb">
                <div class="w-24 bg-[#06d6a0] px-3 py-2 font-black text-white text-sm uppercase border-r-2 border-nb">已通过</div>
                <div class="flex-1 px-3 py-2 font-black text-nb">{{ stats?.approvedReservations ?? '-' }}</div>
              </div>
              <div class="flex">
                <div class="w-24 bg-[#8338ec] px-3 py-2 font-black text-white text-sm uppercase border-r-2 border-nb">注册天数</div>
                <div class="flex-1 px-3 py-2 font-black text-nb">{{ stats?.registeredDays ?? '-' }} 天</div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="space-y-6">
        <!-- Edit Profile Card -->
        <div class="bg-surface border-4 border-nb rounded-none nb-shadow-6">
          <div class="bg-[#00b4d8] border-b-4 border-nb px-6 py-3">
            <h3 class="font-black text-white uppercase tracking-wide">编辑信息</h3>
          </div>
          <div class="p-6">
            <NForm ref="profileRef" :model="profileModel" :rules="profileRules" label-placement="top">
              <NFormItem path="realName" label="姓名">
                <NInput v-model:value="profileModel.realName" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <NFormItem path="email" label="邮箱">
                <NInput v-model:value="profileModel.email" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <NFormItem path="phone" label="手机号">
                <NInput v-model:value="profileModel.phone" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <button
                type="button"
                class="w-full bg-[#ff006e] text-white border-4 border-nb rounded-none px-6 py-3 font-black uppercase tracking-wide nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
                :disabled="savingProfile"
                @click="handleSaveProfile"
              >
                {{ savingProfile ? '保存中...' : '保存' }}
              </button>
            </NForm>
          </div>
        </div>

        <!-- Change Password Card -->
        <div class="bg-surface border-4 border-nb rounded-none nb-shadow-6">
          <div class="bg-[#8338ec] border-b-4 border-nb px-6 py-3">
            <h3 class="font-black text-white uppercase tracking-wide">修改密码</h3>
          </div>
          <div class="p-6">
            <NForm ref="passwordRef" :model="passwordModel" :rules="passwordRules" label-placement="top">
              <NFormItem path="oldPassword" label="当前密码">
                <NInput v-model:value="passwordModel.oldPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <NFormItem path="newPassword" label="新密码">
                <NInput v-model:value="passwordModel.newPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <NFormItem path="confirmPassword" label="确认新密码">
                <NInput v-model:value="passwordModel.confirmPassword" type="password" show-password-on="click" class="!rounded-none !border-4 !border-nb font-mono" />
              </NFormItem>
              <button
                type="button"
                class="w-full bg-[#8338ec] text-white border-4 border-nb rounded-none px-6 py-3 font-black uppercase tracking-wide nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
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
