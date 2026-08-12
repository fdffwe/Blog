import { defineStore } from 'pinia'
import { login, register, getCurrentUser } from '@/api/auth'
import type { LoginParams, RegisterParams, UserInfo, LoginResponse } from '@/types/api'
import { ElMessage } from 'element-plus'

interface AuthState {
  token: string | null
  userInfo: UserInfo | null
  isAuthenticated: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('token'),
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    isAuthenticated: !!localStorage.getItem('token')
  }),

  getters: {
    getToken: (state) => state.token,
    getUserInfo: (state) => state.userInfo,
    isLoggedIn: (state) => state.isAuthenticated
  },

  actions: {
    async loginAction(loginData: LoginParams) {
      try {
        const response = await login(loginData)
        const { token, userInfo } = response
        
        // 保存到state
        this.token = token
        this.userInfo = userInfo
        this.isAuthenticated = true
        
        // 持久化存储
        localStorage.setItem('token', token)
        localStorage.setItem('userInfo', JSON.stringify(userInfo))
        
        ElMessage.success('登录成功')
        return true
      } catch (error) {
        console.error('登录失败:', error)
        return false
      }
    },

    async registerAction(registerData: RegisterParams) {
      try {
        await register(registerData)
        ElMessage.success('注册成功，请登录')
        return true
      } catch (error) {
        console.error('注册失败:', error)
        return false
      }
    },

    async initUserInfo() {
      if (this.token && !this.userInfo) {
        try {
          const userInfo = await getCurrentUser()
          this.userInfo = userInfo
          localStorage.setItem('userInfo', JSON.stringify(userInfo))
        } catch (error) {
          console.error('获取用户信息失败:', error)
          this.logoutAction()
        }
      }
    },

    // 清除登录态（清空 store 状态与 localStorage，不弹提示）。供退出登录、401 处理、路由守卫共用
    clearAuth() {
      this.token = null
      this.userInfo = null
      this.isAuthenticated = false

      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    logoutAction() {
      this.clearAuth()
      ElMessage.success('已退出登录')
    }
  }
})