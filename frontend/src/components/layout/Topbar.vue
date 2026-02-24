<script setup lang="ts">
import { h, type Component } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import {
  NLayoutHeader,
  NBreadcrumb,
  NBreadcrumbItem,
  NButton,
  NIcon,
  NDropdown,
  NAvatar,
} from 'naive-ui'
import {
  MenuOutline,
  PersonCircleOutline,
  LogOutOutline,
  SettingsOutline,
  SunnyOutline,
  MoonOutline,
} from '@vicons/ionicons5'
import NotificationBell from './NotificationBell.vue'
import { useAuth } from '@/composables/useAuth'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'

defineProps<{ collapsed: boolean }>()
const emit = defineEmits<{ 'toggle-sidebar': [] }>()

const route = useRoute()
const router = useRouter()
const { logout } = useAuth()
const appStore = useAppStore()
const authStore = useAuthStore()

const renderIcon = (icon: Component) => () => h(NIcon, null, { default: () => h(icon) })

const breadcrumbs = computed(() => {
  return route.matched
    .filter((r) => r.meta.title)
    .map((r) => ({ title: r.meta.title as string, path: r.path }))
})

const userOptions = [
  { label: '个人资料', key: 'profile', icon: renderIcon(PersonCircleOutline) },
  { label: '偏好设置', key: 'settings', icon: renderIcon(SettingsOutline) },
  { type: 'divider' as const, key: 'd1' },
  { label: '退出登录', key: 'logout', icon: renderIcon(LogOutOutline) },
]

function handleUserAction(key: string) {
  switch (key) {
    case 'profile':
      router.push(`${route.path.startsWith('/admin') ? '/admin' : ''}/profile`)
      break
    case 'settings':
      router.push(`${route.path.startsWith('/admin') ? '/admin' : ''}/settings`)
      break
    case 'logout':
      logout()
      break
  }
}
</script>

<template>
  <NLayoutHeader
    bordered
    class="h-16 flex items-center justify-between px-4 md:px-6 bg-surface border-b-4 border-nb sticky top-0 z-10 font-mono"
  >
    <div class="flex items-center gap-4">
      <NButton text @click="emit('toggle-sidebar')">
        <template #icon>
          <NIcon size="24" class="transition-transform duration-300" :class="collapsed ? 'rotate-180' : ''">
            <MenuOutline />
          </NIcon>
        </template>
      </NButton>

      <NBreadcrumb>
        <NBreadcrumbItem v-for="(item, index) in breadcrumbs" :key="item.path">
          <span :class="index === breadcrumbs.length - 1 ? 'font-black uppercase text-nb' : 'font-bold uppercase'">
            {{ item.title }}
          </span>
        </NBreadcrumbItem>
      </NBreadcrumb>
    </div>

    <div class="flex items-center gap-3 md:gap-4">
      <NButton
        text
        circle
        @click="appStore.toggleDark"
        class="border-2 border-nb rounded-none nb-shadow-2 hover:shadow-none hover:translate-x-[2px] hover:translate-y-[2px] transition-all"
      >
        <template #icon>
          <NIcon size="20">
            <MoonOutline v-if="!appStore.isDark" />
            <SunnyOutline v-else />
          </NIcon>
        </template>
      </NButton>

      <NotificationBell />

      <NDropdown :options="userOptions" placement="bottom-end" trigger="click" @select="handleUserAction">
        <div class="flex items-center gap-2 cursor-pointer px-3 py-1.5 border-2 md:border-4 border-nb bg-[#06d6a0] rounded-none nb-shadow-3 hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all">
          <NAvatar :round="false" size="small" :src="authStore.user?.avatar">
            <template v-if="!authStore.user?.avatar">
              {{ authStore.user?.realName?.charAt(0) ?? 'U' }}
            </template>
          </NAvatar>
          <span class="text-sm font-black text-black uppercase hidden sm:block">
            {{ authStore.user?.realName ?? '用户' }}
          </span>
        </div>
      </NDropdown>
    </div>
  </NLayoutHeader>
</template>
