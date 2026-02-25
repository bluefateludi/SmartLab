import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import ReservationCalendarView from '../ReservationCalendarView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: vi.fn() }), useRoute: () => ({ params: { equipmentId: '1' }, path: '/reservation/1' }) }
})

vi.mock('@/api/modules/equipment', () => ({ getEquipmentDetail: vi.fn() }))
vi.mock('@/api/modules/reservation', () => ({ getEquipmentSlots: vi.fn() }))
vi.mock('@/components/reservation/TimeSlotGrid.vue', () => ({ default: { template: '<div class="time-grid" />' } }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQuery: () => ({
      data: ref(null),
      isLoading: ref(false),
      isError: ref(false),
    }),
  }
})

vi.mock('naive-ui', () => ({
  NButton: { name: 'NButton', template: '<button @click="$emit(\'click\')"><slot /></button>', props: ['type', 'disabled'], emits: ['click'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  useMessage: () => ({ warning: vi.fn() }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('ReservationCalendarView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('renders the calendar view', () => {
    const wrapper = mount(ReservationCalendarView)
    expect(wrapper.exists()).toBe(true)
  })

  it('renders action buttons', () => {
    const wrapper = mount(ReservationCalendarView)
    expect(wrapper.findAll('button').length).toBeGreaterThanOrEqual(1)
  })
})
