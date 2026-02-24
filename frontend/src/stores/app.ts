import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  let storedDark = false
  try { storedDark = localStorage.getItem('dark-mode') === 'true' } catch {}
  const isDark = ref(storedDark)
  const sidebarCollapsed = ref(false)

  // Apply initial dark class
  document.documentElement.classList.toggle('dark', isDark.value)

  function toggleDark() {
    isDark.value = !isDark.value
    document.documentElement.classList.toggle('dark', isDark.value)
    try { localStorage.setItem('dark-mode', String(isDark.value)) } catch {}
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setSidebarCollapsed(collapsed: boolean) {
    sidebarCollapsed.value = collapsed
  }

  return {
    isDark,
    sidebarCollapsed,
    toggleDark,
    toggleSidebar,
    setSidebarCollapsed,
  }
})
