// stores/auth.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { apiService } from '@/services/api'
import type { User } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const isLoggedIn = ref(false)
  const loading = ref(false)

  // 初始化登录状态
  const initializeAuth = async () => {
    try {
      // 检查本地存储或 session 中的登录状态
      const token = localStorage.getItem('token')
      if (token) {
        // 如果有 token，验证用户状态
        const response = await apiService.checkAuth()
        if (response.data.success) {
          user.value = response.data.user
        } else {
          // 清除无效的 token
          localStorage.removeItem('token')
          user.value = null
        }
      }
    } catch (error) {
      console.error('初始化认证失败:', error)
      user.value = null
    }
  }

  // 检查认证状态
  const checkAuthStatus = async () => {
    try {
      const response = await apiService.checkAuth()
      if (response.data.success) {
        isLoggedIn.value = true
        return true
      }
    } catch (error) {
      console.error('认证检查失败:', error)
      logout()
    }
    return false
  }

  // 快速登录
  const quickLogin = async (username: string) => {
    loading.value = true
    try {
      const response = await apiService.quickLogin(username)
      const { success, user } = response

      if (success && user) {
        localStorage.setItem('user', JSON.stringify(user)) // { id, username }
        localStorage.setItem('isLoggedIn', 'true')

        return true
      }

      return false
    } catch (error: any) {
      console.error('登录失败:', error)
      throw new Error(error.response?.data?.message || '登录失败')
    } finally {
      loading.value = false
    }
  }

  // 登出
  const logout = async () => {
    try {
      await apiService.logout()
    } catch (error) {
      console.error('登出请求失败:', error)
    } finally {
      user.value = null
      isLoggedIn.value = false
      localStorage.removeItem('user')
      localStorage.removeItem('isLoggedIn')
      localStorage.removeItem('gameProgress')
    }
  }

  return {
    user,
    isLoggedIn,
    loading,
    initializeAuth,
    checkAuthStatus,
    quickLogin,
    logout
  }
})
