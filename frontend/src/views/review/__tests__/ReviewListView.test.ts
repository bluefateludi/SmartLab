import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import ReviewListView from '../ReviewListView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))
vi.mock('@/composables/useOverlayScrollLock', () => ({ useOverlayScrollLock: () => ({ lock: vi.fn(), unlock: vi.fn() }) }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: vi.fn() }) }
})

vi.mock('@/api/modules/review', () => ({ getPendingReviews: vi.fn(), getCompletedReviews: vi.fn(), submitReview: vi.fn() }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQueryClient: () => ({ invalidateQueries: vi.fn() }),
    useQuery: () => ({
      data: ref({ records: [{ id: 1, status: 'pending', equipmentName: '显微镜', userName: '张三', date: '2026-03-01', startTime: '10:00', endTime: '11:00' }], total: 1, page: 1, size: 10, pages: 1 }),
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
  NButton: { name: 'NButton', template: '<button @click="$emit(\'click\')"><slot /></button>', props: ['type', 'size', 'loading'], emits: ['click'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NInput: { name: 'NInput', template: '<input />', props: ['value', 'type', 'placeholder'] },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  NPagination: { name: 'NPagination', template: '<div />', props: ['page', 'pageCount'] },
  NModal: { name: 'NModal', template: '<div v-if="show"><slot /></div>', props: ['show'] },
  NTag: { name: 'NTag', template: '<span><slot /></span>', props: ['type', 'size'] },
  useMessage: () => ({ success: vi.fn(), error: vi.fn(), warning: vi.fn() }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('ReviewListView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('renders review list with pending items', () => {
    const wrapper = mount(ReviewListView)
    expect(wrapper.text()).toContain('显微镜')
  })

  it('renders action buttons', () => {
    const wrapper = mount(ReviewListView)
    expect(wrapper.findAll('button').length).toBeGreaterThan(0)
  })
})
