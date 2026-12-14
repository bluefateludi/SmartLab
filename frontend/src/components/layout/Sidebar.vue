<script setup lang="ts">
import BrandMark from '@/components/common/BrandMark.vue'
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

// Menu groups
const groups = [
  { key: 'overview', label: '总览', items: ['/admin/dashboard'] },
  { key: 'resource', label: '资源管理', items: ['/admin/labs', '/admin/equipment'] },
  { key: 'reservation', label: '预约管理', items: ['/admin/reviews', '/admin/rules', '/admin/usage'] },
  { key: 'user', label: '用户管理', items: ['/admin/users', '/admin/user-reviews'] },
  { key: 'system', label: '系统', items: ['/admin/notifications'] },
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
    class="sidebar-root h-full flex flex-col border-r border-nb bg-surface font-mono transition-all duration-300 overflow-hidden"
    :style="{ width: collapsed ? '64px' : '240px' }"
  >
    <header class="min-h-16 flex items-center shrink-0 border-b border-nb px-3 overflow-hidden text-nb">
      <BrandMark :compact="collapsed" />
    </header>

    <!-- Menu -->
    <nav class="flex-1 overflow-y-auto overflow-x-hidden py-2 sidebar-scroll">
      <div v-for="group in groupedMenu" :key="group.key" class="mb-1">
        <div
          v-if="!collapsed"
          class="px-4 pt-3 pb-1 text-xs text-nb-muted font-black uppercase tracking-widest"
        >{{ group.label }}</div>
        <div v-else class="mx-auto my-1 w-6 border-t-2 border-nb opacity-20" />

        <button
          v-for="item in group.options"
          :key="item.key"
          class="sidebar-item group relative flex items-center w-full text-left transition-all duration-150"
          :class="[
            collapsed ? 'justify-center px-0 py-2.5 mx-auto' : 'px-3 py-2 gap-2.5',
            isActive(item.key)
              ? 'bg-surface-alt font-bold text-[var(--brand-link)]'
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
            style="background-color: var(--brand-link)"
          />
          <NIcon :size="collapsed ? 24 : 20" class="shrink-0">
            <component :is="item.icon" />
          </NIcon>
          <span
            v-if="!collapsed"
            class="text-sm truncate"
          >{{ item.label }}</span>
        </button>
      </div>
    </nav>

    <!-- Bottom: user + collapse toggle -->
    <div class="shrink-0 border-t border-nb">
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
