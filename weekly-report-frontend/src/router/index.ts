import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'Login', component: () => import('@/views/LoginView.vue'), meta: { guest: true } },
    {
      path: '/',
      component: () => import('@/layouts/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'Dashboard', component: () => import('@/views/DashboardView.vue'), meta: { permission: 'dashboard' } },
        { path: 'recipients', name: 'Recipients', component: () => import('@/views/RecipientsView.vue'), meta: { permission: 'recipient' } },
        { path: 'groups', name: 'Groups', component: () => import('@/views/GroupsView.vue'), meta: { permission: 'group' } },
        { path: 'senders', name: 'Senders', component: () => import('@/views/SendersView.vue'), meta: { permission: 'sender' } },
        { path: 'schedule', name: 'Schedule', component: () => import('@/views/ScheduleView.vue'), meta: { permission: 'schedule' } },
        { path: 'chat', name: 'Chat', component: () => import('@/views/ChatView.vue'), meta: { permission: 'dashboard' } },
        { path: 'system/users', name: 'Users', component: () => import('@/views/UsersView.vue'), meta: { permission: 'user:list' } },
        { path: 'system/roles', name: 'Roles', component: () => import('@/views/RolesView.vue'), meta: { permission: 'role:list' } }
      ]
    }
  ]
})

router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  const logged = !!userStore.token
  if (to.meta.requiresAuth && !logged) {
    next({ name: 'Login' })
  } else if (to.meta.guest && logged) {
    next({ name: 'Dashboard' })
  } else if (
    to.meta.permission &&
    logged &&
    !userStore.hasPermission(to.meta.permission as string) &&
    to.name !== 'Dashboard'
  ) {
    // 无权限访问其他页面时，统一回到工作台
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
