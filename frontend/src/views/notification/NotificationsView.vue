<script setup lang="ts">
import { reactive, computed } from 'vue'
import { NIcon, NSelect, NSpin, NPagination, NResult } from 'naive-ui'
import {
  NotificationsOutline,
  CalendarOutline,
  CheckmarkDoneOutline,
  HardwareChipOutline,
  CheckmarkCircleOutline,
} from '@vicons/ionicons5'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import {
  getNotifications,
  getUnreadCount,
  markNotificationRead,
  markAllNotificationsRead,
} from '@/api/modules/notification'
import type { Notification } from '@/api/types/notification'
import { getRelativeTime } from '@/utils/date'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import {
  NOTIFICATION_TEXT,
  NOTIFICATION_TYPE_LABELS,
  NOTIFICATION_TYPE_OPTIONS,
  NOTIFICATION_TYPE_COLORS,
  type NotificationType,
} from '@/constants/notification'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { ROLE_ADMIN } from '@/constants/roles'
import { notificationKeys } from '@/api/query-keys'

const router = useRouter()
const authStore = useAuthStore()
const queryClient = useQueryClient()
useScrollAnimation()
const currentUserId = computed(() => authStore.user?.id ?? null)

const NOTIFICATION_TYPE_ICONS: Record<NotificationType, typeof NotificationsOutline> = {
  reservation: CalendarOutline,
  review: CheckmarkDoneOutline,
  system: NotificationsOutline,
  usage: HardwareChipOutline,
}

const query = reactive({
  type: null as NotificationType | null,
  readStatus: null as boolean | null,
  page: 1,
  size: 12,
})

const typeOptions = NOTIFICATION_TYPE_OPTIONS.map((o) => ({
  label: o.label,
  value: o.value as string,
}))

const readStatusOptions = [
  { label: NOTIFICATION_TEXT.filter.unread, value: 'false' },
  { label: NOTIFICATION_TEXT.filter.read, value: 'true' },
]

const queryParams = computed(() => ({
  page: query.page,
  size: query.size,
  type: query.type ?? undefined,
  read: query.readStatus ?? undefined,
}))

const { data: pageData, isLoading: loading, isError } = useQuery({
  queryKey: computed(() => notificationKeys.page(currentUserId.value, queryParams.value)),
  queryFn: () => getNotifications(queryParams.value).then((r) => r.data.data),
  enabled: computed(() => currentUserId.value !== null),
  placeholderData: (prev: unknown) => prev,
})

const { data: unreadResponse } = useQuery({
  queryKey: computed(() => notificationKeys.unreadCount(currentUserId.value)),
  queryFn: () => getUnreadCount(),
  enabled: computed(() => currentUserId.value !== null),
  refetchInterval: 30000,
})

const allNotifications = computed(() => pageData.value?.records ?? [])
const total = computed(() => pageData.value?.total ?? 0)
const unreadCount = computed(() => unreadResponse.value?.data?.data ?? 0)

const filteredNotifications = computed(() => allNotifications.value)

const { mutate: markRead } = useMutation({
  mutationFn: markNotificationRead,
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
  },
})

const { mutate: markAllRead } = useMutation({
  mutationFn: () => markAllNotificationsRead(),
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
  },
})

function handleNotificationClick(item: Notification) {
  if (!item.read) {
    markRead(item.id)
  }
  if (item.reservationId) {
    const basePath = authStore.userRole === ROLE_ADMIN ? '/admin/reviews' : '/my-reservations'
    router.push(`${basePath}/${item.reservationId}`)
  }
}

function handleTypeChange() {
  query.page = 1
}

function handleReadStatusChange(val: string | null) {
  query.readStatus = val === null ? null : val === 'true'
  query.page = 1
}
</script>

