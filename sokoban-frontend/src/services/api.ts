// api.ts
import axios from 'axios'
import type {
  ApiResponse,
  User,
  GameRecord,
  LevelData,
  LoginResponse,
  GameRecordResponse,
  LeaderboardResponse
} from '@/types'

const API_BASE_URL = 'http://localhost:8080/api'

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  },
  withCredentials: true // 重要：允许携带cookie
})

// 请求拦截器 - 移除手动添加header的逻辑，使用session
api.interceptors.request.use(
  (config) => {
    // 不再手动添加userId，依赖session
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 增强错误处理
api.interceptors.response.use(
  (response) => {
    const contentType = response.headers['content-type']
    if (contentType && contentType.includes('application/json')) {
      return response
    } else {
      console.error('接收到非JSON响应:', response)
      throw new Error('服务器返回了非JSON格式的响应')
    }
  },
  (error) => {
    console.error('API请求错误:', error)
    if (error.response?.status === 401) {
      // 清除本地存储的登录状态
      localStorage.removeItem('user')
      localStorage.removeItem('isLoggedIn')
      // 跳转到登录页
      if (window.location.pathname !== '/') {
        window.location.href = '/'
      }
    }
    return Promise.reject(error)
  }
)

export const apiService = {
  // 认证相关
  quickLogin: async (username: string) => {
    const response = await api.post<LoginResponse>('/quick-login', { username })
    return response.data
  },

  logout: async () => {
    const response = await api.post<ApiResponse>('/logout')
    return response.data
  },

  // 检查登录状态
  checkAuth: async () => {
    const response = await api.post<ApiResponse>('/check-aut')
    return response.data
  },

  // 通过id找用户
  getUserProgressById: async (userId: number) => {
    const response = await api.get(`/game/progress/${userId}`)
    return response.data // 返回后端 data（{ success: true, user: { id, username, totalGamesPlayed } }）
  },

  // 游戏记录相关
  saveGameRecord: (data: {
    level: number;
    mode: string;
    moves: number;
    timeSpent: number;
    completed: boolean;
  }) => api.post<GameRecordResponse>('/game/record', data),

  // 获取用户进度
  getUserProgress: () =>
    api.get<ApiResponse>('/game/progress'),

  // 获取用户游戏记录
  getUserRecords: () =>
    api.get<ApiResponse>('/game/records'),

  // 获取排行榜
  getLeaderboard: (level: number) =>
    api.get<LeaderboardResponse>(`/game/leaderboard/${level}`),

  // 重置进度
  resetProgress: () =>
    api.post<ApiResponse>('/game/reset-progress'),

  // 关卡相关
  getLevelData: (level: number) =>
    api.get<ApiResponse<LevelData>>(`/level/${level}`)
}

export { api }
