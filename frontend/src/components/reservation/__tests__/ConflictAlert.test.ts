import { mount } from '@vue/test-utils'
import ConflictAlert from '../ConflictAlert.vue'
import type { ConflictInfo } from '../ConflictAlert.vue'

function createConflict(overrides: Partial<ConflictInfo> = {}): ConflictInfo {
  return {
    equipmentName: '光谱仪',
    date: '2026-03-01',
    startTime: '09:00',
    endTime: '11:00',
    userName: '张三',
    ...overrides,
  }
}

function createWrapper(conflicts: ConflictInfo[] = [createConflict()]) {
  return mount(ConflictAlert, {
    props: { conflicts },
  })
}

describe('ConflictAlert', () => {
  describe('rendering with conflicts', () => {
    it('renders the alert when conflicts exist', () => {
      const wrapper = createWrapper()
      expect(wrapper.find('div').exists()).toBe(true)
    })

    it('renders the title text', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('预约时段冲突')
    })

    it('renders the warning icon', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('⚠')
    })

    it('renders conflict details', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('光谱仪')
      expect(wrapper.text()).toContain('2026-03-01')
      expect(wrapper.text()).toContain('09:00~11:00')
      expect(wrapper.text()).toContain('张三')
      expect(wrapper.text()).toContain('已预约')
    })
  })

  describe('multiple conflicts', () => {
    it('renders all conflict items', () => {
      const conflicts = [
        createConflict({ equipmentName: '设备A', userName: '用户1' }),
        createConflict({ equipmentName: '设备B', userName: '用户2' }),
        createConflict({ equipmentName: '设备C', userName: '用户3' }),
      ]
      const wrapper = createWrapper(conflicts)
      const items = wrapper.findAll('li')
      expect(items).toHaveLength(3)
      expect(wrapper.text()).toContain('设备A')
      expect(wrapper.text()).toContain('设备B')
      expect(wrapper.text()).toContain('设备C')
    })
  })

  describe('empty state', () => {
    it('does not render when conflicts array is empty', () => {
      const wrapper = createWrapper([])
      expect(wrapper.find('h3').exists()).toBe(false)
    })

    it('renders nothing visible with empty conflicts', () => {
      const wrapper = createWrapper([])
      expect(wrapper.text()).toBe('')
    })
  })

  describe('styling', () => {
    it('applies neo-brutalist styling', () => {
      const wrapper = createWrapper()
      const container = wrapper.find('.bg-\\[\\#ffbe0b\\]')
      expect(container.exists()).toBe(true)
      expect(container.classes()).toContain('border-4')
      expect(container.classes()).toContain('border-black')
    })

    it('styles each conflict item as a card', () => {
      const wrapper = createWrapper()
      const item = wrapper.find('li')
      expect(item.classes()).toContain('border-4')
      expect(item.classes()).toContain('border-black')
      expect(item.classes()).toContain('bg-white')
    })
  })
})
