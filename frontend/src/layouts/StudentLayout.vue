<script setup lang="ts">
import { h, type Component } from 'vue'
import { useRouter } from 'vue-router'
import {
  NLayout,
  NLayoutHeader,
  NLayoutContent,
  NInput,
  NIcon,
  NAvatar,
  NDropdown,
  NButton,
} from 'naive-ui'
import {
  SearchOutline,
  CalendarOutline,
  PersonCircleOutline,
  LogOutOutline,
  SunnyOutline,
  MoonOutline,
  HomeOutline,
  HardwareChipOutline,
  FlaskOutline,
} from '@vicons/ionicons5'
import NotificationBell from '@/components/layout/NotificationBell.vue'
import { useAuth } from '@/composables/useAuth'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const { logout } = useAuth()
const appStore = useAppStore()
const authStore = useAuthStore()

const renderIcon = (icon: Component) => () => h(NIcon, null, { default: () => h(icon) })

const navItems = [
  { label: '首页', path: '/dashboard', icon: HomeOutline },
  { label: '找设备', path: '/equipment', icon: HardwareChipOutline },
  { label: '找实验室', path: '/labs', icon: FlaskOutline },
  { label: '我的预约', path: '/my-reservations', icon: CalendarOutline },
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
  <NLayout class="min-h-screen bg-[#F8FAFC]">
    <NLayoutHeader
      bordered
      class="h-16 flex items-center justify-between px-6 sm:px-12 bg-white/70 backdrop-blur-md sticky top-0 z-50 border-b border-gray-100"
    >
      <div class="flex items-center gap-10">
        <div class="flex items-center gap-2 cursor-pointer" @click="navigateTo('/dashboard')">
          <div class="h-8 w-8 rounded-lg bg-gradient-to-tr from-[#4F46E5] to-[#818CF8] shadow-md shadow-indigo-200" />
          <span class="font-extrabold text-xl text-gray-900 tracking-tight hidden sm:block">CampusLab</span>
        </div>

        <nav class="hidden md:flex gap-8 text-sm font-semibold text-gray-500">
          <a
            v-for="item in navItems"
            :key="item.path"
            class="cursor-pointer transition-colors hover:text-gray-900"
            :class="$route.path === item.path ? 'text-[#4F46E5]' : ''"
            @click="navigateTo(item.path)"
          >
            {{ item.label }}
          </a>
        </nav>
      </div>

      <div class="flex items-center gap-5">
        <div class="w-48 lg:w-64 hidden sm:block">
          <NInput round placeholder="搜索设备 (Cmd+K)" clearable>
            <template #prefix>
              <NIcon class="text-gray-400"><SearchOutline /></NIcon>
            </template>
          </NInput>
        </div>

        <div class="flex items-center gap-3 border-l border-gray-200 pl-4">
          <NButton text circle @click="appStore.toggleDark">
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
              class="cursor-pointer hover:ring-2 ring-[#4F46E5]/50 ring-offset-2 transition-all"
            />
          </NDropdown>
        </div>
      </div>
    </NLayoutHeader>

    <NLayoutContent class="max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-8 pb-24 md:pb-8 bg-transparent">
      <RouterView v-slot="{ Component: viewComponent }">
        <transition name="fade-slide" mode="out-in">
          <component :is="viewComponent" />
        </transition>
      </RouterView>
    </NLayoutContent>

    <!-- Mobile Bottom Navigation -->
    <nav class="fixed bottom-0 left-0 right-0 z-50 md:hidden bg-white/90 backdrop-blur-md border-t border-gray-200 safe-area-pb">
      <div class="flex items-center justify-around h-16">
        <button
          v-for="item in navItems"
          :key="item.path"
          class="flex flex-col items-center justify-center gap-1 flex-1 h-full transition-colors"
          :class="$route.path === item.path ? 'text-[#4F46E5]' : 'text-gray-400'"
          @click="navigateTo(item.path)"
        >
          <NIcon :size="22"><component :is="item.icon" /></NIcon>
          <span class="text-xs font-medium">{{ item.label }}</span>
        </button>
      </div>
    </nav>
  </NLayout>
</template>

<style scoped>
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
