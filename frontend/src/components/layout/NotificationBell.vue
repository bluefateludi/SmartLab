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
    <div class="bg-white rounded-none border-4 border-black shadow-[6px_6px_0px_0px_rgba(0,0,0,1)] overflow-hidden font-mono">
      <div class="p-4 border-b-4 border-black flex justify-between items-center bg-[#ffbe0b]">
        <span class="font-black text-black uppercase">消息通知</span>
        <NButton text type="primary" size="small" @click="markAllRead" class="font-bold">
          全部已读
        </NButton>
      </div>
      <NList v-if="notifications.length" hoverable clickable class="max-h-80 overflow-y-auto">
        <NListItem v-for="item in notifications" :key="item.id">
          <NThing :title="item.title">
            <template #description>
              <span class="text-xs font-bold text-black">{{ item.time }}</span>
            </template>
            <span class="text-sm text-black">{{ item.content }}</span>
          </NThing>
        </NListItem>
      </NList>
      <div v-else class="py-8 text-center text-sm font-bold text-black uppercase">
        暂无新消息
      </div>
      <div class="p-3 text-center border-t-4 border-black bg-[#00b4d8]">
        <span class="text-sm font-black text-black uppercase">查看全部通知</span>
      </div>
    </div>
  </NPopover>
</template>
