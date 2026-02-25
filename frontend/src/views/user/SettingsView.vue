<script setup lang="ts">
import { reactive, computed, watch } from 'vue'
import { NSwitch, NSpin, useMessage } from 'naive-ui'
import { useQuery, useMutation, useQueryClient } from '@tanstack/vue-query'
import {
  getNotificationSubscriptions,
  updateNotificationSubscriptions,
} from '@/api/modules/notification'
import type { NotificationSubscription, NotificationEventType } from '@/api/types/notification'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { ROLE_ADMIN } from '@/constants/roles'
import { useScrollAnimation } from '@/composables/useScrollAnimation'
import { notificationKeys } from '@/api/query-keys'

const appStore = useAppStore()
const authStore = useAuthStore()
const message = useMessage()
const queryClient = useQueryClient()

useScrollAnimation()

const currentUserId = computed(() => authStore.user?.id ?? null)
const subscriptionQueryKey = computed(
  () => notificationKeys.subscriptions(currentUserId.value),
)
const isAdmin = computed(() => authStore.userRole === ROLE_ADMIN)

const notificationEventOptions: {
  eventType: NotificationEventType
  title: string
  description: string
}[] = [
  { eventType: 'submit', title: '预约提交', description: '接收新的预约提交通知' },
  { eventType: 'approve', title: '审核通过', description: '接收预约审核通过通知' },
  { eventType: 'reject', title: '审核拒绝', description: '接收预约审核拒绝通知' },
  { eventType: 'modify', title: '审核调整', description: '接收管理员调整预约时间通知' },
  { eventType: 'cancel', title: '预约取消', description: '接收预约取消通知' },
  { eventType: 'check-in', title: '设备签到', description: '接收设备签到通知' },
  { eventType: 'check-out', title: '设备归还', description: '接收设备归还通知' },
  { eventType: 'lock', title: '设备锁定', description: '接收设备锁定通知' },
  { eventType: 'unlock', title: '设备解锁', description: '接收设备解锁通知' },
]

const subscriptionModel = reactive<Record<NotificationEventType, boolean>>({
  submit: true,
  approve: true,
  reject: true,
  modify: true,
  cancel: true,
  'check-in': true,
  'check-out': true,
  lock: true,
  unlock: true,
})

const { data: subscriptionsResponse, isLoading: subscriptionsLoading } = useQuery({
  queryKey: subscriptionQueryKey,
  enabled: computed(() => currentUserId.value !== null),
  queryFn: () => getNotificationSubscriptions().then((r) => r.data.data),
})

watch(
  subscriptionsResponse,
  (subscriptions) => {
    if (!subscriptions?.length) {
      return
    }
    for (const item of subscriptions) {
      if (item.eventType in subscriptionModel) {
        subscriptionModel[item.eventType] = Boolean(item.enabled)
      }
    }
  },
  { immediate: true },
)

function buildSubscriptionsPayload(enabledOverride?: boolean): NotificationSubscription[] {
  return notificationEventOptions.map((item) => ({
    eventType: item.eventType,
    enabled: enabledOverride === undefined ? subscriptionModel[item.eventType] : enabledOverride,
  }))
}

const { mutate: saveSubscriptions } = useMutation({
  mutationFn: (subscriptions: NotificationSubscription[]) =>
    updateNotificationSubscriptions(subscriptions),
  onMutate: async () => {
    await queryClient.cancelQueries({ queryKey: subscriptionQueryKey.value })
    const previousData = queryClient.getQueryData<NotificationSubscription[]>(
      subscriptionQueryKey.value,
    )
    const snapshot = { ...subscriptionModel }
    queryClient.setQueryData(subscriptionQueryKey.value, buildSubscriptionsPayload())
    return { previousData, snapshot }
  },
  onSuccess: () => {
    message.success('通知设置已更新')
  },
  onError: (_error, _variables, context) => {
    if (context?.snapshot) {
      for (const key of Object.keys(context.snapshot) as NotificationEventType[]) {
        subscriptionModel[key] = context.snapshot[key]
      }
    }
    if (context?.previousData) {
      queryClient.setQueryData(subscriptionQueryKey.value, context.previousData)
    }
    message.error('通知设置更新失败，请稍后重试')
  },
  onSettled: () => {
    queryClient.invalidateQueries({ queryKey: subscriptionQueryKey.value })
    queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
  },
})

