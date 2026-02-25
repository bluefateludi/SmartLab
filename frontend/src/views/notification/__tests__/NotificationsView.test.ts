import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref, unref } from 'vue'
import type { UserInfo } from '@/api/types/user'
import { useAuthStore } from '@/stores/auth'
import NotificationsView from '../NotificationsView.vue'

const mockInvalidateQueries = vi.fn()
const queryKeyCalls: unknown[][] = []

function createUser(id: number): UserInfo {
  return {
    id,
    username: `user-${id}`,
    realName: `User ${id}`,
    email: `user${id}@example.com`,
    phone: '13800138000',
    role: 'student',
    department: 'Computer Science',
    creditScore: 100,
    status: 'active',
    createdAt: '2026-01-01T00:00:00',
    permissions: [],
  }
}

vi.mock('@/composables/useScrollAnimation', () => ({
  useScrollAnimation: vi.fn(),
}))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return {
    ...actual,
    useRouter: () => ({ push: vi.fn() }),
  }
})

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQueryClient: () => ({
      invalidateQueries: mockInvalidateQueries,
    }),
    useQuery: ({ queryKey }: { queryKey: unknown }) => {
      const resolvedQueryKey = unref(queryKey) as unknown[]
      queryKeyCalls.push(resolvedQueryKey)
      if (resolvedQueryKey.includes('unreadCount')) {
        return { data: ref({ data: { data: 2 } }), isLoading: ref(false), isError: ref(false) }
      }
      return {
        data: ref({ records: [], total: 0, page: 1, size: 12, pages: 0 }),
        isLoading: ref(false),
        isError: ref(false),
      }
    },
    useMutation: ({ onSuccess }: { onSuccess: () => void }) => ({
      mutate: () => onSuccess(),
    }),
  }
})

vi.mock('@/api/modules/notification', () => ({
  getNotifications: vi.fn(),
  getUnreadCount: vi.fn(),
  markNotificationRead: vi.fn(),
  markAllNotificationsRead: vi.fn(),
}))

vi.mock('@/utils/date', () => ({
  getRelativeTime: () => '刚刚',
}))

vi.mock('naive-ui', () => ({
  NIcon: {
    name: 'NIcon',
    template: '<i><slot /></i>',
    props: ['size', 'color'],
  },
  NSelect: {
    name: 'NSelect',
    template: '<div><slot /></div>',
    props: ['value', 'options', 'placeholder', 'clearable'],
  },
  NSpin: {
    name: 'NSpin',
    template: '<div><slot /></div>',
    props: ['show'],
  },
  NPagination: {
    name: 'NPagination',
    template: '<div />',
    props: ['page', 'pageCount'],
  },
  NResult: {
    name: 'NResult',
    template: '<div><slot /></div>',
    props: ['status', 'title', 'description'],
  },
}))

vi.mock('@vicons/ionicons5', () => ({
  NotificationsOutline: { name: 'NotificationsOutline', template: '<svg />' },
  CalendarOutline: { name: 'CalendarOutline', template: '<svg />' },
  CheckmarkDoneOutline: { name: 'CheckmarkDoneOutline', template: '<svg />' },
  HardwareChipOutline: { name: 'HardwareChipOutline', template: '<svg />' },
  CheckmarkCircleOutline: { name: 'CheckmarkCircleOutline', template: '<svg />' },
}))

function createWrapper() {
  return mount(NotificationsView)
}

describe('NotificationsView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    queryKeyCalls.length = 0
    setActivePinia(createPinia())
  })

  it('includes current userId in notifications query keys', () => {
    useAuthStore().setUser(createUser(88))
    createWrapper()
    expect(queryKeyCalls).toContainEqual(['notifications', 88, 'unreadCount'])
    expect(queryKeyCalls.some((key) => key[0] === 'notifications' && key[1] === 88 && key[2] === 'page')).toBe(true)
  })

  it('updates query keys when authenticated user changes', () => {
    useAuthStore().setUser(createUser(101))
    createWrapper()
    expect(queryKeyCalls).toContainEqual(['notifications', 101, 'unreadCount'])
  })
})
