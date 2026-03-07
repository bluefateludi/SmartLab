import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { ref } from 'vue'
import UserListView from '../UserListView.vue'

const {
  mockPush,
  mockResetUserPassword,
  mockMessageSuccess,
  mockMessageError,
  mockClipboardWriteText,
  mockUsersState,
} = vi.hoisted(() => ({
  mockPush: vi.fn(),
  mockResetUserPassword: vi.fn(),
  mockMessageSuccess: vi.fn(),
  mockMessageError: vi.fn(),
  mockClipboardWriteText: vi.fn().mockResolvedValue(undefined),
  mockUsersState: {
    records: [{ id: 1, username: 'stu1', realName: '张三', role: 'student', department: '计算机', creditScore: 100, status: 'active', email: 'a@b.com' }],
    total: 1,
    page: 1,
    size: 10,
    pages: 1,
  },
}))

vi.mock('@/composables/useScrollAnimation', () => ({ useScrollAnimation: vi.fn() }))
vi.mock('@vueuse/core', () => ({ refDebounced: (value: unknown) => value }))

vi.mock('vue-router', async () => {
  const actual = await vi.importActual<typeof import('vue-router')>('vue-router')
  return { ...actual, useRouter: () => ({ push: mockPush }) }
})

vi.mock('@/api/modules/user', () => ({
  getUserList: vi.fn(),
  resetUserPassword: mockResetUserPassword,
}))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQuery: () => ({
      data: ref(mockUsersState),
      isLoading: ref(false),
      isError: ref(false),
    }),
  }
})

vi.mock('naive-ui', () => ({
  NButton: { name: 'NButton', template: '<button><slot /></button>', props: ['type'] },
  NIcon: { name: 'NIcon', template: '<i><slot /></i>', props: ['size'] },
  NInput: {
    name: 'NInput',
    template: '<input :value="value" @input="$emit(\'update:value\', $event.target.value)" />',
    props: ['value', 'placeholder', 'type', 'showPasswordOn'],
    emits: ['update:value'],
  },
  NResult: { name: 'NResult', template: '<div />', props: ['status', 'title', 'description'] },
  NPagination: { name: 'NPagination', template: '<div />', props: ['page', 'pageCount'] },
  NModal: { name: 'NModal', template: '<div v-if="show"><slot /></div>', props: ['show', 'autoFocus', 'transformOrigin'] },
  NForm: {
    name: 'NForm',
    template: '<form><slot /></form>',
    props: ['model', 'rules', 'labelPlacement'],
    methods: { validate: () => Promise.resolve() },
  },
  NFormItem: { name: 'NFormItem', template: '<div><slot /></div>', props: ['path', 'label'] },
  useMessage: () => ({ success: mockMessageSuccess, error: mockMessageError }),
}))

vi.mock('@vicons/ionicons5', async () => {
  const actual = await vi.importActual('@vicons/ionicons5')
  return actual
})

describe('UserListView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    setActivePinia(createPinia())
    Object.assign(mockUsersState, {
      records: [{ id: 1, username: 'stu1', realName: '张三', role: 'student', department: '计算机', creditScore: 100, status: 'active', email: 'a@b.com' }],
      total: 1,
      page: 1,
      size: 10,
      pages: 1,
    })
    Object.defineProperty(window.navigator, 'clipboard', {
      configurable: true,
      value: { writeText: mockClipboardWriteText },
    })
  })

  it('renders user list with account info and reset password action', () => {
    const wrapper = mount(UserListView)
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).toContain('账号')
    expect(wrapper.text()).toContain('重置密码')
  })

  it('hides pending users from the management list', () => {
    Object.assign(mockUsersState, {
      records: [
        { id: 1, username: 'stu1', realName: '张三', role: 'student', department: '计算机', creditScore: 100, status: 'active', email: 'a@b.com' },
        { id: 2, username: 'pending1', realName: '待审核用户', role: 'student', department: '自动化', creditScore: 100, status: 'pending', email: 'p@b.com' },
      ],
      total: 2,
      page: 1,
      size: 10,
      pages: 1,
    })

    const wrapper = mount(UserListView)
    expect(wrapper.text()).toContain('张三')
    expect(wrapper.text()).not.toContain('待审核用户')
    expect(wrapper.text()).toContain('找到 1 名用户')
  })

  it('renders search input', () => {
    const wrapper = mount(UserListView)
    expect(wrapper.find('input').exists()).toBe(true)
  })

  it('resets a manually entered password and copies it to clipboard', async () => {
    mockResetUserPassword.mockResolvedValue({ data: { code: 200, message: 'success', data: null } })
    const wrapper = mount(UserListView)

    const openButton = wrapper.findAll('button').find(button => button.text().includes('重置密码'))
    await openButton!.trigger('click')

    const inputs = wrapper.findAll('input')
    await inputs[inputs.length - 2].setValue('manual123')
    await inputs[inputs.length - 1].setValue('manual123')

    const confirmButton = wrapper.findAll('button').find(button => button.text().includes('确认重置'))
    await confirmButton!.trigger('click')
    await flushPromises()

    expect(mockResetUserPassword).toHaveBeenCalledWith(1, { newPassword: 'manual123', temporary: false })
    expect(mockClipboardWriteText).toHaveBeenCalledWith('manual123')
    expect(mockMessageSuccess).toHaveBeenCalledWith('新密码已重置并复制到剪贴板')
  })

  it('generates a temporary password and submits it as temporary', async () => {
    mockResetUserPassword.mockResolvedValue({ data: { code: 200, message: 'success', data: null } })
    const wrapper = mount(UserListView)

    const openButton = wrapper.findAll('button').find(button => button.text().includes('重置密码'))
    await openButton!.trigger('click')

    const generateButton = wrapper.findAll('button').find(button => button.text().includes('生成临时密码'))
    await generateButton!.trigger('click')
    await flushPromises()

    const inputs = wrapper.findAll('input')
    const generatedPassword = (inputs[inputs.length - 2].element as HTMLInputElement).value
    const confirmedPassword = (inputs[inputs.length - 1].element as HTMLInputElement).value

    expect(generatedPassword.length).toBeGreaterThanOrEqual(10)
    expect(confirmedPassword).toBe(generatedPassword)

    const confirmButton = wrapper.findAll('button').find(button => button.text().includes('确认重置'))
    await confirmButton!.trigger('click')
    await flushPromises()

    expect(mockResetUserPassword).toHaveBeenCalledWith(1, { newPassword: generatedPassword, temporary: true })
    expect(mockClipboardWriteText).toHaveBeenCalledWith(generatedPassword)
    expect(mockMessageSuccess).toHaveBeenCalledWith('临时密码已重置并复制到剪贴板')
  })
})