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
    return 'bg-white text-black border-4 border-black hover:translate-x-[-2px] hover:translate-y-[-2px] hover:shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
  }
  if (value === 'admin') return `${roleConfig.admin.activeBg} ${roleConfig.admin.activeText} border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]`
  if (value === 'teacher') return `${roleConfig.teacher.activeBg} ${roleConfig.teacher.activeText} border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]`
  if (value === 'student') return `${roleConfig.student.activeBg} ${roleConfig.student.activeText} border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]`
  return 'bg-[#06d6a0] text-black border-4 border-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]'
}
</script>

<template>
  <div class="space-y-6">
    <!-- Section 1: Hero Banner -->
    <div class="bg-[#06d6a0] border-4 border-black rounded-none p-8 relative overflow-hidden shadow-[6px_6px_0px_0px_rgba(0,0,0,1)]">
      <div class="absolute -top-6 -right-6 w-32 h-32 bg-[#ffbe0b] border-4 border-black rounded-none rotate-12" />
      <div class="absolute -bottom-4 -left-4 w-24 h-24 bg-[#ff006e] border-4 border-black rounded-none -rotate-6" />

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
      <div class="bg-[#ffbe0b] border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-black/60">用户总数</p>
            <p class="text-4xl font-black text-black mt-1">{{ totalAll }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-black bg-white flex items-center justify-center">
            <NIcon :component="PeopleOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>

      <div class="bg-[#00b4d8] border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-black/60">教师</p>
            <p class="text-4xl font-black text-black mt-1">{{ totalTeachers }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-black bg-white flex items-center justify-center">
            <NIcon :component="SchoolOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>

      <div class="bg-[#8338ec] border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <div class="flex items-start justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-wide text-white/60">学生</p>
            <p class="text-4xl font-black text-white mt-1">{{ totalStudents }}</p>
          </div>
          <div class="w-12 h-12 rounded-none border-2 border-black bg-white flex items-center justify-center">
            <NIcon :component="PersonOutline" :size="24" class="text-black" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 2: Search + Role Filter -->
    <div class="scroll-reveal bg-white border-4 border-black rounded-none p-6 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
      <div class="flex flex-col sm:flex-row gap-4">
        <!-- Search -->
        <div class="border-4 border-black rounded-none px-4 py-2 flex-1 max-w-md bg-white">
          <NInput
            v-model:value="query.keyword"
            placeholder="搜索用户名、姓名..."
            clearable
            class="!bg-transparent font-mono"
            :bordered="false"
            @keydown.enter="handleSearch"
          >
            <template #prefix>
              <NIcon class="text-black"><SearchOutline /></NIcon>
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
    <div class="text-sm font-mono text-black/70">
      找到 <strong class="text-black font-black">{{ total }}</strong> 名用户
    </div>

    <!-- Section 3: Error State -->
    <NResult v-if="isError" status="error" title="加载失败" description="无法获取用户列表，请稍后重试" />

    <!-- Loading Skeleton -->
    <div v-else-if="loading && !users.length" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="i in 8"
        :key="i"
        class="bg-white border-4 border-black rounded-none p-6 animate-pulse"
      >
        <div class="flex flex-col items-center">
          <div class="w-16 h-16 rounded-none border-4 border-black bg-gray-200 mb-3" />
          <div class="h-5 w-20 bg-gray-200 rounded-none mb-2" />
          <div class="h-4 w-24 bg-gray-200 rounded-none mb-3" />
          <div class="h-6 w-16 bg-gray-200 rounded-none mb-4" />
          <div class="w-full space-y-3">
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded-none" />
              <div class="h-4 flex-1 bg-gray-200 rounded-none" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded-none" />
              <div class="h-4 flex-1 bg-gray-200 rounded-none" />
            </div>
            <div class="flex items-center gap-2">
              <div class="h-4 w-14 bg-gray-200 rounded-none" />
              <div class="h-4 flex-1 bg-gray-200 rounded-none" />
            </div>
            <div class="h-3 w-full bg-gray-200 rounded-none mt-2" />
            <div class="h-10 w-full bg-gray-200 rounded-none mt-2" />
          </div>
        </div>
      </div>
    </div>

    <!-- Section 3: User Card Grid -->
    <div v-else-if="users.length" class="scroll-reveal grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
      <div
        v-for="(user, index) in users"
        :key="user.id"
        class="bg-white border-4 border-black rounded-none p-6 cursor-pointer shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
        @click="goCredit(user.id)"
      >
        <!-- Avatar + Name + Role -->
        <div class="flex flex-col items-center mb-4">
          <!-- Avatar -->
          <div class="relative mb-3">
            <div
              class="w-16 h-16 rounded-none border-4 border-black flex items-center justify-center shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]"
              :class="roleConfig[user.role]?.avatarBg ?? 'bg-gray-400'"
            >
              <span class="text-xl font-black text-white uppercase">{{ getUserInitial(user.realName) }}</span>
            </div>
            <!-- Status dot -->
            <span
              class="absolute bottom-0 right-0 w-4 h-4 rounded-none border-2 border-black"
              :class="user.status === 'active' ? 'bg-[#06d6a0]' : 'bg-gray-400'"
            />
          </div>

          <!-- Name -->
          <p class="text-base font-black text-black truncate max-w-full uppercase">{{ user.realName }}</p>
          <p class="text-sm font-mono text-black/50 truncate max-w-full">@{{ user.username }}</p>

          <!-- Role Tag -->
          <span
            class="mt-2 inline-flex items-center gap-1 px-3 py-1 rounded-none border-2 border-black text-xs font-black uppercase"
            :class="[roleConfig[user.role]?.tagBg ?? 'bg-gray-200', roleConfig[user.role]?.tagText ?? 'text-black']"
          >
            <NIcon :size="12">
              <component :is="user.role === 'admin' ? ShieldCheckmarkOutline : user.role === 'teacher' ? SchoolOutline : PersonOutline" />
            </NIcon>
            {{ roleConfig[user.role]?.label ?? user.role }}
          </span>
        </div>

        <!-- Divider -->
        <div class="border-t-4 border-black mb-4" />

        <!-- Info Rows -->
        <div class="space-y-2.5 text-sm font-mono">
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-black/60 flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><BusinessOutline /></NIcon>
              院系
            </span>
            <span class="text-black truncate flex-1 min-w-0">{{ user.department || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-black/60 flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><MailOutline /></NIcon>
              邮箱
            </span>
            <span class="text-black truncate flex-1 min-w-0">{{ user.email || '-' }}</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-14 text-right text-black/60 flex-shrink-0 font-black uppercase text-xs">
              <NIcon :size="14" class="inline-block align-text-bottom"><StarOutline /></NIcon>
              信用
            </span>
            <span class="font-black text-black ml-auto text-lg">{{ user.creditScore }}</span>
          </div>
        </div>

        <!-- Credit Progress Bar -->
        <div class="mt-3 w-full">
          <div class="h-3 rounded-none w-full border-2 border-black" :class="getCreditBarBg(user.creditScore)">
            <div
              class="h-full rounded-none transition-all duration-500"
              :class="getCreditColor(user.creditScore)"
              :style="{ width: `${Math.min(user.creditScore, 100)}%` }"
            />
          </div>
        </div>

        <!-- Action Button -->
        <button
          class="mt-4 w-full flex items-center justify-center gap-2 px-4 py-2.5 rounded-none border-4 border-black text-sm font-black uppercase transition-all bg-[#ffbe0b] text-black shadow-[4px_4px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px]"
          @click.stop="goCredit(user.id)"
        >
          <NIcon :size="16"><StarOutline /></NIcon>
          信用管理
          <NIcon :size="14" class="ml-auto"><ChevronForwardOutline /></NIcon>
        </button>
      </div>
    </div>

    <!-- Section 4: Empty State -->
    <div v-else class="py-20 flex flex-col items-center">
      <div class="w-20 h-20 rounded-none border-4 border-black bg-[#ffbe0b] flex items-center justify-center mb-4 shadow-[4px_4px_0px_0px_rgba(0,0,0,1)]">
        <NIcon :size="36" class="text-black"><PeopleOutline /></NIcon>
      </div>
      <p class="text-base font-black text-black mb-2 uppercase">暂无用户</p>
      <p class="text-sm font-mono text-black/60">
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
  </div>
</template>
