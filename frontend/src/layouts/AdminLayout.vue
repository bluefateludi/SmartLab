<script setup lang="ts">
import { ref, h, watch, type Component } from 'vue'
import { useRouter } from 'vue-router'
import { NLayout, NLayoutContent, NIcon, NDrawer, NDrawerContent } from 'naive-ui'
import { useBreakpoints, breakpointsTailwind } from '@vueuse/core'
import {
  GridOutline,
  FlaskOutline,
  HardwareChipOutline,
  CheckmarkDoneOutline,
  PeopleOutline,
  ShieldCheckmarkOutline,
  PulseOutline,
} from '@vicons/ionicons5'
import Sidebar from '@/components/layout/Sidebar.vue'
import Topbar from '@/components/layout/Topbar.vue'

const collapsed = ref(false)
const mobileDrawerOpen = ref(false)
const router = useRouter()

const breakpoints = useBreakpoints(breakpointsTailwind)
const isMobile = breakpoints.smaller('lg')

watch(isMobile, (mobile) => {
  if (mobile) {
    collapsed.value = true
  }
}, { immediate: true })

function handleToggleSidebar() {
  if (isMobile.value) {
    mobileDrawerOpen.value = !mobileDrawerOpen.value
  } else {
    collapsed.value = !collapsed.value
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
]
</script>

<template>
  <NLayout has-sider class="h-screen bg-background font-mono">
    <!-- Desktop Sidebar -->
    <Sidebar
      v-if="!isMobile"
      v-model:collapsed="collapsed"
      :menu-options="menuOptions"
    />

    <!-- Mobile Drawer -->
    <NDrawer v-model:show="mobileDrawerOpen" placement="left" :width="260" :trap-focus="true">
      <NDrawerContent body-content-style="padding: 0;">
        <Sidebar
          :collapsed="false"
          :menu-options="menuOptions"
          @update:collapsed="mobileDrawerOpen = false"
        />
      </NDrawerContent>
    </NDrawer>

    <NLayout class="bg-transparent">
      <Topbar :collapsed="collapsed" @toggle-sidebar="handleToggleSidebar" />
      <NLayoutContent class="p-4 md:p-6 bg-background">
        <RouterView v-slot="{ Component: viewComponent }">
          <transition name="fade-transform" mode="out-in">
            <component :is="viewComponent" />
          </transition>
        </RouterView>
      </NLayoutContent>
    </NLayout>
  </NLayout>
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
</style>
