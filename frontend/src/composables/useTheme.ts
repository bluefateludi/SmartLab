import { useAppStore } from '@/stores/app'

export function useTheme() {
  const appStore = useAppStore()

  function toggleDark() {
    appStore.toggleDark()
  }

  return {
    isDark: appStore.isDark,
    toggleDark,
  }
}
