import { mount } from '@vue/test-utils'
import { ref } from 'vue'
import UserReviewView from '../UserReviewView.vue'

const mockInvalidateQueries = vi.fn()
const messageSuccess = vi.fn()
const messageError = vi.fn()
const messageWarning = vi.fn()
const approveMutate = vi.fn()
const rejectMutate = vi.fn()

let mutationIndex = 0

vi.mock('@/composables/useScrollAnimation', () => ({
  useScrollAnimation: vi.fn(),
}))

vi.mock('@/api/modules/user-review', () => ({
  getUserReviewList: vi.fn(),
  submitUserReview: vi.fn(),
}))

vi.mock('@tanstack/vue-query', async () => {
  const actual = await vi.importActual<typeof import('@tanstack/vue-query')>('@tanstack/vue-query')
  return {
    ...actual,
    useQueryClient: () => ({
      invalidateQueries: mockInvalidateQueries,
    }),
    useQuery: () => ({
      data: ref({
        records: [
          {
            id: 1,
            username: 'pending-user',
            realName: '待审用户',
            email: 'pending@example.com',
            phone: '13800138000',
            role: 'student',
            department: '计算机学院',
            status: 'pending',
            createdAt: '2026-02-25T08:30:00',
          },
        ],
        total: 1,
        page: 1,
        size: 10,
        pages: 1,
      }),
      isLoading: ref(false),
      isError: ref(false),
    }),
    useMutation: (config: { onSuccess?: () => void; onError?: (error: unknown) => void }) => {
      mutationIndex += 1
      if (mutationIndex % 2 === 1) {
        return {
          mutate: (payload: number, options?: { onSettled?: () => void }) => {
            approveMutate(payload)
            config.onSuccess?.()
            options?.onSettled?.()
          },
        }
      }

      return {
        mutate: (
          payload: { userId: number; comment: string },
          options?: { onSettled?: () => void },
        ) => {
          rejectMutate(payload)
          config.onSuccess?.()
          options?.onSettled?.()
        },
      }
    },
  }
})

vi.mock('naive-ui', () => ({
  NButton: {
    name: 'NButton',
    props: ['type', 'size', 'loading'],
    emits: ['click'],
    template: '<button @click="$emit(\'click\')"><slot /></button>',
  },
  NIcon: {
    name: 'NIcon',
    props: ['size'],
    template: '<i><slot /></i>',
  },
  NInput: {
    name: 'NInput',
    props: ['value', 'type', 'placeholder', 'clearable', 'autosize'],
    emits: ['update:value', 'keydown'],
    template: `
      <div>
        <slot name="prefix" />
        <textarea
          v-if="type === 'textarea'"
          :value="value"
          :placeholder="placeholder"
          @input="$emit('update:value', $event.target.value)"
        />
        <input
          v-else
          :value="value"
          :placeholder="placeholder"
          @input="$emit('update:value', $event.target.value)"
          @keydown="$emit('keydown', $event)"
        />
      </div>
    `,
  },
  NSelect: {
    name: 'NSelect',
    props: ['value', 'options', 'clearable', 'placeholder'],
    emits: ['update:value'],
    template: `
      <select :value="value ?? ''" @change="$emit('update:value', $event.target.value || null)">
        <option value=""></option>
        <option v-for="option in options" :key="option.value" :value="option.value">
          {{ option.label }}
        </option>
      </select>
    `,
  },
  NPagination: {
    name: 'NPagination',
    props: ['page', 'pageCount'],
    emits: ['update:page'],
    template: '<div />',
  },
  NResult: {
    name: 'NResult',
    props: ['status', 'title', 'description'],
    template: '<div><slot /></div>',
  },
  NEmpty: {
    name: 'NEmpty',
    props: ['description'],
    template: '<div />',
  },
  NSpin: {
    name: 'NSpin',
    props: ['size'],
    template: '<div />',
  },
  NModal: {
    name: 'NModal',
    props: ['show', 'preset', 'title', 'bordered', 'maskClosable'],
    emits: ['update:show'],
    template: '<div v-if="show"><slot /></div>',
  },
  useMessage: () => ({
    success: messageSuccess,
    error: messageError,
    warning: messageWarning,
  }),
}))

vi.mock('@vicons/ionicons5', () => ({
  CheckmarkOutline: { name: 'CheckmarkOutline', template: '<svg />' },
  CloseOutline: { name: 'CloseOutline', template: '<svg />' },
  SearchOutline: { name: 'SearchOutline', template: '<svg />' },
  TimeOutline: { name: 'TimeOutline', template: '<svg />' },
}))

function createWrapper() {
  return mount(UserReviewView)
}

function findButtonByText(wrapper: ReturnType<typeof createWrapper>, text: string) {
  return wrapper.findAll('button').find((button) => button.text().includes(text))
}

describe('UserReviewView', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    mutationIndex = 0
  })

  it('supports approving pending users', async () => {
    const wrapper = createWrapper()
    expect(wrapper.text()).toContain('@pending-user')

    const approveButton = findButtonByText(wrapper, '通过')
    expect(approveButton).toBeTruthy()
    await approveButton!.trigger('click')

    expect(approveMutate).toHaveBeenCalledWith(1)
    expect(messageSuccess).toHaveBeenCalledWith('已通过用户审核')
    expect(mockInvalidateQueries).toHaveBeenCalledWith({ queryKey: ['user-reviews'] })
  })

  it('requires reject comment before submitting', async () => {
    const wrapper = createWrapper()

    const rejectButton = findButtonByText(wrapper, '驳回')
    expect(rejectButton).toBeTruthy()
    await rejectButton!.trigger('click')

    const confirmRejectButton = findButtonByText(wrapper, '确认驳回')
    expect(confirmRejectButton).toBeTruthy()
    await confirmRejectButton!.trigger('click')

    expect(messageWarning).toHaveBeenCalledWith('请输入驳回备注')
    expect(rejectMutate).not.toHaveBeenCalled()
  })
})