const systemNotificationEnabled = computed(() =>
  notificationEventOptions.every((item) => subscriptionModel[item.eventType]),
)

function handleAdminSubscriptionChange(eventType: NotificationEventType, enabled: boolean) {
  subscriptionModel[eventType] = enabled
  saveSubscriptions(buildSubscriptionsPayload())
}

function handleSystemNotificationChange(enabled: boolean) {
  for (const item of notificationEventOptions) {
    subscriptionModel[item.eventType] = enabled
  }
  saveSubscriptions(buildSubscriptionsPayload(enabled))
}
</script>

<template>
  <div class="p-4 md:p-6 space-y-6">
    <h1 class="text-4xl font-black uppercase tracking-tight text-nb">偏好设置</h1>

    <!-- Theme Settings -->
    <div class="scroll-reveal bg-surface border-4 border-nb rounded-none nb-shadow-6">
      <div class="bg-[#8338ec] border-b-4 border-nb px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">主题设置</h3>
      </div>
      <div class="p-6">
        <div class="flex items-center justify-between py-3">
          <div>
            <div class="font-black text-nb">深色模式</div>
            <div class="text-sm font-mono text-nb-secondary">切换应用的深色/浅色主题</div>
          </div>
          <NSwitch :value="appStore.isDark" aria-label="深色模式开关" @update:value="appStore.toggleDark()" />
        </div>
      </div>
    </div>

    <!-- Notification Settings -->
    <div class="scroll-reveal bg-surface border-4 border-nb rounded-none nb-shadow-6">
      <div class="bg-[#00b4d8] border-b-4 border-nb px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">通知设置</h3>
      </div>
      <NSpin :show="subscriptionsLoading">
        <div class="p-6">
          <template v-if="isAdmin">
            <div
              v-for="item in notificationEventOptions"
              :key="item.eventType"
              class="flex items-center justify-between py-3 border-b-2 border-nb last:border-b-0"
            >
              <div>
                <div class="font-black text-nb">{{ item.title }}</div>
                <div class="text-sm font-mono text-nb-secondary">{{ item.description }}</div>
              </div>
              <NSwitch
                :value="subscriptionModel[item.eventType]"
                :aria-label="item.title + '通知开关'"
                :disabled="subscriptionsLoading"
                @update:value="(enabled: boolean) => handleAdminSubscriptionChange(item.eventType, enabled)"
              />
            </div>
          </template>
          <div v-else class="flex items-center justify-between py-3">
            <div>
              <div class="font-black text-nb">系统通知</div>
              <div class="text-sm font-mono text-nb-secondary">接收站内系统消息通知</div>
            </div>
            <NSwitch
              :value="systemNotificationEnabled"
              aria-label="系统通知总开关"
              :disabled="subscriptionsLoading"
              @update:value="handleSystemNotificationChange"
            />
          </div>
        </div>
      </NSpin>
    </div>

    <!-- Display Settings -->
    <div class="scroll-reveal bg-surface border-4 border-nb rounded-none nb-shadow-6">
      <div class="bg-[#ff006e] border-b-4 border-nb px-6 py-3">
        <h3 class="font-black text-white uppercase tracking-wide">显示设置</h3>
      </div>
      <div class="p-6">
        <div class="flex items-center justify-between py-3">
          <div>
            <div class="font-black text-nb">侧边栏默认折叠</div>
            <div class="text-sm font-mono text-nb-secondary">启用后侧边栏将默认处于折叠状态</div>
          </div>
          <NSwitch :value="appStore.sidebarCollapsed" aria-label="侧边栏默认折叠开关" @update:value="appStore.setSidebarCollapsed" />
        </div>
      </div>
    </div>
  </div>
</template>
