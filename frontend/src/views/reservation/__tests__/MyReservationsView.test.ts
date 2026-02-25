import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import MyReservationsView from '../MyReservationsView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: vi.fn() }) }
})

vi.mock('@/api/modules/reservation', () => ({ getReservationList: vi.fn(), cancelReservation: vi.fn() }))
vi.mock('@/components/reservation/ReservationCard.vue', () => ({ default: { template: '<div class="res-card">Reservation</div>' } }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQueryClient: () => ({ invalidateQueries: vi.fn() }),
    useQuery: () => ({
      data: ref({ records: [{ id: 1, status: 'pending', equipmentName: '显微镜' }], total: 1, page: 1, size: 10, pages: 1 }),
      isLoading: ref(false),
      isError: ref(false),
    }),
    useMutation: (config: { onSuccess?: () => void }) => ({
      mutate: () => config.onSuccess?.(),
      isPending: ref(false),
    }),
  }
})

vi.mock('naive-ui', () => ({
  NButton: { name: 'NButton', template: '<button><slot /></button>', props: ['type'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NSelect: { name: 'NSelect', template: '<select />', props: ['value', 'options'] },
  NPopconfirm: { name: 'NPopconfirm', template: '<div><slot /><slot name="trigger" /></div>' },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  NPagination: { name: 'NPagination', template: '<div />', props: ['page', 'pageCount'] },
  useMessage: () => ({ success: vi.fn() }),
  useDialog: () => ({ warning: vi.fn() }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('MyReservationsView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
    useAuthStore().user = { id: 1, username: 'stu', realName: '学生', email: '', phone: '', role: 'student', department: '', creditScore: 100, status: 'active', createdAt: '', permissions: [] }
  })

  it('renders reservation cards', () => {
    const wrapper = mount(MyReservationsView)
    expect(wrapper.find('.res-card').exists()).toBe(true)
  })

  it('renders status filter', () => {
    const wrapper = mount(MyReservationsView)
    expect(wrapper.find('select').exists()).toBe(true)
  })
})
