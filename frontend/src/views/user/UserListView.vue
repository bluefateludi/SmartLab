<script setup lang="ts">
import { reactive, computed } from 'vue'
import { useQuery } from '@tanstack/vue-query'
import { NInput, NIcon, NPagination, NResult } from 'naive-ui'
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
import { getUserList } from '@/api/modules/user'
import type { UserInfo } from '@/api/types/user'
import type { UserRole } from '@/constants/roles'
import { refDebounced } from '@vueuse/core'
import { useScrollAnimation } from '@/composables/useScrollAnimation'

const router = useRouter()
useScrollAnimation()

// -- Role config --
const roleConfig: Record<UserRole, { label: string; avatarGradient: string; tagBg: string; tagText: string; activeBg: string; activeText: string }> = {
  admin: {
    label: '管理员',
    avatarGradient: 'from-violet-400 to-purple-600',
    tagBg: 'bg-violet-50',
    tagText: 'text-violet-700',
    activeBg: 'bg-violet-500',
    activeText: 'text-white',
  },
  teacher: {
    label: '教师',
    avatarGradient: 'from-blue-400 to-cyan-600',
    tagBg: 'bg-blue-50',
    tagText: 'text-blue-700',
    activeBg: 'bg-blue-500',
    activeText: 'text-white',
  },
  student: {
    label: '学生',
    avatarGradient: 'from-emerald-400 to-green-600',
    tagBg: 'bg-emerald-50',
    tagText: 'text-emerald-700',
    activeBg: 'bg-emerald-500',
    activeText: 'text-white',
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

const users = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)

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

// -- Helpers --
function getUserInitial(name: string): string {
  return name ? name.charAt(0) : '?'
}

function getCreditColor(score: number): string {
  if (score >= 80) return 'bg-emerald-500'
  if (score >= 60) return 'bg-amber-500'
  return 'bg-rose-500'
}

function getCreditBarBg(score: number): string {
  if (score >= 80) return 'bg-emerald-100'
  if (score >= 60) return 'bg-amber-100'
  return 'bg-rose-100'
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
    return 'bg-white/70 text-gray-600 hover:bg-gray-50 border border-gray-100'
  }
  if (value === 'admin') return `${roleConfig.admin.activeBg} ${roleConfig.admin.activeText} shadow-md shadow-violet-200`
  if (value === 'teacher') return `${roleConfig.teacher.activeBg} ${roleConfig.teacher.activeText} shadow-md shadow-blue-200`
  if (value === 'student') return `${roleConfig.student.activeBg} ${roleConfig.student.activeText} shadow-md shadow-emerald-200`
  return 'bg-emerald-500 text-white shadow-md shadow-emerald-200'
}
</script>

