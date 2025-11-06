// router/guards.ts
import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export const authGuard = async (
  to: RouteLocationNormalized,
  from: RouteLocationNormalized,
  next: NavigationGuardNext
): Promise<void> => {
  const authStore = useAuthStore()

  // 不需要认证的页面
  const publicPages = ['/']
  const authRequired = !publicPages.includes(to.path)

  try {
    const storedLogin = localStorage.getItem('isLoggedIn') === 'true'
    const storedUser = localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null

    // 如果 store 未初始化，但 localStorage 有数据，则恢复状态
    if (!authStore.isLoggedIn && storedLogin && storedUser) {
      await authStore.initializeAuth()
    }

    // 判断是否需要登录
    if (authRequired && !storedLogin) {
      console.log('需要登录，跳转到登录页')
      next('/')
    } else {
      next()
    }
  } catch (error) {
    console.error('路由守卫错误:', error)
    // 发生错误时，跳转到登录页
    if (authRequired) {
      next('/')
    } else {
      next()
    }
  }
}
