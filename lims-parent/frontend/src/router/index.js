import { createRouter, createWebHashHistory } from 'vue-router'
import { useAuthStore } from '@/store/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'Monitor' },
      },
      {
        path: 'sys/user',
        name: 'SysUser',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'User', permission: 'sys:user:list' },
      },
      {
        path: 'sys/role',
        name: 'SysRole',
        component: () => import('@/views/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled', permission: 'sys:role:list' },
      },
      {
        path: 'sys/menu',
        name: 'SysMenu',
        component: () => import('@/views/menu/index.vue'),
        meta: { title: '菜单权限', icon: 'Menu', permission: 'sys:menu:list' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

// Navigation guard
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth !== false && !authStore.token) {
    next('/login')
    return
  }

  if (to.path === '/login' && authStore.token) {
    next('/dashboard')
    return
  }

  next()
})

export default router