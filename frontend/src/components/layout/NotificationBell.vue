<script setup lang="ts">
import { ref } from 'vue'
import { NPopover, NBadge, NIcon, NButton, NList, NListItem, NThing } from 'naive-ui'
import { NotificationsOutline } from '@vicons/ionicons5'

const unreadCount = ref(0)

interface Notification {
  id: number
  title: string
  content: string
  time: string
}

const notifications = ref<Notification[]>([])

function markAllRead() {
  unreadCount.value = 0
}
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
    <div class="bg-white rounded-2xl shadow-lg shadow-green-100/40 border border-green-100 overflow-hidden">
      <div class="p-4 border-b border-green-100 flex justify-between items-center bg-[#FAFDF7]">
        <span class="font-semibold text-gray-800">消息通知</span>
        <NButton text type="primary" size="small" @click="markAllRead">
          全部已读
        </NButton>
      </div>
      <NList v-if="notifications.length" hoverable clickable class="max-h-80 overflow-y-auto">
        <NListItem v-for="item in notifications" :key="item.id">
          <NThing :title="item.title">
            <template #description>
              <span class="text-xs text-gray-400">{{ item.time }}</span>
            </template>
            <span class="text-sm text-gray-600">{{ item.content }}</span>
          </NThing>
        </NListItem>
      </NList>
      <div v-else class="py-8 text-center text-sm text-gray-400">
        暂无新消息
      </div>
      <div class="p-3 text-center border-t border-green-100 cursor-pointer hover:bg-green-50 transition-colors">
        <span class="text-sm font-medium text-green-700">查看全部通知</span>
      </div>
    </div>
  </NPopover>
</template>
