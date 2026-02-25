import { watch, computed, onUnmounted } from 'vue'
import { useQueryClient } from '@tanstack/vue-query'
import { useAuthStore } from '@/stores/auth'
import { notificationKeys } from '@/api/query-keys'
import { NOTIFICATION_API_PATHS } from '@/api/paths'

const INITIAL_DELAY_MS = 1000
const MAX_DELAY_MS = 60000
const MAX_CONSECUTIVE_FAILURES = 5

let eventSource: EventSource | null = null
let reconnectTimer: ReturnType<typeof setTimeout> | null = null
let consecutiveFailures = 0
let currentDelay = INITIAL_DELAY_MS

function resetBackoff() {
  consecutiveFailures = 0
  currentDelay = INITIAL_DELAY_MS
}

function nextDelay(): number {
  const delay = currentDelay
  currentDelay = Math.min(currentDelay * 2, MAX_DELAY_MS)
  return delay
}

export function useSseNotification() {
  const authStore = useAuthStore()
  const queryClient = useQueryClient()
  const currentUserId = computed(() => authStore.user?.id ?? null)

  function connectSse() {
    if (!authStore.accessToken) return
    disconnectSse()

    const baseUrl = import.meta.env.VITE_API_BASE_URL as string
    const url = `${baseUrl}${NOTIFICATION_API_PATHS.stream}?token=${encodeURIComponent(authStore.accessToken)}`
    eventSource = new EventSource(url)

    eventSource.addEventListener('notification', () => {
      queryClient.invalidateQueries({ queryKey: notificationKeys.root(currentUserId.value) })
    })

    eventSource.onopen = () => {
      resetBackoff()
    }

    eventSource.onerror = () => {
      disconnectSse()
      consecutiveFailures++

      if (consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
        resetBackoff()
        return
      }

      const delay = nextDelay()
      reconnectTimer = setTimeout(connectSse, delay)
    }
  }

  function disconnectSse() {
    if (reconnectTimer) {
      clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
    if (eventSource) {
      eventSource.close()
      eventSource = null
    }
  }

  watch(
    () => authStore.accessToken,
    (token) => {
      if (token) {
        resetBackoff()
        connectSse()
      } else {
        disconnectSse()
        resetBackoff()
      }
    },
  )

  if (authStore.accessToken) {
    connectSse()
  }

  onUnmounted(() => {
    disconnectSse()
    resetBackoff()
  })
}
