<script setup lang="ts">
import { reactive, computed, ref } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import { NInput, NIcon, NPagination, NResult, NModal, NForm, NFormItem, useMessage, type FormInst, type FormRules } from 'naive-ui'
import {
  SearchOutline,
  PeopleOutline,
  SchoolOutline,
  PersonOutline,
  ShieldCheckmarkOutline,
  MailOutline,
  BusinessOutline,
  StarOutline,
  ChevronForwardOutline,
} from '@vicons/ionicons5'
import { useRouter } from 'vue-router'
import { getUserList, resetUserPassword } from '@/api/modules/user'
import type { UserInfo } from '@/api/types/user'
import type { UserRole } from '@/constants/roles'
import { refDebounced } from '@vueuse/core'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const router = useRouter()
const message = useMessage()
useScrollAnimation()

// -- Role config --
const roleConfig: Record<UserRole, { label: string; avatarBg: string; tagBg: string; tagText: string; activeBg: string; activeText: string }> = {
  admin: {
    label: '管理员',
    avatarBg: 'bg-[#8338ec]',
    tagBg: 'bg-[#8338ec]',
    tagText: 'text-white',
    activeBg: 'bg-[#8338ec]',
    activeText: 'text-white',
  },
  teacher: {
    label: '教师',
    avatarBg: 'bg-[#00b4d8]',
    tagBg: 'bg-[#00b4d8]',
    tagText: 'text-white',
    activeBg: 'bg-[#00b4d8]',
    activeText: 'text-white',
  },
  student: {
    label: '学生',
    avatarBg: 'bg-[#06d6a0]',
    tagBg: 'bg-[#06d6a0]',
    tagText: 'text-black',
    activeBg: 'bg-[#06d6a0]',
    activeText: 'text-black',
  },
}

const roleFilters: { value: string | null; label: string; icon: typeof PeopleOutline }[] = [
  { value: null, label: '全部', icon: PeopleOutline },
  { value: 'admin', label: '管理员', icon: ShieldCheckmarkOutline },
  { value: 'teacher', label: '教师', icon: SchoolOutline },
  { value: 'student', label: '学生', icon: PersonOutline },
]

// -- Query state --
const query = reactive({
  keyword: '',
  role: null as string | null,
  page: 1,
  size: 12,
})

const keywordRef = computed(() => query.keyword)
const debouncedKeyword = refDebounced(keywordRef, 300)

const queryParams = computed(() => ({
  keyword: debouncedKeyword.value || undefined,
  role: query.role ?? undefined,
  page: query.page,
  size: query.size,
}))

// -- Main data query --
const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: ['users', 'list', queryParams],
  queryFn: () => getUserList(queryParams.value).then(r => r.data.data),
  placeholderData: (prev: unknown) => prev,
})

const users = computed(() => (pageData.value?.records ?? []).filter(user => user.status !== 'pending'))
const total = computed(() => pageData.value?.total ?? 0)
const visibleUserCount = computed(() => users.value.length)

// -- Stat queries (lightweight, size=1 just for totals) --
const { data: allData } = useQuery({
  queryKey: ['users', 'stats', 'all'],
  queryFn: () => getUserList({ page: 1, size: 1 }).then(r => r.data.data),
})
const { data: teacherData } = useQuery({
  queryKey: ['users', 'stats', 'teacher'],
  queryFn: () => getUserList({ page: 1, size: 1, role: 'teacher' }).then(r => r.data.data),
})
const { data: studentData } = useQuery({
  queryKey: ['users', 'stats', 'student'],
  queryFn: () => getUserList({ page: 1, size: 1, role: 'student' }).then(r => r.data.data),
})

const totalAll = computed(() => allData.value?.total ?? 0)
const totalTeachers = computed(() => teacherData.value?.total ?? 0)
const totalStudents = computed(() => studentData.value?.total ?? 0)

const hasActiveFilters = computed(() => query.role !== null || debouncedKeyword.value)

const resetPasswordFormRef = ref<FormInst | null>(null)
const showResetPasswordModal = ref(false)
const resettingPassword = ref(false)
const generatedTemporaryPassword = ref('')
const generatedTemporaryPasswordActive = ref(false)
const resetPasswordModel = reactive({
  userId: null as number | null,
  username: '',
  realName: '',
  newPassword: '',
  confirmPassword: '',
})

