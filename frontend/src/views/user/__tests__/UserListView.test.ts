import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import UserListView from '../UserListView.vue'

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))
vi.mock('@vueuse/core', () => ({ refDebounced: (v: unknown) => v }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: vi.fn() }) }
})

vi.mock('@/api/modules/user', () => ({ getUserList: vi.fn() }))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQuery: () => ({
      data: ref({ records: [{ id: 1, username: 'stu1', realName: '张三', role: 'student', department: '计算机', creditScore: 100, status: 'active', email: 'a@b.com' }], total: 1, page: 1, size: 10, pages: 1 }),
      isLoading: ref(false),
      isError: ref(false),
    }),
  }
})

vi.mock('naive-ui', () => ({
  NButton: { name: 'NButton', template: '<button><slot /></button>', props: ['type'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NInput: { name: 'NInput', template: '<input />', props: ['value', 'placeholder'] },
  NSpin: { name: 'NSpin', template: '<div><slot /></div>', props: ['show'] },
  NResult: { name: 'NResult', template: '<div />', props: ['status'] },
  NPagination: { name: 'NPagination', template: '<div />', props: ['page', 'pageCount'] },
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('UserListView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
  })

  it('renders user list with data', () => {
    const wrapper = mount(UserListView)
    expect(wrapper.text()).toContain('张三')
  })

  it('renders search input', () => {
    const wrapper = mount(UserListView)
    expect(wrapper.find('input').exists()).toBe(true)
  })
})
