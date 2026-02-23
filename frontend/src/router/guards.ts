import type { Router } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { getDashboardPathByRole } from '@/constants/roles'

export function setupGuards(router: Router) {
  router.beforeEach(async (to, _from, next) => {
    const authStore = useAuthStore()
    const requiresAuth = to.matched.some((r) => r.meta.requiresAuth)
    const isGuestOnly = to.meta.guest === true

    document.title = `${to.meta.title ?? ''} - ${import.meta.env.VITE_APP_TITLE}`

    if (isGuestOnly && authStore.isLoggedIn) {
      if (!authStore.user) {
        try {
          await authStore.fetchUserInfo()
        } catch {
          authStore.logout({ redirect: false })
          next('/login')
          return
        }
      }
      const role = authStore.userRole
      next(getDashboardPathByRole(role))
      return
    }

    if (!requiresAuth) {
      next()
      return
    }

    if (!authStore.isLoggedIn) {
      next({ path: '/login', query: { redirect: to.fullPath } })
      return
    }

    if (!authStore.user) {
      try {
        await authStore.fetchUserInfo()
      } catch {
        authStore.logout({ redirect: false })
        next({ path: '/login', query: { redirect: to.fullPath } })
        return
      }
    }

    const requiredRoles = to.matched
      .flatMap((r) => (r.meta.roles as string[]) ?? [])
      .filter(Boolean)

    if (requiredRoles.length > 0 && !authStore.hasRole(requiredRoles)) {
      const role = authStore.userRole
      next(getDashboardPathByRole(role))
      return
    }

    next()
  })
}
