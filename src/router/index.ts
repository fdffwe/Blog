import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { isTokenExpired } from '@/utils/token'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login',
      meta: { requiresAuth: false }
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
      meta: { requiresAuth: false, guestOnly: true }
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
      meta: { requiresAuth: false, guestOnly: true }
    },
    {
      path: '/dashboard',
      name: 'Dashboard',
      component: () => import('@/views/Dashboard.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          redirect: '/dashboard/posts'
        },
        {
          path: 'posts',
          name: 'PostList',
          component: () => import('@/views/posts/PostList.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'posts/create',
          name: 'PostCreate',
          component: () => import('@/views/posts/PostCreate.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'posts/edit/:id',
          name: 'PostEdit',
          component: () => import('@/views/posts/PostEdit.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'posts/detail/:id',
          name: 'PostDetail',
          component: () => import('@/views/posts/PostDetail.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'categories',
          name: 'CategoryList',
          component: () => import('@/views/categories/CategoryList.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'tags',
          name: 'TagList',
          component: () => import('@/views/tags/TagList.vue'),
          meta: { requiresAuth: true, requiresAdmin: true }
        },
        {
          path: 'profile',
          name: 'Profile',
          component: () => import('@/views/Profile.vue'),
          meta: { requiresAuth: true }
        }
      ]
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  // token 已过期：先清理登录态，避免带无效 token 进入页面触发 401 弹窗循环
  if (authStore.token && isTokenExpired(authStore.token)) {
    authStore.clearAuth()
  }

  // 初始化用户信息
  if (authStore.token && !authStore.userInfo) {
    authStore.initUserInfo()
  }

  const isAuthenticated = authStore.isAuthenticated
  
  // 需要认证的页面
  if (to.meta.requiresAuth && !isAuthenticated) {
    next('/login')
    return
  }
  
  // 只允许游客访问的页面（登录、注册）
  if (to.meta.guestOnly && isAuthenticated) {
    next('/dashboard')
    return
  }

  // 需要管理员权限的页面
  if (to.meta.requiresAdmin && authStore.userInfo?.role !== 1) {
    next('/dashboard/posts')
    return
  }

  next()
})

export default router