import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import EquipmentCard from '../EquipmentCard.vue'
import type { Equipment } from '@/api/types/equipment'

// StatusBadge is a simple component -- let it render naturally
// No need to mock it since it has no external dependencies

function createEquipment(overrides: Partial<Equipment> = {}): Equipment {
  return {
    id: 1,
    name: 'Test Equipment',
    model: 'Model-X100',
    serialNumber: 'SN-001',
    category: 'electronic',
    labId: 10,
    labName: 'Physics Lab',
    status: 'available',
    createdAt: '2026-01-01T00:00:00Z',
    ...overrides,
  }
}

function createWrapper(
  equipment: Equipment = createEquipment(),
  options: { allowBooking?: boolean } = {},
) {
  return mount(EquipmentCard, {
    props: { equipment, ...options },
  })
}

describe('EquipmentCard', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  describe('rendering', () => {
    it('renders equipment name', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('Test Equipment')
    })

    it('renders equipment model', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('Model-X100')
    })

    it('renders lab name', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('Physics Lab')
    })

    it('renders category label from dict store', () => {
      const wrapper = createWrapper(createEquipment({ category: 'optical' }))
      expect(wrapper.text()).toContain('光学仪器')
    })

    it('renders the StatusBadge component', () => {
      const wrapper = createWrapper()
      // StatusBadge renders status text
      expect(wrapper.text()).toContain('空闲可用')
    })
  })

  describe('image display', () => {
    it('renders image when equipment has image URL', () => {
      const wrapper = createWrapper(createEquipment({ image: 'https://example.com/photo.jpg' }))
      const img = wrapper.find('img')
      expect(img.exists()).toBe(true)
      expect(img.attributes('src')).toBe('https://example.com/photo.jpg')
      expect(img.attributes('alt')).toBe('Test Equipment')
    })

    it('renders placeholder SVG when no image', () => {
      const wrapper = createWrapper(createEquipment({ image: undefined }))
      const img = wrapper.find('img')
      expect(img.exists()).toBe(false)
      const svg = wrapper.find('svg')
      expect(svg.exists()).toBe(true)
    })
  })

  describe('book button', () => {
    it('shows book button when equipment is available', () => {
      const wrapper = createWrapper(createEquipment({ status: 'available' }))
      const btn = wrapper.find('button')
      expect(btn.exists()).toBe(true)
      expect(btn.text()).toContain('立即预约')
    })

    it('shows manage button when booking is disabled', () => {
      const wrapper = createWrapper(createEquipment({ status: 'in-use' }), { allowBooking: false })
      const btn = wrapper.find('button')
      expect(btn.exists()).toBe(true)
      expect(btn.text()).toContain('管理设备')
      expect(wrapper.text()).not.toContain('暂不可预约')
    })

    it('shows unavailable text when equipment is in-use', () => {
      const wrapper = createWrapper(createEquipment({ status: 'in-use' }))
      const btn = wrapper.find('button')
      expect(btn.exists()).toBe(false)
      expect(wrapper.text()).toContain('暂不可预约')
    })

    it('shows unavailable text when equipment is in maintenance', () => {
      const wrapper = createWrapper(createEquipment({ status: 'maintenance' }))
      expect(wrapper.find('button').exists()).toBe(false)
      expect(wrapper.text()).toContain('暂不可预约')
    })

    it('shows unavailable text when equipment is scrapped', () => {
      const wrapper = createWrapper(createEquipment({ status: 'scrapped' }))
      expect(wrapper.find('button').exists()).toBe(false)
      expect(wrapper.text()).toContain('暂不可预约')
    })
  })

  describe('events', () => {
    it('emits detail event with equipment id when card is clicked', async () => {
      const equipment = createEquipment({ id: 42 })
      const wrapper = createWrapper(equipment)
      await wrapper.trigger('click')
      expect(wrapper.emitted('detail')).toBeTruthy()
      expect(wrapper.emitted('detail')![0]).toEqual([42])
    })

    it('emits book event with equipment id when book button is clicked', async () => {
      const equipment = createEquipment({ id: 42, status: 'available' })
      const wrapper = createWrapper(equipment)
      const btn = wrapper.find('button')
      await btn.trigger('click')
      expect(wrapper.emitted('book')).toBeTruthy()
      expect(wrapper.emitted('book')![0]).toEqual([42])
    })

    it('does not emit detail when book button is clicked (stopPropagation)', async () => {
      const equipment = createEquipment({ id: 42, status: 'available' })
      const wrapper = createWrapper(equipment)
      const btn = wrapper.find('button')
      await btn.trigger('click')
      // book event should fire but detail should not bubble from button click
      expect(wrapper.emitted('book')).toBeTruthy()
      expect(wrapper.emitted('detail')).toBeFalsy()
    })

    it('emits detail and not book when manage button is clicked', async () => {
      const equipment = createEquipment({ id: 42, status: 'in-use' })
      const wrapper = createWrapper(equipment, { allowBooking: false })
      const btn = wrapper.find('button')
      await btn.trigger('click')
      expect(wrapper.emitted('detail')).toBeTruthy()
      expect(wrapper.emitted('detail')![0]).toEqual([42])
      expect(wrapper.emitted('book')).toBeFalsy()
    })
  })

  describe('category colors', () => {
    it('applies correct color class for electronic category', () => {
      const wrapper = createWrapper(createEquipment({ category: 'electronic' }))
      const categoryTag = wrapper.find('.font-bold.text-xs')
      expect(categoryTag.classes()).toContain('bg-[#00b4d8]')
    })

    it('applies correct color class for optical category', () => {
      const wrapper = createWrapper(createEquipment({ category: 'optical' }))
      const categoryTag = wrapper.find('.font-bold.text-xs')
      expect(categoryTag.classes()).toContain('bg-[#8338ec]')
    })
  })
})
