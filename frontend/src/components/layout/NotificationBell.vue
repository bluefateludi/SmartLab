<script setup lang="ts">
import { computed } from 'vue'
import { NPopover, NBadge, NIcon, NButton, NList, NListItem, NThing } from 'naive-ui'
import { NotificationsOutline } from '@vicons/ionicons5'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import { getNotifications, getUnreadCount, markAllNotificationsRead } from '@/api/modules/notification'
import { getRelativeTime } from '@/utils/date'

const queryClient = useQueryClient()

const { data: unreadResponse } = useQuery({
  queryKey: ['notifications', 'unreadCount'],
  queryFn: () => getUnreadCount(),
  refetchInterval: 30000,
})

const { data: notifResponse } = useQuery({
  queryKey: ['notifications', 'list'],
  queryFn: () => getNotifications({ page: 1, size: 10 }),
})

const unreadCount = computed(() => unreadResponse.value?.data?.data ?? 0)
const notifications = computed(() => notifResponse.value?.data?.data?.records ?? [])

const { mutate: markAllRead } = useMutation({
  mutationFn: () => markAllNotificationsRead(),
  onSuccess: () => {
    queryClient.invalidateQueries({ queryKey: ['notifications'] })
  },
})
</script>

<template>
  <NPopover trigger="click" placement="bottom-end" :width="320" raw>
    <template #trigger>
      <NBadge :value="unreadCount" :max="99">
        <NButton circle text aria-label="查看系统通知">
          <template #icon>
            <NIcon size="22"><NotificationsOutline /></NIcon>
          </template>
        </NButton>
      </NBadge>
    </template>
    <div class="bg-surface rounded-none border-4 border-nb nb-shadow-6 overflow-hidden font-mono">
      <div class="p-4 border-b-4 border-nb flex justify-between items-center bg-[#ffbe0b]">
        <span class="font-black text-black uppercase">消息通知</span>
        <NButton text type="primary" size="small" @click="markAllRead()" class="font-bold">
          全部已读
        </NButton>
      </div>
      <NList v-if="notifications.length" hoverable clickable class="max-h-80 overflow-y-auto">
        <NListItem v-for="item in notifications" :key="item.id">
          <NThing :title="item.title">
            <template #description>
              <span class="text-xs font-bold text-nb">{{ getRelativeTime(item.createdAt) }}</span>
            </template>
            <span class="text-sm text-nb">{{ item.content }}</span>
          </NThing>
        </NListItem>
      </NList>
      <div v-else class="py-8 text-center text-sm font-bold text-nb uppercase">
        暂无新消息
      </div>
      <div class="p-3 text-center border-t-4 border-nb bg-surface-alt">
        <span class="text-xs text-nb-muted">全部通知</span>
      </div>
    </div>
  </NPopover>
</template>
