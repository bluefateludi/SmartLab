<script setup lang="ts">
import { h, type Component } from 'vue'
import { useRouter } from 'vue-router'
import {
  NLayout,
  NLayoutHeader,
  NLayoutContent,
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
} from '@vicons/ionicons5'
import NotificationBell from '@/components/layout/NotificationBell.vue'
import SearchBar from '@/components/common/SearchBar.vue'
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
  <NLayout class="min-h-screen bg-[#f5f5f5] font-mono">
    <NLayoutHeader
      bordered
      class="h-16 flex items-center justify-between px-4 md:px-12 bg-white border-b-4 border-black sticky top-0 z-50"
    >
      <div class="flex items-center gap-6 md:gap-10">
        <div class="flex items-center gap-2 cursor-pointer" @click="navigateTo('/dashboard')">
          <div class="h-8 w-8 rounded-none bg-[#ff006e] border-2 md:border-4 border-black shadow-[3px_3px_0px_0px_rgba(0,0,0,1)]" />
          <span class="font-black text-xl uppercase text-black tracking-tight hidden sm:block">CampusLab</span>
        </div>

        <nav class="hidden md:flex gap-6 text-sm font-black uppercase text-black">
          <a
            v-for="item in navItems"
            :key="item.path"
            class="cursor-pointer px-3 py-1 border-2 border-transparent transition-all hover:border-black hover:bg-[#ffbe0b] hover:shadow-[2px_2px_0px_0px_rgba(0,0,0,1)] hover:translate-x-[-1px] hover:translate-y-[-1px]"
            :class="$route.path === item.path ? 'border-black bg-[#00b4d8] text-white shadow-[2px_2px_0px_0px_rgba(0,0,0,1)]' : ''"
            @click="navigateTo(item.path)"
          >
            {{ item.label }}
          </a>
        </nav>
      </div>

      <div class="flex items-center gap-3 md:gap-5">
        <SearchBar />

        <div class="flex items-center gap-2 md:gap-3 border-l-4 border-black pl-3 md:pl-4">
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
              :round="false"
              size="medium"
              class="cursor-pointer border-2 md:border-4 border-black shadow-[3px_3px_0px_0px_rgba(0,0,0,1)] hover:shadow-none hover:translate-x-[3px] hover:translate-y-[3px] transition-all"
            />
          </NDropdown>
        </div>
      </div>
    </NLayoutHeader>

    <NLayoutContent class="max-w-7xl mx-auto w-full px-4 md:px-6 lg:px-8 py-8 pb-24 md:pb-8 bg-transparent">
      <RouterView v-slot="{ Component: viewComponent }">
        <transition name="fade-slide" mode="out-in">
          <component :is="viewComponent" />
        </transition>
      </RouterView>
    </NLayoutContent>

    <!-- Mobile Bottom Navigation -->
    <nav class="fixed bottom-0 left-0 right-0 z-50 md:hidden bg-white border-t-4 border-black safe-area-pb">
      <div class="flex items-center justify-around h-16">
        <button
          v-for="item in navItems"
          :key="item.path"
          class="flex flex-col items-center justify-center gap-1 flex-1 h-full font-black uppercase text-xs transition-all"
          :class="$route.path === item.path ? 'text-white bg-[#ff006e]' : 'text-black hover:bg-[#ffbe0b]'"
          @click="navigateTo(item.path)"
        >
          <NIcon :size="22"><component :is="item.icon" /></NIcon>
          <span class="font-black">{{ item.label }}</span>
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
