import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { createReservation } from '@/api/modules/reservation'
import type { ReservationCreateParams } from '@/api/types/reservation'
import { useMessage } from 'naive-ui'

export function useReservation() {
  const router = useRouter()
  const message = useMessage()
  const submitting = ref(false)

  async function submit(params: ReservationCreateParams) {
    submitting.value = true
    try {
      await createReservation(params)
      message.success('预约提交成功，请等待审核')
      router.push('/my-reservations')
    } catch (error) {
      message.error(error instanceof Error ? error.message : '预约失败')
    } finally {
      submitting.value = false
    }
  }

  return { submit, submitting }
}
