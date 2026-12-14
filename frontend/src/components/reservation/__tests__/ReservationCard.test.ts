import { mount } from '@vue/test-utils'
import ReservationCard from '../ReservationCard.vue'
import type { Reservation, ReservationStatus } from '@/api/types/reservation'
import { RESERVATION_CARD_TEXT, RESERVATION_STATUS_LABELS } from '@/constants/reservation'

// Mock naive-ui components
vi.mock('naive-ui', () => ({
  NIcon: {
    name: 'NIcon',
    template: '<i><slot /></i>',
    props: ['size'],
  },
}))

vi.mock('@vicons/ionicons5', () => ({
  CalendarOutline: { name: 'CalendarOutline', template: '<svg />' },
  TimeOutline: { name: 'TimeOutline', template: '<svg />' },
  CloseCircleOutline: { name: 'CloseCircleOutline', template: '<svg />' },
  EyeOutline: { name: 'EyeOutline', template: '<svg />' },
}))

function createReservation(overrides: Partial<Reservation> = {}): Reservation {
  return {
    id: 1,
    userId: 100,
    userName: 'John',
    equipmentId: 200,
    equipmentName: 'Microscope',
    labName: 'Biology Lab',
    date: '2026-03-01',
    startTime: '09:00',
    endTime: '11:00',
    purpose: 'Research experiment',
    participants: 3,
    status: 'pending',
    createdAt: '2026-02-28T10:00:00Z',
    updatedAt: '2026-02-28T10:00:00Z',
    ...overrides,
  }
}

function createWrapper(reservation: Reservation = createReservation()) {
  return mount(ReservationCard, {
    props: { reservation },
  })
}

describe('ReservationCard', () => {
  it('keeps only the detail action on dashboard cards', () => {
    const wrapper = mount(ReservationCard, {
      props: { reservation: createReservation({ status: 'approved' }), hideCancel: true },
    })
    expect(wrapper.text()).not.toContain(RESERVATION_CARD_TEXT.cancel)
    expect(wrapper.text()).toContain(RESERVATION_CARD_TEXT.detail)
  })

  describe('rendering', () => {
    it('renders equipment name', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('Microscope')
    })

    it('renders reservation date', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('2026-03-01')
    })

    it('renders time range', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('09:00')
      expect(wrapper.text()).toContain('11:00')
    })

    it('renders purpose text', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain('Research experiment')
    })

    it('renders detail button text from constants', () => {
      const wrapper = createWrapper()
      expect(wrapper.text()).toContain(RESERVATION_CARD_TEXT.detail)
    })
  })

  describe('status labels', () => {
    const statuses: ReservationStatus[] = ['pending', 'approved', 'rejected', 'cancelled', 'completed', 'in-use']

    statuses.forEach((status) => {
      it(`renders correct label for ${status} status`, () => {
        const wrapper = createWrapper(createReservation({ status }))
        expect(wrapper.text()).toContain(RESERVATION_STATUS_LABELS[status])
      })
    })
  })

  describe('status tag colors', () => {
    it('applies amber background for pending status', () => {
      const wrapper = createWrapper(createReservation({ status: 'pending' }))
      const tag = wrapper.find('.whitespace-nowrap')
      expect(tag.classes()).toContain('bg-[#ffbe0b]')
    })

    it('applies green background for approved status', () => {
      const wrapper = createWrapper(createReservation({ status: 'approved' }))
      const tag = wrapper.find('.whitespace-nowrap')
      expect(tag.classes()).toContain('bg-[#06d6a0]')
    })

    it('applies pink background for rejected status', () => {
      const wrapper = createWrapper(createReservation({ status: 'rejected' }))
      const tag = wrapper.find('.whitespace-nowrap')
      expect(tag.classes()).toContain('bg-[#ff006e]')
    })

    it('applies blue background for completed status', () => {
      const wrapper = createWrapper(createReservation({ status: 'completed' }))
      const tag = wrapper.find('.whitespace-nowrap')
      expect(tag.classes()).toContain('bg-[#00b4d8]')
    })

    it('applies purple background for in-use status', () => {
      const wrapper = createWrapper(createReservation({ status: 'in-use' }))
      const tag = wrapper.find('.whitespace-nowrap')
      expect(tag.classes()).toContain('bg-[#8338ec]')
    })
  })

  describe('cancel button visibility', () => {
    it('shows cancel button for pending status', () => {
      const wrapper = createWrapper(createReservation({ status: 'pending' }))
      expect(wrapper.text()).toContain(RESERVATION_CARD_TEXT.cancel)
    })

    it('shows cancel button for approved status', () => {
      const wrapper = createWrapper(createReservation({ status: 'approved' }))
      expect(wrapper.text()).toContain(RESERVATION_CARD_TEXT.cancel)
    })

    it('hides cancel button for rejected status', () => {
      const wrapper = createWrapper(createReservation({ status: 'rejected' }))
      const buttons = wrapper.findAll('button')
      const cancelBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.cancel))
      expect(cancelBtn).toBeUndefined()
    })

    it('hides cancel button for cancelled status', () => {
      const wrapper = createWrapper(createReservation({ status: 'cancelled' }))
      const buttons = wrapper.findAll('button')
      const cancelBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.cancel))
      expect(cancelBtn).toBeUndefined()
    })

    it('hides cancel button for completed status', () => {
      const wrapper = createWrapper(createReservation({ status: 'completed' }))
      const buttons = wrapper.findAll('button')
      const cancelBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.cancel))
      expect(cancelBtn).toBeUndefined()
    })

    it('hides cancel button for in-use status', () => {
      const wrapper = createWrapper(createReservation({ status: 'in-use' }))
      const buttons = wrapper.findAll('button')
      const cancelBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.cancel))
      expect(cancelBtn).toBeUndefined()
    })
  })

  describe('events', () => {
    it('emits detail event with reservation id when detail button is clicked', async () => {
      const wrapper = createWrapper(createReservation({ id: 77 }))
      const buttons = wrapper.findAll('button')
      const detailBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.detail))
      await detailBtn!.trigger('click')
      expect(wrapper.emitted('detail')).toBeTruthy()
      expect(wrapper.emitted('detail')![0]).toEqual([77])
    })

    it('emits cancel event with reservation id when cancel button is clicked', async () => {
      const wrapper = createWrapper(createReservation({ id: 77, status: 'pending' }))
      const buttons = wrapper.findAll('button')
      const cancelBtn = buttons.find(b => b.text().includes(RESERVATION_CARD_TEXT.cancel))
      await cancelBtn!.trigger('click')
      expect(wrapper.emitted('cancel')).toBeTruthy()
      expect(wrapper.emitted('cancel')![0]).toEqual([77])
    })
  })
})
