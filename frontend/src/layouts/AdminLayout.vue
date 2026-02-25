<script setup lang="ts">
import { computed, ref, h, watch, type Component } from 'vue'
import { NIcon, NDrawer, NDrawerContent } from 'naive-ui'
import { useBreakpoints, breakpointsTailwind } from '@vueuse/core'
import {
  GridOutline,
  FlaskOutline,
  HardwareChipOutline,
  CheckmarkDoneOutline,
  PeopleOutline,
  ShieldCheckmarkOutline,
  PulseOutline,
  NotificationsOutline,
  PersonAddOutline,
} from '@vicons/ionicons5'
import Sidebar from '@/components/layout/Sidebar.vue'
import Topbar from '@/components/layout/Topbar.vue'
import { useOverlayScrollLock } from '@/composables/useOverlayScrollLock'
import { useSseNotification } from '@/composables/useSseNotification'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
useSseNotification()
const collapsed = computed({
  get: () => appStore.sidebarCollapsed,
  set: (value: boolean) => appStore.setSidebarCollapsed(value),
})
const mobileDrawerOpen = ref(false)

const breakpoints = useBreakpoints(breakpointsTailwind)
const isMobile = breakpoints.smaller('lg')
const overlayScrollLock = useOverlayScrollLock('admin-layout-mobile-drawer')

watch(mobileDrawerOpen, (open) => {
  if (open) {
    overlayScrollLock.lock()
    return
  }
  overlayScrollLock.unlock()
}, { immediate: true })

watch(isMobile, (mobile) => {
  if (mobile) {
    // Force collapse on mobile without persisting -- preserve desktop preference in localStorage
    appStore.sidebarCollapsed = true
  } else {
    // Restore persisted desktop preference
    try {
      const stored = localStorage.getItem('sidebar-collapsed')
      appStore.sidebarCollapsed = stored === 'true'
    } catch {
      appStore.sidebarCollapsed = false
    }
  }
}, { immediate: true })

function handleToggleSidebar() {
  if (isMobile.value) {
    mobileDrawerOpen.value = !mobileDrawerOpen.value
  } else {
    appStore.toggleSidebar()
  }
}

function renderIcon(icon: Component) {
  return () => h(NIcon, null, { default: () => h(icon) })
}

const menuOptions = [
  { label: '管理面板', key: '/admin/dashboard', icon: renderIcon(GridOutline) },
  { label: '实验室管理', key: '/admin/labs', icon: renderIcon(FlaskOutline) },
  { label: '设备管理', key: '/admin/equipment', icon: renderIcon(HardwareChipOutline) },
  { label: '预约审核', key: '/admin/reviews', icon: renderIcon(CheckmarkDoneOutline) },
  { label: '预约规则', key: '/admin/rules', icon: renderIcon(ShieldCheckmarkOutline) },
  { label: '设备状态', key: '/admin/usage', icon: renderIcon(PulseOutline) },
  { label: '用户管理', key: '/admin/users', icon: renderIcon(PeopleOutline) },
  { label: '用户审核', key: '/admin/user-reviews', icon: renderIcon(PersonAddOutline) },
  { label: '消息通知', key: '/admin/notifications', icon: renderIcon(NotificationsOutline) },
]
</script>

<template>
  <div class="admin-layout-root bg-background font-mono">
    <!-- Desktop Sidebar -->
    <Sidebar
      v-if="!isMobile"
      v-model:collapsed="collapsed"
      :menu-options="menuOptions"
    />

    <!-- Mobile Drawer -->
    <NDrawer
      v-model:show="mobileDrawerOpen"
      placement="left"
      :width="260"
      :trap-focus="true"
      :block-scroll="false"
    >
      <NDrawerContent body-content-style="padding: 0;">
        <Sidebar
          :collapsed="false"
          :menu-options="menuOptions"
          @update:collapsed="mobileDrawerOpen = false"
        />
      </NDrawerContent>
    </NDrawer>

    <div class="admin-layout-main bg-transparent">
      <Topbar :collapsed="collapsed" @toggle-sidebar="handleToggleSidebar" />
      <div class="admin-layout-content n-layout-scroll-container p-4 md:p-6 bg-background">
        <RouterView v-slot="{ Component: viewComponent }">
          <transition name="fade-transform" mode="out-in">
            <component :is="viewComponent" />
          </transition>
        </RouterView>
      </div>
    </div>
  </div>
</template>

<style scoped>
.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.25s ease;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-10px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(10px);
}

.admin-layout-root {
  display: flex;
  width: 100%;
  height: 100vh;
  height: 100dvh;
  overflow: hidden;
}

.admin-layout-main {
  display: flex;
  flex: 1 1 auto;
  flex-direction: column;
  min-width: 0;
  height: 100%;
  overflow: hidden;
}

.admin-layout-content {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
  scrollbar-gutter: stable both-edges;
}
</style>
