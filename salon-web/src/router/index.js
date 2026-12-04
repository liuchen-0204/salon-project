import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  // ========= 公共路由 =========
  { path: '/', name: 'home', component: () => import('@/views/HomeView.vue') },
  { path: '/stylists', name: 'stylists', component: () => import('@/views/StylistsView.vue') },
  { path: '/stylists/:id', name: 'stylist-detail', component: () => import('@/views/StylistDetailView.vue') },
  { path: '/works', name: 'works', component: () => import('@/views/WorksView.vue') },
  { path: '/search', name: 'search', component: () => import('@/views/SearchView.vue') },
  { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue') },
  { path: '/register', name: 'register', component: () => import('@/views/RegisterView.vue') },

  // ========= 需登录（三角色皆可） =========
  { path: '/recommend', name: 'recommend', component: () => import('@/views/RecommendView.vue'), meta: { requiresAuth: true } },
  { path: '/booking/:stylistId', name: 'booking', component: () => import('@/views/BookingView.vue'), meta: { requiresAuth: true, roles: [0] } },
  { path: '/appointments', name: 'appointments', component: () => import('@/views/AppointmentsView.vue'), meta: { requiresAuth: true } },

  // ========= 角色专属 =========
  { path: '/stylist/dashboard', name: 'stylist-dashboard', component: () => import('@/views/StylistDashboard.vue'), meta: { requiresAuth: true, roles: [1] } },
  { path: '/admin', name: 'admin', component: () => import('@/views/AdminDashboard.vue'), meta: { requiresAuth: true, roles: [2] } },

  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('@/views/NotFoundView.vue') }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

const roleHome = (role) => {
  if (role === 2) return '/admin'
  if (role === 1) return '/stylist/dashboard'
  return '/'
}

/**
 * 全局路由守卫
 *   1) 未登录访问 requiresAuth → 跳 /login
 *   2) 发型师 / 管理员只保留各自工作台，其余页面一律回工作台
 *   3) 已登录访问但角色不匹配 → 回各角色首页并提示
 */
router.beforeEach((to) => {
  const auth = useAuthStore()
  const role = auth.user?.role

  if (auth.token && (to.name === 'login' || to.name === 'register')) {
    return { path: roleHome(role) }
  }

  if (!auth.token) {
    if (to.meta.requiresAuth) {
      return { name: 'login', query: { redirect: to.fullPath } }
    }
    return true
  }

  // 发型师 / 管理员使用独立后台，不开放顾客端页面
  if (role === 1 && to.name !== 'stylist-dashboard') {
    return { path: '/stylist/dashboard' }
  }
  if (role === 2 && to.name !== 'admin') {
    return { path: '/admin' }
  }

  if (to.meta.roles && !to.meta.roles.includes(role)) {
    alert('您当前的账号无权访问此页面')
    return { path: roleHome(role) }
  }
  return true
})

export default router