const resetPasswordRules: FormRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_rule, value: string) =>
        value === resetPasswordModel.newPassword ? true : new Error('两次密码不一致'),
      trigger: 'blur',
    },
  ],
}

function resetResetPasswordModel() {
  resetPasswordModel.userId = null
  resetPasswordModel.username = ''
  resetPasswordModel.realName = ''
  resetPasswordModel.newPassword = ''
  resetPasswordModel.confirmPassword = ''
  generatedTemporaryPassword.value = ''
  generatedTemporaryPasswordActive.value = false
}

function openResetPassword(user: UserInfo) {
  resetPasswordModel.userId = user.id
  resetPasswordModel.username = user.username
  resetPasswordModel.realName = user.realName
  resetPasswordModel.newPassword = ''
  resetPasswordModel.confirmPassword = ''
  generatedTemporaryPassword.value = ''
  generatedTemporaryPasswordActive.value = false
  showResetPasswordModal.value = true
}

function closeResetPasswordModal() {
  showResetPasswordModal.value = false
  resetResetPasswordModel()
}

function generateTemporaryPasswordValue(length = 12): string {
  const characters = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789'
  const randomValues = new Uint32Array(length)

  if (typeof crypto !== 'undefined' && typeof crypto.getRandomValues === 'function') {
    crypto.getRandomValues(randomValues)
  } else {
    for (let index = 0; index < length; index += 1) {
      randomValues[index] = Math.floor(Math.random() * Number.MAX_SAFE_INTEGER)
    }
  }

  return Array.from(randomValues, (value) => characters[value % characters.length]).join('')
}

function applyGeneratedTemporaryPassword(password: string) {
  resetPasswordModel.newPassword = password
  resetPasswordModel.confirmPassword = password
  generatedTemporaryPassword.value = password
  generatedTemporaryPasswordActive.value = true
}

function isGeneratedTemporaryPassword(): boolean {
  return generatedTemporaryPasswordActive.value
    && generatedTemporaryPassword.value.length > 0
    && resetPasswordModel.newPassword === generatedTemporaryPassword.value
    && resetPasswordModel.confirmPassword === generatedTemporaryPassword.value
}

function handleGenerateTemporaryPassword() {
  applyGeneratedTemporaryPassword(generateTemporaryPasswordValue())
  message.success('已生成临时密码')
}

async function copyPasswordToClipboard(password: string): Promise<boolean> {
  if (typeof navigator === 'undefined' || !navigator.clipboard?.writeText) {
    return false
  }

  try {
    await navigator.clipboard.writeText(password)
    return true
  } catch {
    return false
  }
}

// -- Helpers --
function getUserInitial(name: string): string {
  return name ? name.charAt(0) : '?'
}

function getCreditColor(score: number): string {
  if (score >= 80) return 'bg-[#06d6a0]'
  if (score >= 60) return 'bg-[#ffbe0b]'
  return 'bg-[#ff006e]'
}

function getCreditBarBg(score: number): string {
  if (score >= 80) return 'bg-[#06d6a0]/20'
  if (score >= 60) return 'bg-[#ffbe0b]/20'
  return 'bg-[#ff006e]/20'
}

function handleRoleFilter(value: string | null) {
  query.role = value
  query.page = 1
}

function handleSearch() {
  query.page = 1
}

function goCredit(id: number) {
  router.push(`/admin/users/${id}/credit`)
}

function getFilterButtonClass(value: string | null): string {
  if (query.role !== value) {
    return 'bg-surface text-nb border-4 border-nb hover:translate-x-[-2px] hover:translate-y-[-2px] hover:shadow-[4px_4px_0px_0px_var(--nb-shadow)]'
  }
  if (value === 'admin') return `${roleConfig.admin.activeBg} ${roleConfig.admin.activeText} border-4 border-nb nb-shadow-4`
  if (value === 'teacher') return `${roleConfig.teacher.activeBg} ${roleConfig.teacher.activeText} border-4 border-nb nb-shadow-4`
  if (value === 'student') return `${roleConfig.student.activeBg} ${roleConfig.student.activeText} border-4 border-nb nb-shadow-4`
  return 'bg-[#06d6a0] text-black border-4 border-nb nb-shadow-4'
}

