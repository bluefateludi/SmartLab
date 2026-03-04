<script setup lang="ts">
import { computed } from 'vue'
import { NIcon, NAvatar } from 'naive-ui'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export interface SidebarMenuItem {
  label: string
  key: string
  icon?: () => any
  group?: string
  color?: string
}

const props = defineProps<{
  collapsed: boolean
  menuOptions: SidebarMenuItem[]
}>()

const emit = defineEmits<{
  'update:collapsed': [value: boolean]
}>()

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// Group definitions with colors
const groups = [
  { key: 'overview', label: '总览', color: '#ff006e', items: ['/admin/dashboard'] },
  { key: 'resource', label: '资源管理', color: '#ffbe0b', items: ['/admin/labs', '/admin/equipment'] },
  { key: 'reservation', label: '预约管理', color: '#06d6a0', items: ['/admin/reviews', '/admin/rules', '/admin/usage'] },
  { key: 'user', label: '用户管理', color: '#00b4d8', items: ['/admin/users', '/admin/user-reviews'] },
  { key: 'system', label: '系统', color: '#8338ec', items: ['/admin/notifications'] },
]

const groupedMenu = computed(() =>
  groups.map((g) => ({
    ...g,
    options: props.menuOptions.filter((m) => g.items.includes(m.key)),
  })).filter((g) => g.options.length > 0)
)

function isActive(key: string) {
  return route.path === key || route.path.startsWith(key + '/')
}

function navigate(key: string) {
  router.push(key)
}

function toggleCollapse() {
  emit('update:collapsed', !props.collapsed)
}
</script>

<template>
  <aside
    class="sidebar-root h-full flex flex-col border-r-4 border-nb bg-surface font-mono transition-all duration-300 overflow-hidden"
    :style="{ width: collapsed ? '64px' : '240px' }"
  >
    <!-- Header -->
    <div class="h-14 flex items-center shrink-0 border-b-4 border-nb bg-[#ffbe0b] px-3 gap-2 overflow-hidden">
      <div class="h-8 w-8 shrink-0 bg-[#ff006e] border-2 border-nb nb-shadow-2 flex items-center justify-center">
        <span class="text-white font-black text-sm">L</span>
      </div>
      <span
        v-if="!collapsed"
        class="font-black text-base text-black uppercase whitespace-nowrap tracking-tight"
      >LabAdmin</span>
    </div>

    <!-- Menu -->
    <nav class="flex-1 overflow-y-auto overflow-x-hidden py-2 sidebar-scroll">
      <div v-for="group in groupedMenu" :key="group.key" class="mb-1">
        <div
          v-if="!collapsed"
          class="px-4 pt-2 pb-1 text-[15px] font-black uppercase tracking-widest"
          :style="{ color: group.color }"
        >{{ group.label }}</div>
        <div v-else class="mx-auto my-1 w-6 border-t-2 border-nb opacity-20" />

        <button
          v-for="item in group.options"
          :key="item.key"
          class="sidebar-item group relative flex items-center w-full text-left transition-all duration-150"
          :class="[
            collapsed ? 'justify-center px-0 py-2.5 mx-auto' : 'px-3 py-2 gap-2.5',
            isActive(item.key)
              ? 'bg-surface-alt font-black text-nb'
              : 'text-nb-secondary hover:text-nb hover:bg-surface-alt/50'
          ]"
          :aria-label="item.label"
          :title="collapsed ? item.label : undefined"
          @click="navigate(item.key)"
        >
          <!-- Active accent bar -->
          <div
            v-if="isActive(item.key)"
            class="absolute left-0 top-1 bottom-1 w-[3px]"
            :style="{ backgroundColor: group.color }"
          />
          <NIcon :size="collapsed ? 28 : 24" class="shrink-0">
            <component :is="item.icon" />
          </NIcon>
          <span
            v-if="!collapsed"
            class="text-base truncate"
          >{{ item.label }}</span>
        </button>
      </div>
    </nav>

    <!-- Bottom: user + collapse toggle -->
    <div class="shrink-0 border-t-4 border-nb">
      <!-- User info (expanded) -->
      <div v-if="!collapsed && authStore.user" class="flex items-center gap-2 px-3 py-2.5 overflow-hidden">
        <NAvatar :round="false" :size="28" class="shrink-0 border-2 border-nb">
          {{ authStore.user.realName?.charAt(0) ?? 'U' }}
        </NAvatar>
        <div class="min-w-0">
          <div class="text-base font-black text-nb truncate">{{ authStore.user.realName ?? '用户' }}</div>
          <div class="text-[15px] text-nb-muted uppercase">管理员</div>
        </div>
      </div>
      <!-- Collapse toggle -->
      <button
        class="collapse-toggle w-full flex items-center justify-center py-2 text-nb-secondary hover:text-nb hover:bg-surface-alt transition-colors"
        :aria-label="collapsed ? '展开侧边栏' : '收起侧边栏'"
        @click="toggleCollapse"
      >
        <svg
          xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24"
          fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="square"
          class="transition-transform duration-300"
          :class="collapsed ? 'rotate-180' : ''"
        >
          <polyline points="15 18 9 12 15 6" />
        </svg>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.sidebar-root {
  flex-shrink: 0;
}
.sidebar-scroll {
  scrollbar-width: thin;
  scrollbar-color: var(--nb-text-muted) transparent;
}
.sidebar-scroll::-webkit-scrollbar {
  width: 3px;
}
.sidebar-scroll::-webkit-scrollbar-thumb {
  background: var(--nb-text-muted);
}
.sidebar-item {
  border: none;
  background: none;
  cursor: pointer;
  outline: none;
}
.sidebar-item:focus-visible {
  outline: 3px solid var(--nb-text, #1a1a2e);
  outline-offset: -3px;
}
.collapse-toggle {
  outline: none;
}
.collapse-toggle:focus-visible {
  outline: 3px solid var(--nb-text, #1a1a2e);
  outline-offset: -3px;
}
</style>
