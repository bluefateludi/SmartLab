import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import OrderDetailView from '../OrderDetailView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: () => ({ init: vi.fn() }) }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: vi.fn(), back: vi.fn() }), useRoute: () => ({ params: { id: '1' } }) }
})

vi.mock('@/api/modules/reservation', () => ({ getReservationDetail: vi.fn(), getOrderByReservation: vi.fn() }))
vi.mock('@/utils/date', () => ({ formatDateTime: (v: string) => v, getRelativeTime: () => '刚刚' }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQuery: () => ({
      data: ref({ id: 1, status: 'approved', equipmentName: '示波器', userName: '张三', date: '2026-03-01', startTime: '10:00', endTime: '11:00', usagePurpose: '实验' }),
      isLoading: ref(false),
      isError: ref(false),
    }),
  }
})

vi.mock('naive-ui', () => ({
  NButton: { name: 'NButton', template: '<button @click="$emit(\'click\')"><slot /></button>', props: ['type'], emits: ['click'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NTag: { name: 'NTag', template: '<span><slot /></span>', props: ['type', 'size'] },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  useMessage: () => ({ success: vi.fn() }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('OrderDetailView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('renders order detail with equipment name', () => {
    const wrapper = mount(OrderDetailView)
    expect(wrapper.text()).toContain('示波器')
  })

  it('renders back button', () => {
    const wrapper = mount(OrderDetailView)
    expect(wrapper.findAll('button').length).toBeGreaterThan(0)
  })
})