<template>
  <div class="space-y-6">
    <!-- Section 1: Hero Banner -->
    <div class="bg-gradient-to-r from-green-400 to-emerald-600 rounded-3xl p-8 relative overflow-hidden animate-fade-in-up">
      <div class="absolute -top-10 -right-10 w-40 h-40 bg-white/10 rounded-full" />
      <div class="absolute -bottom-8 -left-8 w-32 h-32 bg-white/10 rounded-full" />
      <div class="absolute top-1/2 right-1/4 w-20 h-20 bg-white/5 rounded-full" />

      <div class="relative z-10">
        <h1 class="text-3xl font-bold tracking-tight text-white">
          用户管理
        </h1>
        <p class="mt-2 text-white/70">
          共 {{ totalAll }} 名注册用户
        </p>
      </div>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-3 gap-5">
      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-1">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">用户总数</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalAll }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-emerald-50 flex items-center justify-center">
            <NIcon :component="PeopleOutline" :size="24" class="text-emerald-500" />
          </div>
        </div>
      </div>

      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-2">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">教师</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalTeachers }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center">
            <NIcon :component="SchoolOutline" :size="24" class="text-blue-500" />
          </div>
        </div>
      </div>

      <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-3">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm text-gray-500">学生</p>
            <p class="text-3xl font-bold text-gray-900 mt-1 animate-count-up">{{ totalStudents }}</p>
          </div>
          <div class="w-12 h-12 rounded-2xl bg-purple-50 flex items-center justify-center">
            <NIcon :component="PersonOutline" :size="24" class="text-purple-500" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 2: Search + Role Filter -->
    <div class="bg-white/70 backdrop-blur-xl border border-gray-100 shadow-sm rounded-3xl p-6 animate-fade-in-up stagger-4">
      <div class="flex flex-col sm:flex-row gap-4">
        <!-- Search -->
        <div class="bg-white/60 backdrop-blur-xl border border-gray-100 rounded-2xl px-4 py-2 flex-1 max-w-md">
          <NInput
            v-model:value="query.keyword"
            placeholder="搜索用户名、姓名..."
            clearable
            class="!bg-transparent"
            :bordered="false"
            @keydown.enter="handleSearch"
          >
            <template #prefix>
              <NIcon class="text-gray-400"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>

        <!-- Role Capsule Buttons -->
        <div class="flex items-center gap-2 flex-wrap">
          <button
            v-for="filter in roleFilters"
            :key="String(filter.value)"
            class="px-4 py-2 rounded-2xl text-sm font-medium transition-all duration-200 flex items-center gap-1.5"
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
    <div class="text-sm text-gray-500 animate-fade-in-up stagger-5">
      找到 <strong class="text-gray-900">{{ total }}</strong> 名用户
    </div>

    <!-- Section 3: Error State -->
    <NResult v-if="isError" status="error" title="加载失败" description="无法获取用户列表，请稍后重试" />

    <!-- Loading Skeleton -->
    <div v-else-if="loading && !users.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="i in 8"
        :key="i"
        class="bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl p-6 animate-pulse"
      >
        <div class="flex flex-col items-center">
          <div class="w-16 h-16 rounded-full bg-gray-200 mb-3" />
          <div class="h-5 w-20 bg-gray-200 rounded mb-2" />
          <div class="h-4 w-24 bg-gray-200 rounded mb-3" />
          <div class="h-6 w-16 bg-gray-200 rounded-full mb-4" />
          <div class="w-full space-y-3">
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded" />
              <div class="h-4 flex-1 bg-gray-200 rounded" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded" />
              <div class="h-4 flex-1 bg-gray-200 rounded" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded" />
              <div class="h-4 flex-1 bg-gray-200 rounded" />
            </div>
            <div class="h-2 w-full bg-gray-200 rounded-full mt-2" />
            <div class="h-10 w-full bg-gray-200 rounded-xl mt-2" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 3: User Card Grid -->
    <div v-else-if="users.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="(user, index) in users"
        :key="user.id"
        class="bg-white/70 backdrop-blur-xl border border-gray-100 rounded-3xl p-6 cursor-pointer card-hover-lift hover-glow-green btn-press animate-fade-in-up"
        :style="{ animationDelay: `${(index + 1) * 50}ms` }"
        @click="goCredit(user.id)"
      >
        <!-- Avatar + Name + Role -->
        <div class="flex flex-col items-center mb-4">
          <!-- Avatar -->
          <div class="relative mb-3">
            <div
              class="w-16 h-16 rounded-full bg-gradient-to-br flex items-center justify-center shadow-md"
              :class="roleConfig[user.role]?.avatarGradient ?? 'from-gray-400 to-gray-600'"
            >
              <span class="text-xl font-bold text-white">{{ getUserInitial(user.realName) }}</span>
            </div>
            <!-- Status dot -->
            <span
              class="absolute bottom-0 right-0 w-4 h-4 rounded-full border-2 border-white"
              :class="user.status === 'active' ? 'bg-emerald-400' : 'bg-gray-400'"
            />
          </div>

          <!-- Name -->
          <p class="text-base font-semibold text-gray-900 truncate max-w-full">{{ user.realName }}</p>
          <p class="text-sm text-gray-400 truncate max-w-full">@{{ user.username }}</p>

          <!-- Role Tag -->
          <span
            class="mt-2 inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-medium"
            :class="[roleConfig[user.role]?.tagBg ?? 'bg-gray-50', roleConfig[user.role]?.tagText ?? 'text-gray-700']"
          >
            <NIcon :size="12">
              <component :is="user.role === 'admin' ? ShieldCheckmarkOutline : user.role === 'teacher' ? SchoolOutline : PersonOutline" />
            </NIcon>
            {{ roleConfig[user.role]?.label ?? user.role }}
          </span>
        </div>

        <!-- Divider -->
        <div class="border-t border-gray-100 mb-4" />

        <!-- Info Rows -->
        <div class="space-y-2.5 text-sm">
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-gray-400 flex-shrink-0">
              <NIcon :size="14" class="inline-block align-text-bottom"><BusinessOutline /></NIcon>
              院系
            </span>
            <span class="text-gray-700 truncate flex-1 min-w-0">{{ user.department || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-gray-400 flex-shrink-0">
              <NIcon :size="14" class="inline-block align-text-bottom"><MailOutline /></NIcon>
              邮箱
            </span>
            <span class="text-gray-700 truncate flex-1 min-w-0">{{ user.email || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-gray-400 flex-shrink-0">
              <NIcon :size="14" class="inline-block align-text-bottom"><StarOutline /></NIcon>
              信用
            </span>
            <span class="font-semibold text-gray-900 ml-auto">{{ user.creditScore }}</span>
          </div>
        </div>

        <!-- Credit Progress Bar -->
        <div class="mt-3 w-full">
          <div class="h-2 rounded-full w-full" :class="getCreditBarBg(user.creditScore)">
            <div
              class="h-2 rounded-full transition-all duration-500"
              :class="getCreditColor(user.creditScore)"
              :style="{ width: `${Math.min(user.creditScore, 100)}%` }"
            />
          </div>
        </div>

        <!-- Action Button -->
        <button
          class="mt-4 w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl text-sm font-medium transition-all duration-200 bg-emerald-50 text-emerald-700 hover:bg-emerald-100"
          @click.stop="goCredit(user.id)"
        >
          <NIcon :size="16"><StarOutline /></NIcon>
          信用管理
          <NIcon :size="14" class="ml-auto"><ChevronForwardOutline /></NIcon>
        </button>
      </div>
    </div>

    <!-- Section 4: Empty State -->
    <div v-else class="py-20 flex flex-col items-center animate-fade-in-scale">
      <div class="w-20 h-20 rounded-3xl bg-green-50 flex items-center justify-center mb-4">
        <NIcon :size="36" color="#22C55E"><PeopleOutline /></NIcon>
      </div>
      <p class="text-base font-medium text-gray-900 mb-2">暂无用户</p>
      <p class="text-sm text-gray-400">
        {{ hasActiveFilters ? '没有找到符合条件的用户，试试其他筛选条件' : '系统中还没有注册用户' }}
      </p>
    </div>

    <!-- Section 5: Pagination -->
    <div v-if="total > query.size" class="flex justify-center scroll-reveal">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p) => { query.page = p }"
      />
    </div>
  </div>
</template>
