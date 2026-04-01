import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Layout from '@/layout/index.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { title: '登录' }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Layout,
    meta: { title: '仪表盘', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'DashboardHome',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true }
      }
    ]
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: Layout,
    meta: { title: '用户管理', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'UserList',
        component: () => import('@/views/UserManagement.vue'),
        meta: { title: '用户列表', requiresAuth: true }
      }
    ]
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Layout,
    meta: { title: '个人信息', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'ProfileInfo',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人信息', requiresAuth: true }
      }
    ]
  },
  {
    path: '/windows',
    name: 'WindowManagement',
    component: Layout,
    meta: { title: '窗口管理', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'WindowList',
        component: () => import('@/views/WindowManagement.vue'),
        meta: { title: '窗口列表', requiresAuth: true }
      }
    ]
  },
  {
    path: '/payment-refund',
    name: 'PaymentRefundManagement',
    component: Layout,
    meta: { title: '缴退费管理', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'PaymentRefundList',
        component: () => import('@/views/PaymentRefundManagement.vue'),
        meta: { title: '缴退费列表', requiresAuth: true }
      }
    ]
  },
  {
    path: '/appointment',
    name: 'AppointmentManagement',
    component: Layout,
    meta: { title: '预约管理', requiresAuth: true },
    children: [
      {
        path: '',
        name: 'AppointmentList',
        component: () => import('@/views/AppointmentManagement.vue'),
        meta: { title: '预约列表', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth) {
    if (token) {
      next()
    } else {
      next('/login')
    }
  } else {
    if (to.path === '/login' && token) {
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router