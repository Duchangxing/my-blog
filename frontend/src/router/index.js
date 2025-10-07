import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: () => import('../views/Home.vue')
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('../views/Register.vue')
    },
    {
      path: '/write',
      name: 'Write',
      component: () => import('../views/Write.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'Profile',
      component: () => import('../views/Profile.vue'),
      meta: { requiresAuth: true }
    }
  ]
})

// 导航守卫
router.beforeEach(async (to, from, next) => {
  // 获取 token
  const token = localStorage.getItem('token')
  console.log('Navigation guard - Token:', token ? 'exists' : 'not found')
  console.log('Navigating to:', to.path)
  
  // 检查是否需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      // 没有 token，重定向到登录页
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    try {
      // 使用全局 pinia 实例
      const store = useUserStore(window.$pinia)
      
      // 如果没有用户信息，尝试获取
      if (!store.user) {
        await store.fetchUserInfo()
      }
      next()
    } catch (error) {
      console.error('Failed to fetch user info:', error)
      // 清除登录状态
      const store = useUserStore(window.$pinia)
      store.logout()
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    }
  } else {
    // 不需要认证的页面
    if (token && to.path === '/login') {
      // 已登录用户访问登录页，重定向到首页
      next('/')
    } else {
      next()
    }
  }
})

export default router