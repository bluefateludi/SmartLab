import { mount } from '@vue/test-utils'
import { ref } from 'vue'
import NotificationBell from '../NotificationBell.vue'

// Mock @tanstack/vue-query before the component is imported
const mockInvalidateQueries = vi.fn()
const mockMutate = vi.fn()

vi.mock('@tanstack/vue-query', () => ({
  useQueryClient: () => ({ invalidateQueries: mockInvalidateQueries }),
  useQuery: ({ queryKey }: { queryKey: string[] }) => {
    if (queryKey.includes('unreadCount')) {
      return { data: ref({ data: { data: 3 } }) }
    }
    return { data: ref({ data: { data: { records: [] } } }) }
  },
  useMutation: ({ mutationFn, onSuccess }: { mutationFn: () => void; onSuccess: () => void }) => ({
    mutate: () => {
      mockMutate()
      onSuccess()
    },
  }),
}))

vi.mock('@/api/modules/notification', () => ({
  getNotifications: vi.fn(),
  getUnreadCount: vi.fn(),
  markAllNotificationsRead: vi.fn(),
}))

vi.mock('@/utils/date', () => ({
  getRelativeTime: (date: string) => '刚刚',
}))

// Mock naive-ui components
vi.mock('naive-ui', () => ({
  NPopover: {
    name: 'NPopover',
    template: '<div><slot name="trigger" /><slot /></div>',
    props: ['trigger', 'placement', 'width', 'raw'],
  },
  NBadge: {
    name: 'NBadge',
    template: '<span class="n-badge" :data-value="value"><slot /></span>',
    props: ['value', 'max'],
  },
  NButton: {
    name: 'NButton',
    template: '<button :aria-label="ariaLabel"><slot name="icon" /><slot /></button>',
    props: ['circle', 'text', 'ariaLabel', 'type', 'size'],
  },
  NIcon: {
    name: 'NIcon',
    template: '<i><slot /></i>',
    props: ['size'],
  },
  NList: {
    name: 'NList',
    template: '<ul><slot /></ul>',
    props: ['hoverable', 'clickable'],
  },
  NListItem: {
    name: 'NListItem',
    template: '<li><slot /></li>',
  },
  NThing: {
    name: 'NThing',
    template: '<div><slot name="description" /><slot /></div>',
    props: ['title'],
  },
}))

vi.mock('@vicons/ionicons5', () => ({
  NotificationsOutline: {
    name: 'NotificationsOutline',
    template: '<svg />',
  },
}))

function createWrapper() {
  return mount(NotificationBell)
}

describe('NotificationBell', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('rendering', () => {
    it('renders the notification bell button', () => {
      const wrapper = createWrapper()
      const button = wrapper.find('button')
      expect(button.exists()).toBe(true)
    })

    it('renders the badge with unread count from query', () => {
      const wrapper = createWrapper()
      const badge = wrapper.find('.n-badge')
      expect(badge.attributes('data-value')).toBe('3')
    })

    it('displays empty state message when no notifications', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('暂无新消息')
    })

    it('renders the header with title', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('消息通知')
    })

    it('renders mark all read button', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('全部已读')
    })

    it('renders footer text', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('全部通知')
    })
  })

  describe('empty notifications state', () => {
    it('shows empty message when notifications list is empty', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('暂无新消息')
    })

    it('does not render list when no notifications', () => {
      const wrapper = createWrapper()
      expect(wrapper.find('ul').exists()).toBe(false)
    })
  })

  describe('mark all read', () => {
    it('calls mutate and invalidates queries when mark all read is clicked', async () => {
      const wrapper = createWrapper()
      const buttons = wrapper.findAll('button')
      const markAllReadBtn = buttons.find((b) => b.text().includes('全部已读'))
      expect(markAllReadBtn).toBeTruthy()
      await markAllReadBtn!.trigger('click')
      expect(mockMutate).toHaveBeenCalled()
      expect(mockInvalidateQueries).toHaveBeenCalledWith({ queryKey: ['notifications'] })
    })
  })
})
