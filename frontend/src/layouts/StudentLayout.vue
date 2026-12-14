<script setup lang="ts">
import BrandMark from '@/components/common/BrandMark.vue'
import { h, type Component } from 'vue'
import { useRouter } from 'vue-router'
import {
  NLayoutHeader,
  NIcon,
  NAvatar,
  NDropdown,
  NButton,
} from 'naive-ui'
import {
  CalendarOutline,
  PersonCircleOutline,
  LogOutOutline,
  SunnyOutline,
  MoonOutline,
  HomeOutline,
  HardwareChipOutline,
  FlaskOutline,
  NotificationsOutline,
} from '@vicons/ionicons5'
import NotificationBell from '@/components/layout/NotificationBell.vue'
import SearchBar from '@/components/common/SearchBar.vue'
import { useAuth } from '@/composables/useAuth'
import { useWsNotification } from '@/composables/useWsNotification'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const { logout } = useAuth()
const appStore = useAppStore()
const authStore = useAuthStore()
useWsNotification()

const renderIcon = (icon: Component) => () => h(NIcon, null, { default: () => h(icon) })

const navItems = [
  { label: '首页', path: '/dashboard', icon: HomeOutline },
  { label: '找设备', path: '/equipment', icon: HardwareChipOutline },
  { label: '找实验室', path: '/labs', icon: FlaskOutline },
  { label: '我的预约', path: '/my-reservations', icon: CalendarOutline },
  { label: '消息通知', path: '/notifications', icon: NotificationsOutline },
]

const userOptions = [
  { label: '我的预约', key: 'my-reservations', icon: renderIcon(CalendarOutline) },
  { label: '个人中心', key: 'profile', icon: renderIcon(PersonCircleOutline) },
  { type: 'divider' as const, key: 'd1' },
  { label: '退出登录', key: 'logout', icon: renderIcon(LogOutOutline) },
]

function handleUserAction(key: string) {
  switch (key) {
    case 'my-reservations':
      router.push('/my-reservations')
      break
    case 'profile':
      router.push('/profile')
      break
    case 'logout':
      logout()
      break
  }
}

function navigateTo(path: string) {
  router.push(path)
}
</script>

<template>
  <div class="student-layout-root bg-background font-mono">
    <NLayoutHeader
      bordered
      class="min-h-16 flex items-center justify-between px-3 xl:px-9 bg-surface border-b border-nb sticky top-0 z-50"
    >
      <RouterLink to="/dashboard" class="shrink-0 text-nb">
        <BrandMark />
      </RouterLink>

      <nav class="hidden lg:flex flex-1 justify-center gap-1 xl:gap-3 text-sm font-semibold text-nb">
        <RouterLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="rounded-lg px-3 py-2 whitespace-nowrap hover:bg-surface-alt"
          active-class="bg-surface-alt text-[var(--brand-link)]"
        >
          {{ item.label }}
        </RouterLink>
      </nav>

      <div class="flex items-center gap-1 sm:gap-3 shrink-0">
        <SearchBar />

        <div class="flex items-center gap-1 sm:gap-3 sm:border-l border-nb sm:pl-3">
          <NButton text circle @click="appStore.toggleDark" aria-label="切换主题">
            <template #icon>
              <NIcon size="20">
                <MoonOutline v-if="!appStore.isDark" />
                <SunnyOutline v-else />
              </NIcon>
            </template>
          </NButton>

          <NotificationBell />

          <NDropdown :options="userOptions" placement="bottom-end" trigger="click" @select="handleUserAction">
            <NAvatar
              round
              size="medium"
              :src="authStore.user?.avatar"
              class="cursor-pointer !bg-primary"
            >
              <template v-if="!authStore.user?.avatar">
                {{ authStore.user?.realName?.charAt(0) ?? 'U' }}
              </template>
            </NAvatar>
          </NDropdown>
        </div>
      </div>
    </NLayoutHeader>

    <main class="w-full max-w-[1480px] mx-auto px-4 md:px-6 lg:px-12 py-8 pb-24 lg:pb-8 bg-transparent">
      <RouterView v-slot="{ Component: viewComponent }">
        <transition name="fade-slide" mode="out-in">
          <component :is="viewComponent" />
        </transition>
      </RouterView>
    </main>

    <!-- Mobile Bottom Navigation -->
    <nav class="fixed bottom-0 left-0 right-0 z-50 lg:hidden bg-surface border-t border-nb safe-area-pb">
      <div class="flex items-center justify-around h-16">
        <button
          v-for="item in navItems"
          :key="item.path"
          class="flex flex-col items-center justify-center gap-1 flex-1 h-full font-black uppercase text-xs transition-all"
          :class="$route.path === item.path ? 'text-white bg-primary' : 'text-nb hover:bg-surface-alt'"
          @click="navigateTo(item.path)"
        >
          <NIcon :size="22"><component :is="item.icon" /></NIcon>
          <span class="font-black">{{ item.label }}</span>
        </button>
      </div>
    </nav>
  </div>
</template>

<style scoped>
.student-layout-root {
  min-height: 100vh;
  min-height: 100dvh;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
.safe-area-pb {
  padding-bottom: env(safe-area-inset-bottom, 0);
}
</style>
