import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import PermissionButton from '../PermissionButton.vue'
import { useAuthStore } from '@/stores/auth'

vi.mock('naive-ui', () => ({
  NButton: {
    name: 'NButton',
    template: '<button v-bind="$attrs"><slot /></button>',
  },
}))

function createWrapper(permission: string | string[], storeSetup?: (store: ReturnType<typeof useAuthStore>) => void) {
  const pinia = createPinia()
  setActivePinia(pinia)

  const store = useAuthStore()
  if (storeSetup) {
    storeSetup(store)
  }

  return mount(PermissionButton, {
    props: { permission },
    slots: { default: '操作按钮' },
    global: { plugins: [pinia] },
  })
}

describe('PermissionButton', () => {
  describe('visibility with single permission', () => {
    it('renders when user has the required permission', () => {
      const wrapper = createWrapper('equipment:create', (store) => {
        store.setUser({
          id: 1, username: 'admin', realName: 'Admin', email: '', phone: '',
          role: 'admin', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
      })
      expect(wrapper.find('button').exists()).toBe(true)
      expect(wrapper.text()).toContain('操作按钮')
    })

    it('does not render when user lacks the permission', () => {
      const wrapper = createWrapper('equipment:create', (store) => {
        store.setUser({
          id: 2, username: 'student', realName: 'Student', email: '', phone: '',
          role: 'student', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
        store.setPermissions([])
      })
      expect(wrapper.find('button').exists()).toBe(false)
    })
  })

  describe('visibility with permission array', () => {
    it('renders when user has any of the required permissions', () => {
      const wrapper = createWrapper(['equipment:create', 'equipment:delete'], (store) => {
        store.setUser({
          id: 1, username: 'admin', realName: 'Admin', email: '', phone: '',
          role: 'admin', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
      })
      expect(wrapper.find('button').exists()).toBe(true)
    })

    it('does not render when user has none of the required permissions', () => {
      const wrapper = createWrapper(['equipment:create', 'equipment:delete'], (store) => {
        store.setUser({
          id: 2, username: 'student', realName: 'Student', email: '', phone: '',
          role: 'student', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
        store.setPermissions(['reservation:create'])
      })
      expect(wrapper.find('button').exists()).toBe(false)
    })
  })

  describe('admin bypass', () => {
    it('always renders for admin role regardless of permissions', () => {
      const wrapper = createWrapper('some:obscure:permission', (store) => {
        store.setUser({
          id: 1, username: 'admin', realName: 'Admin', email: '', phone: '',
          role: 'admin', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
      })
      expect(wrapper.find('button').exists()).toBe(true)
    })
  })

  describe('slot rendering', () => {
    it('renders slot content inside the button', () => {
      const wrapper = createWrapper('equipment:create', (store) => {
        store.setUser({
          id: 1, username: 'admin', realName: 'Admin', email: '', phone: '',
          role: 'admin', department: '', creditScore: 100, status: 'active', createdAt: '',
        })
      })
      expect(wrapper.text()).toContain('操作按钮')
    })
  })
})