<template>
  <div class="space-y-6 font-mono">
    <!-- Hero Banner -->
    <div class="bg-[#8338ec] border-4 border-nb rounded-none p-8 relative overflow-hidden nb-shadow-6">
      <div class="absolute -top-6 -right-6 w-32 h-32 border-4 border-nb bg-[#ff006e] rotate-12"></div>
      <div class="absolute -bottom-4 -left-4 w-24 h-24 border-4 border-nb bg-[#ffbe0b] -rotate-6"></div>

      <div class="relative z-10">
        <div class="flex items-start justify-between">
          <div>
            <h1 class="text-2xl md:text-4xl font-black uppercase tracking-tight text-white">
              {{ NOTIFICATION_TEXT.title }}
            </h1>
            <p class="mt-2 font-mono text-white/70 font-bold">{{ NOTIFICATION_TEXT.subtitle }}</p>
          </div>
          <button
            v-if="unreadCount > 0"
            class="hidden sm:flex items-center gap-2 px-5 py-2.5 rounded-none text-sm font-black uppercase text-black bg-[#ffbe0b] border-4 border-nb nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            @click="markAllRead()"
          >
            <NIcon :size="18"><CheckmarkCircleOutline /></NIcon>
            {{ NOTIFICATION_TEXT.actions.markAllRead }}
          </button>
        </div>

        <!-- Filters -->
        <div class="mt-6 flex flex-wrap gap-3">
          <NSelect
            v-model:value="query.type"
            :options="typeOptions"
            :placeholder="NOTIFICATION_TEXT.filter.allTypes"
            clearable
            class="w-36"
            @update:value="handleTypeChange"
          ></NSelect>
          <NSelect
            :value="query.readStatus === null ? null : String(query.readStatus)"
            :options="readStatusOptions"
            :placeholder="NOTIFICATION_TEXT.filter.allStatus"
            clearable
            class="w-28"
            @update:value="handleReadStatusChange"
          ></NSelect>
        </div>
      </div>
    </div>

    <!-- Stats Bar -->
    <div class="scroll-reveal flex flex-wrap items-center gap-4">
      <div class="flex items-center gap-3 font-mono font-black text-nb border-4 border-nb bg-[#ffbe0b] px-4 py-2 rounded-none nb-shadow-4 inline-flex">
        <span>{{ NOTIFICATION_TEXT.summary.totalPrefix }} <strong class="text-black underline decoration-4">{{ total }}</strong> {{ NOTIFICATION_TEXT.summary.totalSuffix }}</span>
      </div>
      <div v-if="unreadCount > 0" class="flex items-center gap-2 font-mono font-black text-white border-4 border-nb bg-[#ff006e] px-4 py-2 rounded-none nb-shadow-4 inline-flex">
        <span>{{ unreadCount }} 条未读</span>
      </div>
    </div>

    <!-- Error State -->
    <NResult
      v-if="isError"
      status="error"
      :title="NOTIFICATION_TEXT.result.loadFailedTitle"
      :description="NOTIFICATION_TEXT.result.loadFailedDescription"
    ></NResult>

    <!-- Loading Skeleton -->
    <div v-else-if="loading && !allNotifications.length" class="space-y-4">
      <div
        v-for="i in 6"
        :key="i"
        class="bg-surface border-4 border-nb rounded-none p-5 animate-pulse flex items-start gap-4"
      >
        <div class="w-10 h-10 bg-surface-alt rounded-none flex-shrink-0"></div>
        <div class="flex-1">
          <div class="h-5 w-48 bg-surface-alt rounded-none mb-2"></div>
          <div class="h-4 w-full bg-surface-alt rounded-none mb-1"></div>
          <div class="h-3 w-24 bg-surface-alt rounded-none"></div>
        </div>
      </div>
    </div>

    <!-- Notification List -->
    <NSpin v-else :show="loading">
      <div v-if="filteredNotifications.length" class="space-y-3">
        <div
          v-for="(item, index) in filteredNotifications"
          :key="item.id"
          class="bg-surface border-4 border-nb rounded-none p-5 flex items-start gap-4 cursor-pointer transition-all animate-fade-in-up"
          :class="[
            item.read
              ? 'opacity-60 hover:opacity-80'
              : 'nb-shadow-4 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] border-l-[6px] border-l-[#ff006e]',
          ]"
          :style="{ animationDelay: `${(index + 1) * 50}ms` }"
          @click="handleNotificationClick(item)"
        >
          <!-- Type Icon -->
          <div
            class="w-10 h-10 flex-shrink-0 border-2 border-nb flex items-center justify-center rounded-none"
            :class="NOTIFICATION_TYPE_COLORS[item.type].bg"
          >
            <NIcon :size="20" class="text-black">
              <component :is="NOTIFICATION_TYPE_ICONS[item.type]"></component>
            </NIcon>
          </div>

          <!-- Content -->
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-2 mb-1">
              <span
                class="text-base font-black text-nb truncate"
                :class="{ 'font-extrabold': !item.read }"
              >{{ item.title }}</span>
              <span
                class="flex-shrink-0 px-2 py-0.5 text-[11px] font-black uppercase border-2 border-nb rounded-none"
                :class="[NOTIFICATION_TYPE_COLORS[item.type].bg, NOTIFICATION_TYPE_COLORS[item.type].text]"
              >{{ NOTIFICATION_TYPE_LABELS[item.type] }}</span>
              <span
                v-if="!item.read"
                class="flex-shrink-0 w-2.5 h-2.5 bg-[#ff006e] border-2 border-nb rounded-none"
              ></span>
            </div>
            <p class="text-sm text-nb mb-1 line-clamp-2">{{ item.content }}</p>
            <span class="text-xs font-bold text-nb-secondary">{{ getRelativeTime(item.createdAt) }}</span>
          </div>

          <!-- Mark Read Button -->
          <button
            v-if="!item.read"
            class="flex-shrink-0 px-3 py-1.5 text-xs font-black uppercase border-2 border-nb bg-[#06d6a0] text-black rounded-none hover:bg-[#05c090] transition-colors"
            @click.stop="markRead(item.id)"
          >{{ NOTIFICATION_TEXT.actions.markRead }}</button>
        </div>
      </div>

      <!-- Empty State -->
      <div v-else class="py-20 flex flex-col items-center">
        <div class="w-20 h-20 rounded-none bg-[#8338ec] border-4 border-nb flex items-center justify-center mb-4 nb-shadow-4">
          <NIcon :size="36" color="#fff"><NotificationsOutline /></NIcon>
        </div>
        <p class="text-base font-black uppercase text-nb mb-2">{{ NOTIFICATION_TEXT.empty.title }}</p>
        <p class="text-sm font-mono font-bold text-nb-secondary">{{ NOTIFICATION_TEXT.empty.description }}</p>
      </div>
    </NSpin>

    <!-- Pagination -->
    <div v-if="total > query.size" class="flex justify-center">
      <NPagination
        :page="query.page"
        :page-count="Math.ceil(total / query.size)"
        @update:page="(p: number) => { query.page = p }"
      ></NPagination>
    </div>
  </div>
</template>
