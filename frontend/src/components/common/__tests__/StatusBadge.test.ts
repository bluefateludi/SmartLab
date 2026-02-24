import { mount } from '@vue/test-utils'
import StatusBadge from '../StatusBadge.vue'

type EquipmentStatus = 'available' | 'in-use' | 'maintenance' | 'scrapped'

function createWrapper(status: EquipmentStatus) {
  return mount(StatusBadge, {
    props: { status },
  })
}

describe('StatusBadge', () => {
  describe('rendering', () => {
    it('renders the correct text for available status', () => {
      const wrapper = createWrapper('available')
      expect(wrapper.text()).toContain('空闲可用')
    })

    it('renders the correct text for in-use status', () => {
      const wrapper = createWrapper('in-use')
      expect(wrapper.text()).toContain('使用中')
    })

    it('renders the correct text for maintenance status', () => {
      const wrapper = createWrapper('maintenance')
      expect(wrapper.text()).toContain('维护中')
    })

    it('renders the correct text for scrapped status', () => {
      const wrapper = createWrapper('scrapped')
      expect(wrapper.text()).toContain('已报废')
    })
  })

  describe('status colors', () => {
    it('applies mint green background for available status', () => {
      const wrapper = createWrapper('available')
      const badge = wrapper.find('span')
      expect(badge.classes()).toContain('bg-[#06d6a0]')
      expect(badge.classes()).toContain('text-black')
    })

    it('applies hot pink background for in-use status', () => {
      const wrapper = createWrapper('in-use')
      const badge = wrapper.find('span')
      expect(badge.classes()).toContain('bg-[#ff006e]')
      expect(badge.classes()).toContain('text-white')
    })

    it('applies amber background for maintenance status', () => {
      const wrapper = createWrapper('maintenance')
      const badge = wrapper.find('span')
      expect(badge.classes()).toContain('bg-[#ffbe0b]')
      expect(badge.classes()).toContain('text-black')
    })

    it('applies gray background for scrapped status', () => {
      const wrapper = createWrapper('scrapped')
      const badge = wrapper.find('span')
      expect(badge.classes()).toContain('bg-gray-400')
      expect(badge.classes()).toContain('text-white')
    })
  })

  describe('pulse animation', () => {
    it('shows pulse animation for available status', () => {
      const wrapper = createWrapper('available')
      const pulseEl = wrapper.find('.animate-ping')
      expect(pulseEl.exists()).toBe(true)
    })

    it('does not show pulse animation for in-use status', () => {
      const wrapper = createWrapper('in-use')
      const pulseEl = wrapper.find('.animate-ping')
      expect(pulseEl.exists()).toBe(false)
    })

    it('does not show pulse animation for maintenance status', () => {
      const wrapper = createWrapper('maintenance')
      const pulseEl = wrapper.find('.animate-ping')
      expect(pulseEl.exists()).toBe(false)
    })

    it('does not show pulse animation for scrapped status', () => {
      const wrapper = createWrapper('scrapped')
      const pulseEl = wrapper.find('.animate-ping')
      expect(pulseEl.exists()).toBe(false)
    })
  })

  describe('common styling', () => {
    it('always renders with border and font styling', () => {
      const wrapper = createWrapper('available')
      const badge = wrapper.find('span')
      expect(badge.classes()).toContain('border-2')
      expect(badge.classes()).toContain('border-black')
      expect(badge.classes()).toContain('font-black')
      expect(badge.classes()).toContain('uppercase')
    })

    it('always renders the indicator dot', () => {
      const wrapper = createWrapper('scrapped')
      const dot = wrapper.find('.relative.inline-flex.h-2.w-2')
      expect(dot.exists()).toBe(true)
    })
  })
})
