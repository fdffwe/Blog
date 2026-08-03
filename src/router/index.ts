import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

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
          path: 'categories',
          name: 'CategoryList',
          component: () => import('@/views/categories/CategoryList.vue'),
          meta: { requiresAuth: true }
        },
        {
          path: 'tags',
          name: 'TagList',
          component: () => import('@/views/tags/TagList.vue'),
          meta: { requiresAuth: true }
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
  
  next()
})

export default router