async function handleResetPassword() {
  try {
    await resetPasswordFormRef.value?.validate()
  } catch {
    return
  }

  if (resetPasswordModel.userId == null) {
    return
  }

  const passwordToCopy = resetPasswordModel.newPassword
  const temporary = isGeneratedTemporaryPassword()

  resettingPassword.value = true
  try {
    await resetUserPassword(resetPasswordModel.userId, {
      newPassword: passwordToCopy,
      temporary,
    })

    const copied = await copyPasswordToClipboard(passwordToCopy)
    if (copied) {
      message.success(temporary ? '临时密码已重置并复制到剪贴板' : '新密码已重置并复制到剪贴板')
      closeResetPasswordModal()
      return
    }

    message.error(temporary
      ? '临时密码已重置，但自动复制失败，请先手动复制当前密码'
      : '新密码已重置，但自动复制失败，请先手动复制当前密码')
  } catch (error) {
    message.error(error instanceof Error ? error.message : '重置密码失败')
  } finally {
    resettingPassword.value = false
  }
}
</script>

<template>
  <div class="space-y-6">
    <!-- Section 1: Hero Banner -->
    <div class="bg-[#06d6a0] border-4 border-nb rounded-none p-8 relative overflow-hidden nb-shadow-6">
      <div class="absolute -top-6 -right-6 w-32 h-32 bg-[#ffbe0b] border-4 border-nb rounded-none rotate-12" />
      <div class="absolute -bottom-4 -left-4 w-24 h-24 bg-[#ff006e] border-4 border-nb rounded-none -rotate-6" />

      <div class="relative z-10">
        <h1 class="text-4xl font-black uppercase tracking-tight text-black">
          用户管理
        </h1>
        <p class="mt-2 font-mono text-black/70 text-lg">
          共 {{ totalAll }} 名注册用户
        </p>
      </div>
    </div>

    <!-- Stat Cards -->
    <div class="scroll-reveal grid grid-cols-1 sm:grid-cols-3 gap-5">
      <div class="bg-[#ffbe0b] border-4 border-nb rounded-none p-6 nb-shadow-4">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-black/60">用户总数</p>
            <p class="text-4xl font-black text-black mt-1">{{ totalAll }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-nb bg-surface flex items-center justify-center">
            <NIcon :component="PeopleOutline" :size="24" class="text-nb" />
          </div>
        </div>
      </div>

      <div class="bg-[#00b4d8] border-4 border-nb rounded-none p-6 nb-shadow-4">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-black/60">教师</p>
            <p class="text-4xl font-black text-black mt-1">{{ totalTeachers }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-nb bg-surface flex items-center justify-center">
            <NIcon :component="SchoolOutline" :size="24" class="text-nb" />
          </div>
        </div>
      </div>

      <div class="bg-[#8338ec] border-4 border-nb rounded-none p-6 nb-shadow-4">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-white/60">学生</p>
            <p class="text-4xl font-black text-white mt-1">{{ totalStudents }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-nb bg-surface flex items-center justify-center">
            <NIcon :component="PersonOutline" :size="24" class="text-nb" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 2: Search + Role Filter -->
    <div class="scroll-reveal bg-surface border-4 border-nb rounded-none p-6 nb-shadow-4">
      <div class="flex flex-col sm:flex-row gap-4">
        <!-- Search -->
        <div class="border-4 border-nb rounded-none px-4 py-2 flex-1 max-w-md bg-surface">
          <NInput
            v-model:value="query.keyword"
            placeholder="搜索用户名、姓名..."
            clearable
            class="!bg-transparent font-mono"
            :bordered="false"
            @keydown.enter="handleSearch"
          >
            <template #prefix>
              <NIcon class="text-nb"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>

        <!-- Role Capsule Buttons -->
        <div class="flex items-center gap-2 flex-wrap">
          <button
            v-for="filter in roleFilters"
            :key="String(filter.value)"
            class="px-4 py-2 rounded-none text-sm font-black uppercase transition-all duration-200 flex items-center gap-1.5"
            :class="getFilterButtonClass(filter.value)"
            @click="handleRoleFilter(filter.value)"
          >
            <NIcon :size="16"><component :is="filter.icon" /></NIcon>
            {{ filter.label }}
          </button>
        </div>
      </div>
    </div>

    <!-- Results count -->
    <div class="text-sm font-mono text-nb-secondary">
      找到 <strong class="text-nb font-black">{{ visibleUserCount }}</strong> 名用户
    </div>

    <!-- Section 3: Error State -->
    <NResult v-if="isError" status="error" title="加载失败" description="无法获取用户列表，请稍后重试" />

    <!-- Loading Skeleton -->
    <div v-else-if="loading && !users.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="i in 8"
        :key="i"
        class="bg-surface border-4 border-nb rounded-none p-6 animate-pulse"
      >
        <div class="flex flex-col items-center">
          <div class="w-16 h-16 rounded-none border-4 border-nb bg-surface-alt mb-3" />
          <div class="h-5 w-20 bg-surface-alt rounded-none mb-2" />
          <div class="h-4 w-24 bg-surface-alt rounded-none mb-3" />
          <div class="h-6 w-16 bg-surface-alt rounded-none mb-4" />
          <div class="w-full space-y-3">
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-surface-alt rounded-none" />
              <div class="h-4 flex-1 bg-surface-alt rounded-none" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-surface-alt rounded-none" />
              <div class="h-4 flex-1 bg-surface-alt rounded-none" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-surface-alt rounded-none" />
              <div class="h-4 flex-1 bg-surface-alt rounded-none" />
            </div>
            <div class="h-3 w-full bg-surface-alt rounded-none mt-2" />
            <div class="h-10 w-full bg-surface-alt rounded-none mt-2" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 3: User Card Grid -->
    <div v-else-if="users.length" class="scroll-reveal grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5 pr-[3px] pb-[3px]">
      <div
        v-for="user in users"
        :key="user.id"
        data-e2e="hover-card"
        class="bg-surface border-4 border-nb rounded-none p-6 cursor-pointer nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
        @click="goCredit(user.id)"
      >
        <!-- Avatar + Name + Role -->
        <div class="flex flex-col items-center mb-4">
          <!-- Avatar -->
          <div class="relative mb-3">
            <div
              class="w-16 h-16 rounded-none border-4 border-nb flex items-center justify-center nb-shadow-3 overflow-hidden"
              :class="user.avatar ? '' : (roleConfig[user.role]?.avatarBg ?? 'bg-gray-400')"
            >
              <img v-if="user.avatar" :src="user.avatar" class="w-full h-full object-cover" />
              <span v-else class="text-xl font-black text-white uppercase">{{ getUserInitial(user.realName) }}</span>
            </div>
            <!-- Status dot -->
            <span
              class="absolute bottom-0 right-0 w-4 h-4 rounded-none border-2 border-nb"
              :class="user.status === 'active' ? 'bg-[#06d6a0]' : 'bg-gray-400'"
            />
          </div>

          <!-- Name -->
          <p class="text-base font-black text-nb truncate max-w-full uppercase">{{ user.realName }}</p>
          <p class="text-sm font-mono text-nb-secondary truncate max-w-full">@{{ user.username }}</p>

          <!-- Role Tag -->
          <span
            class="mt-2 inline-flex items-center gap-1 px-3 py-1 rounded-none border-2 border-nb text-xs font-black uppercase"
            :class="[roleConfig[user.role]?.tagBg ?? 'bg-surface-alt', roleConfig[user.role]?.tagText ?? 'text-nb']"
          >
            <NIcon :size="12">
              <component :is="user.role === 'admin' ? ShieldCheckmarkOutline : user.role === 'teacher' ? SchoolOutline : PersonOutline" />
            </NIcon>
            {{ roleConfig[user.role]?.label ?? user.role }}
          </span>
        </div>

        <!-- Divider -->
        <div class="border-t-4 border-nb mb-4" />

        <!-- Info Rows -->
        <div class="space-y-2.5 text-sm font-mono">
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-nb-secondary flex-shrink-0 font-black uppercase text-xs">账号</span>
            <span class="text-nb truncate flex-1 min-w-0">{{ user.username || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-nb-secondary flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><BusinessOutline /></NIcon>
              院系
            </span>
            <span class="text-nb truncate flex-1 min-w-0">{{ user.department || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-nb-secondary flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><MailOutline /></NIcon>
              邮箱
            </span>
            <span class="text-nb truncate flex-1 min-w-0">{{ user.email || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-nb-secondary flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><StarOutline /></NIcon>
              信用
            </span>
            <span class="font-black text-nb ml-auto text-lg">{{ user.creditScore }}</span>
          </div>
        </div>

        <!-- Credit Progress Bar -->
        <div class="mt-3 w-full">
          <div class="h-3 rounded-none w-full border-2 border-nb" :class="getCreditBarBg(user.creditScore)">
            <div
              class="h-full rounded-none transition-all duration-500"
              :class="getCreditColor(user.creditScore)"
              :style="{ width: `${Math.min(user.creditScore, 100)}%` }"
            />
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="mt-4 grid grid-cols-1 gap-3">
          <button
            class="w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-none border-4 border-nb text-sm font-black uppercase transition-all bg-[#ffbe0b] text-black nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]"
            @click.stop="goCredit(user.id)"
          >
            <NIcon :size="16"><StarOutline /></NIcon>
            信用管理
            <NIcon :size="14" class="ml-auto"><ChevronForwardOutline /></NIcon>
          </button>
          <button
            class="w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-none border-4 border-nb text-sm font-black uppercase transition-all bg-[#00b4d8] text-white nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]"
            @click.stop="openResetPassword(user)"
          >
            重置密码
            <NIcon :size="14" class="ml-auto"><ChevronForwardOutline /></NIcon>
          </button>
        </div>
      </div>
    </div>

    <!-- Section 4: Empty State -->
    <div v-else class="py-20 flex flex-col items-center">
      <div class="w-20 h-20 rounded-none border-4 border-nb bg-[#ffbe0b] flex items-center justify-center mb-4 nb-shadow-4">
        <NIcon :size="36" class="text-black"><PeopleOutline /></NIcon>
      </div>
      <p class="text-base font-black text-nb mb-2 uppercase">暂无用户</p>
      <p class="text-sm font-mono text-nb-secondary">
        {{ hasActiveFilters ? '没有找到符合条件的用户，试试其他筛选条件' : '系统中还没有注册用户' }}
      </p>
    </div>

    <!-- Section 5: Pagination -->
    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p) => { query.page = p }"
      />
    </div>

    <NModal v-model:show="showResetPasswordModal" :auto-focus="false" transform-origin="center" class="max-w-md">
      <div class="bg-surface border-4 border-nb rounded-none nb-shadow-8">
        <div class="bg-[#00b4d8] border-b-4 border-nb px-6 py-3">
          <h3 class="font-black text-white uppercase tracking-wide">重置用户密码</h3>
        </div>
        <div class="p-6 space-y-4">
          <div class="border-4 border-nb bg-surface-alt p-3 font-mono text-sm">
            <p><span class="font-black">用户：</span>{{ resetPasswordModel.realName || '-' }}</p>
            <p><span class="font-black">账号：</span>{{ resetPasswordModel.username || '-' }}</p>
          </div>
          <NForm ref="resetPasswordFormRef" :model="resetPasswordModel" :rules="resetPasswordRules" label-placement="top">
            <div class="flex items-center justify-between gap-3 mb-3">
              <p class="text-xs font-mono text-nb-secondary">可手动设置密码，或一键生成临时密码。</p>
              <button
                type="button"
                class="bg-[#ffbe0b] text-black border-4 border-nb rounded-none px-4 py-2 font-black uppercase text-xs nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="handleGenerateTemporaryPassword"
              >
                生成临时密码
              </button>
            </div>
            <p v-if="isGeneratedTemporaryPassword()" class="mb-3 border-2 border-nb bg-[#06d6a0]/20 px-3 py-2 text-xs font-mono text-nb">
              当前输入为系统生成的临时密码，重置成功后会自动复制到剪贴板。
            </p>
            <NFormItem path="newPassword" label="新密码">
              <NInput v-model:value="resetPasswordModel.newPassword" type="password" show-password-on="click" placeholder="请输入至少 6 位的新密码" />
            </NFormItem>
            <NFormItem path="confirmPassword" label="确认新密码">
              <NInput v-model:value="resetPasswordModel.confirmPassword" type="password" show-password-on="click" placeholder="请再次输入新密码" />
            </NFormItem>
            <div class="flex gap-3 justify-end">
              <button
                type="button"
                class="bg-surface text-nb border-4 border-nb rounded-none px-5 py-2 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
                @click="closeResetPasswordModal"
              >
                取消
              </button>
              <button
                type="button"
                class="bg-[#00b4d8] text-white border-4 border-nb rounded-none px-5 py-2 font-black uppercase text-sm nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all disabled:opacity-50"
                :disabled="resettingPassword"
                @click="handleResetPassword"
              >
                {{ resettingPassword ? '重置中...' : '确认重置' }}
              </button>
            </div>
          </NForm>
        </div>
      </div>
    </NModal>
  </div>
</template>
