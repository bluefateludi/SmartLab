import { mount } from '@vue/test-utils'
import { createRouter, createMemoryHistory } from 'vue-router'
import Sidebar from '../Sidebar.vue'

const mockPush = vi.fn()

vi.mock('naive-ui', () => ({
  NLayoutSider: {
    name: 'NLayoutSider',
    template: '<aside v-bind="$attrs"><slot /></aside>',
    props: ['bordered', 'collapseMode', 'collapsedWidth', 'width', 'collapsed', 'showTrigger'],
    emits: ['collapse', 'expand'],
  },
  NMenu: {
    name: 'NMenu',
    template: '<nav data-testid="menu"><slot /></nav>',
    props: ['collapsed', 'collapsedWidth', 'collapsedIconSize', 'options', 'indent', 'defaultValue'],
    emits: ['update:value'],
  },
}))

const sampleMenuOptions = [
  { label: '仪表盘', key: '/admin/dashboard' },
  { label: '设备管理', key: '/admin/equipment' },
]

function createTestRouter() {
  return createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/admin/dashboard', component: { template: '<div />' } },
      { path: '/admin/equipment', component: { template: '<div />' } },
    ],
  })
}

async function createWrapper(collapsed = false) {
  const router = createTestRouter()
  router.push('/admin/dashboard')
  await router.isReady()

  // Spy on push after route is ready
  vi.spyOn(router, 'push').mockImplementation(mockPush)

  return mount(Sidebar, {
    props: {
      collapsed,
      menuOptions: sampleMenuOptions,
    },
    global: {
      plugins: [router],
    },
  })
}

describe('Sidebar', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('rendering', () => {
    it('renders the sidebar with branding', async () => {
      const wrapper = await createWrapper()
      expect(wrapper.text()).toContain('LabAdmin')
    })

    it('renders the menu component', async () => {
      const wrapper = await createWrapper()
      expect(wrapper.find('[data-testid="menu"]').exists()).toBe(true)
    })

    it('renders the branding logo block', async () => {
      const wrapper = await createWrapper()
      const logoBlock = wrapper.find('.bg-\\[\\#ff006e\\]')
      expect(logoBlock.exists()).toBe(true)
    })
  })

  describe('collapsed state', () => {
    it('hides branding text when collapsed', async () => {
      const wrapper = await createWrapper(true)
      const brandingText = wrapper.find('.opacity-0')
      expect(brandingText.exists()).toBe(true)
    })

    it('shows branding text when expanded', async () => {
      const wrapper = await createWrapper(false)
      const brandingText = wrapper.find('.opacity-100')
      expect(brandingText.exists()).toBe(true)
    })

    it('shows collapsed logo when collapsed', async () => {
      const wrapper = await createWrapper(true)
      const logos = wrapper.findAll('.bg-\\[\\#ff006e\\]')
      expect(logos.length).toBeGreaterThanOrEqual(2)
    })
  })

  describe('styling', () => {
    it('applies neo-brutalist border styling', async () => {
      const wrapper = await createWrapper()
      const sider = wrapper.find('aside')
      expect(sider.classes()).toContain('border-r-4')
      expect(sider.classes()).toContain('border-black')
    })

    it('renders the yellow header background', async () => {
      const wrapper = await createWrapper()
      const header = wrapper.find('.bg-\\[\\#ffbe0b\\]')
      expect(header.exists()).toBe(true)
    })
  })
})
