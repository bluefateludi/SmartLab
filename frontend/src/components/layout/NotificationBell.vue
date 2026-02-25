<script setup lang="ts">
import { computed } from 'vue'
import { NPopover, NBadge, NIcon, NButton, NList, NListItem, NThing } from 'naive-ui'
import {
  NotificationsOutline,
  CalendarOutline,
  CheckmarkDoneOutline,
  HardwareChipOutline,
} from '@vicons/ionicons5'
import { RouterLink } from 'vue-router'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import {
  getNotifications,
  getUnreadCount,
  markNotificationRead,
  markAllNotificationsRead,
} from '@/api/modules/notification'
import type { Notification } from '@/api/types/notification'
import { getRelativeTime } from '@/utils/date'
import { useAuthStore } from '@/stores/auth'
import { ROLE_ADMIN } from '@/constants/roles'
import { NOTIFICATION_TEXT, type NotificationType } from '@/constants/notification'
import { useRouter } from 'vue-router'
import { notificationKeys } from '@/api/query-keys'

const router = useRouter()
const authStore = useAuthStore()
const queryClient = useQueryClient()
const currentUserId = computed(() => authStore.user?.id ?? null)

const NOTIFICATION_TYPE_ICONS: Record<NotificationType, typeof NotificationsOutline> = {
  reservation: CalendarOutline,
  review: CheckmarkDoneOutline,
  system: NotificationsOutline,
  usage: HardwareChipOutline,
}

const NOTIFICATION_TYPE_BG: Record<NotificationType, string> = {
  reservation: 'bg-[#00b4d8]',
  review: 'bg-[#06d6a0]',
  system: 'bg-[#8338ec]',
  usage: 'bg-[#ffbe0b]',
}

const { data: unreadResponse } = useQuery({
  queryKey: computed(() => notificationKeys.unreadCount(currentUserId.value)),
  queryFn: () => getUnreadCount(),
  enabled: computed(() => currentUserId.value !== null),
  refetchInterval: 60000,
})

const { data: notifResponse } = useQuery({
  queryKey: computed(() => notificationKeys.list(currentUserId.value)),
  queryFn: () => getNotifications({ page: 1, size: 10 }),
  enabled: computed(() => currentUserId.value !== null),
  refetchInterval: 60000,
})

const unreadCount = computed(() => unreadResponse.value?.data?.data ?? 0)
const notifications = computed(() => notifResponse.value?.data?.data?.records ?? [])

const { mutate: markAllRead } = useMutation({
  mutationFn: () => markAllNotificationsRead(),
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
  },
})

const { mutate: markRead } = useMutation({
  mutationFn: markNotificationRead,
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
  },
})

const notificationsPath = computed(() =>
  authStore.userRole === ROLE_ADMIN ? '/admin/notifications' : '/notifications',
)

function handleNotificationClick(item: Notification) {
  if (!item.read) {
    markRead(item.id)
  }
  if (item.reservationId) {
    const basePath = authStore.userRole === ROLE_ADMIN ? '/admin/reviews' : '/my-reservations'
    router.push(`${basePath}/${item.reservationId}`)
  }
}
</script>

<template>
  <NPopover trigger="click" placement="bottom-end" :width="360" raw>
    <template #trigger>
      <NBadge :value="unreadCount" :max="99">
        <NButton circle text aria-label="查看系统通知" class="border-2 border-nb rounded-none nb-shadow-2 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all">
          <template #icon>
            <NIcon size="22"><NotificationsOutline /></NIcon>
          </template>
        </NButton>
      </NBadge>
    </template>
    <div class="bg-surface rounded-none border-4 border-nb nb-shadow-6 overflow-hidden font-mono">
      <div class="p-4 border-b-4 border-nb flex justify-between items-center bg-[#ffbe0b]">
        <span class="font-black text-black uppercase">{{ NOTIFICATION_TEXT.bell.title }}</span>
        <NButton text type="primary" size="small" @click="markAllRead()" class="font-bold">
          {{ NOTIFICATION_TEXT.bell.markAllRead }}
        </NButton>
      </div>
      <NList v-if="notifications.length" hoverable clickable class="max-h-80 overflow-y-auto">
        <NListItem
          v-for="item in notifications"
          :key="item.id"
          class="!py-3 !px-4 transition-colors"
          :class="item.read ? 'opacity-50' : 'bg-[#ff006e]/5 !border-l-4 !border-l-[#ff006e]'"
          @click="handleNotificationClick(item)"
        >
          <template #prefix>
            <div
              class="w-8 h-8 flex-shrink-0 border-2 border-nb flex items-center justify-center rounded-none"
              :class="NOTIFICATION_TYPE_BG[item.type]"
            >
              <NIcon :size="16" class="text-black">
                <component :is="NOTIFICATION_TYPE_ICONS[item.type]"></component>
              </NIcon>
            </div>
          </template>
          <NThing>
            <template #header>
              <span class="text-sm" :class="item.read ? 'font-bold text-nb' : 'font-black text-black'">
                {{ item.title }}
              </span>
            </template>
            <template #description>
              <span class="text-xs font-bold text-nb-secondary">{{ getRelativeTime(item.createdAt) }}</span>
            </template>
            <span class="text-xs text-nb line-clamp-2">{{ item.content }}</span>
          </NThing>
          <template v-if="!item.read" #suffix>
            <span class="w-2.5 h-2.5 bg-[#ff006e] border border-nb rounded-none block flex-shrink-0"></span>
          </template>
        </NListItem>
      </NList>
      <div v-else class="py-8 text-center text-sm font-bold text-nb uppercase">
        {{ NOTIFICATION_TEXT.bell.empty }}
      </div>
      <div class="p-3 text-center border-t-4 border-nb bg-surface-alt">
        <RouterLink
          :to="notificationsPath"
          class="text-xs font-black text-[#ff006e] uppercase hover:underline decoration-2"
        >{{ NOTIFICATION_TEXT.bell.viewAll }}</RouterLink>
      </div>
    </div>
  </NPopover>
</template>
