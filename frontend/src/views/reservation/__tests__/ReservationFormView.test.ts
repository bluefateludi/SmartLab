import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import ReservationFormView from '../ReservationFormView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return {
    ...actual,
    useRouter: () => ({ push: vi.fn(), back: vi.fn() }),
    useRoute: () => ({ query: { equipmentId: '1', date: '2026-03-01', start: '10:00', end: '11:00' } }),
  }
})

vi.mock('@/api/modules/equipment', () => ({ getEquipmentDetail: vi.fn() }))
vi.mock('@/api/modules/reservation', () => ({ createReservation: vi.fn() }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQueryClient: () => ({ invalidateQueries: vi.fn() }),
    useQuery: () => ({
      data: ref({ id: 1, name: '3D打印机', labName: '创客实验室' }),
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
  NButton: { name: 'NButton', template: '<button @click="$emit(\'click\')"><slot /></button>', props: ['type', 'loading', 'disabled'], emits: ['click'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NInput: { name: 'NInput', template: '<input />', props: ['value', 'type', 'placeholder'] },
  NInputNumber: { name: 'NInputNumber', template: '<input type="number" />', props: ['value', 'min', 'max'] },
  NForm: { name: 'NForm', template: '<form><slot /></form>', props: ['model', 'rules'] },
  NFormItem: { name: 'NFormItem', template: '<div><slot /></div>', props: ['label', 'path'] },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  useMessage: () => ({ success: vi.fn(), error: vi.fn() }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('ReservationFormView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('renders reservation form', () => {
    const wrapper = mount(ReservationFormView)
    expect(wrapper.exists()).toBe(true)
  })

  it('renders submit button', () => {
    const wrapper = mount(ReservationFormView)
    expect(wrapper.findAll('button').length).toBeGreaterThan(0)
  })
})
