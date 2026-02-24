import type { RouteRecordRaw } from 'vue-router'
import { ROLE_STUDENT, ROLE_TEACHER } from '@/constants/roles'
import { SCROLL_MODE } from '@/constants/scroll'

const studentRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layouts/StudentLayout.vue'),
    meta: { requiresAuth: true, roles: [ROLE_STUDENT, ROLE_TEACHER], scrollMode: SCROLL_MODE.WINDOW_SCROLL },
    children: [
      {
        path: '',
        redirect: '/dashboard',
      },
      {
        path: 'dashboard',
        name: 'StudentDashboard',
        component: () => import('@/views/dashboard/StudentDashboard.vue'),
        meta: { title: '我的面板' },
      },
      {
        path: 'labs',
        name: 'StudentLabList',
        component: () => import('@/views/lab/LabListView.vue'),
        meta: { title: '实验室列表' },
      },
      {
        path: 'labs/:id',
        name: 'StudentLabDetail',
        component: () => import('@/views/lab/LabDetailView.vue'),
        meta: { title: '实验室详情' },
      },
      {
        path: 'equipment',
        name: 'StudentEquipmentList',
        component: () => import('@/views/equipment/EquipmentListView.vue'),
        meta: { title: '设备列表' },
      },
      {
        path: 'equipment/:id',
        name: 'StudentEquipmentDetail',
        component: () => import('@/views/equipment/EquipmentDetailView.vue'),
        meta: { title: '设备详情' },
      },
      {
        path: 'reservation/:equipmentId',
        name: 'ReservationCalendar',
        component: () => import('@/views/reservation/ReservationCalendarView.vue'),
        meta: { title: '预约设备' },
      },
      {
        path: 'reservation/submit',
        name: 'ReservationForm',
        component: () => import('@/views/reservation/ReservationFormView.vue'),
        meta: { title: '提交预约' },
      },
      {
        path: 'my-reservations',
        name: 'MyReservations',
        component: () => import('@/views/reservation/MyReservationsView.vue'),
        meta: { title: '我的预约' },
      },
      {
        path: 'my-reservations/:id',
        name: 'StudentOrderDetail',
        component: () => import('@/views/review/OrderDetailView.vue'),
        meta: { title: '预约详情' },
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/user/UserProfileView.vue'),
        meta: { title: '个人中心' },
      },
      {
        path: 'notifications',
        name: 'StudentNotifications',
        component: () => import('@/views/notification/NotificationsView.vue'),
        meta: { title: '消息通知' },
      },
      {
        path: 'settings',
        name: 'UserSettings',
        component: () => import('@/views/user/SettingsView.vue'),
        meta: { title: '偏好设置' },
      },
    ],
  },
]

export default studentRoutes
