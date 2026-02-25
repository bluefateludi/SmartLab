import { mount } from '@vue/test-utils'
import RegisterView from '../RegisterView.vue'

const mockPush = vi.fn()
const messageSuccess = vi.fn()
const messageError = vi.fn()
const mockRegister = vi.fn()

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return {
    ...actual,
    useRouter: () => ({ push: mockPush }),
    RouterLink: { name: 'RouterLink', template: '<a><slot /></a>', props: ['to'] },
  }
})

vi.mock('@/api/modules/auth', () => ({
  register: (...args: unknown[]) => mockRegister(...args),
}))

vi.mock('naive-ui', () => ({
  NForm: { name: 'NForm', template: '<form><slot /></form>', props: ['model', 'rules'], methods: { validate: () => Promise.resolve() } },
  NFormItem: { name: 'NFormItem', template: '<div><slot /></div>', props: ['path', 'label'] },
  NInput: { name: 'NInput', template: '<input />', props: ['value', 'type', 'placeholder'] },
  NButton: { name: 'NButton', props: ['type', 'block', 'loading'], emits: ['click'], template: '<button @click="$emit(\'click\')"><slot /></button>' },
  NSelect: { name: 'NSelect', template: '<select />', props: ['value', 'options', 'placeholder'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size', 'color'] },
  useMessage: () => ({ success: messageSuccess, error: messageError }),
}))

vi.mock('@vicons/ionicons5', () => ({
  PersonOutline: { template: '<svg />' },
  FlashOutline: { template: '<svg />' },
  StarOutline: { template: '<svg />' },
}))

function createWrapper() {
  return mount(RegisterView)
}

describe('RegisterView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('renders registration form', () => {
    const wrapper = createWrapper()
    expect(wrapper.find('form').exists()).toBe(true)
    expect(wrapper.text()).toContain('Sign Up')
  })

  it('renders login link', () => {
    const wrapper = createWrapper()
    expect(wrapper.text()).toContain('去登录')
  })

  it('calls register API and redirects on success', async () => {
    mockRegister.mockResolvedValue({ data: { code: 200 } })
    const wrapper = createWrapper()
    const btn = wrapper.findAll('button').find(b => b.text().includes('注册'))
    await btn!.trigger('click')
    await vi.dynamicImportSettled()
    expect(mockRegister).toHaveBeenCalled()
    expect(messageSuccess).toHaveBeenCalledWith('注册成功，待管理员审核后可登录')
    expect(mockPush).toHaveBeenCalledWith('/login')
  })
})
