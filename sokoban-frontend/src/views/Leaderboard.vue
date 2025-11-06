<template>
  <div class="leaderboard-page">
    <!-- 页面标题 -->
    <div class="page-title">排行榜</div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-indicator">
      加载中...
    </div>

    <!-- 筛选器 -->
    <div class="filters-container">
      <div class="filter-group">
        <label for="level-select">选择关卡:</label>
        <select id="level-select" v-model="selectedLevel" @change="loadLeaderboard">
          <option v-for="level in totalLevels" :key="level" :value="level">第 {{ level }} 关</option>
        </select>
      </div>
    </div>

    <!-- 排行榜内容 -->
    <div class="leaderboard-container" v-if="!loading">
      <!-- 空状态 -->
      <div v-if="leaderboardData.length === 0" class="empty-state">
        <div class="empty-icon">📊</div>
        <div class="empty-text">暂无排行榜数据</div>
        <div class="empty-subtext">成为第一个通关此关卡的玩家吧！</div>
      </div>

      <!-- 排行榜列表 -->
      <div v-else class="leaderboard-list">
        <!-- 顶部前三名 - 动态渲染 -->
        <div class="top-three" v-if="leaderboardData.length > 0">
          <!-- 第二名（如果有） -->
          <div class="podium-item second-place" v-if="leaderboardData.length >= 2">
            <div class="rank-badge">2</div>
            <div class="player-info">
              <div class="player-name">{{ leaderboardData[1].username }}</div>
              <div class="player-stats">
                <span class="stat">{{ leaderboardData[1].moves }} 步</span>
                <span class="stat">{{ formatTime(leaderboardData[1].timeSpent) }}</span>
              </div>
            </div>
          </div>

          <!-- 第一名（一定有） -->
          <div class="podium-item first-place">
            <div class="rank-badge">1</div>
            <div class="player-info">
              <div class="player-name">{{ leaderboardData[0].username }}</div>
              <div class="player-stats">
                <span class="stat">{{ leaderboardData[0].moves }} 步</span>
                <span class="stat">{{ formatTime(leaderboardData[0].timeSpent) }}</span>
              </div>
            </div>
            <div class="crown">👑</div>
          </div>

          <!-- 第三名（如果有） -->
          <div class="podium-item third-place" v-if="leaderboardData.length >= 3">
            <div class="rank-badge">3</div>
            <div class="player-info">
              <div class="player-name">{{ leaderboardData[2].username }}</div>
              <div class="player-stats">
                <span class="stat">{{ leaderboardData[2].moves }} 步</span>
                <span class="stat">{{ formatTime(leaderboardData[2].timeSpent) }}</span>
              </div>
            </div>
          </div>

          <!-- 当只有1条数据时的占位符 -->
          <div class="podium-item placeholder" v-if="leaderboardData.length === 1">
            <div class="player-info">
              <div class="player-name">虚位以待</div>
              <div class="player-stats">
                <span class="stat">??? 步</span>
                <span class="stat">??:??</span>
              </div>
            </div>
          </div>

          <!-- 当只有2条数据时的占位符 -->
          <div class="podium-item placeholder" v-if="leaderboardData.length === 2">
            <div class="player-info">
              <div class="player-name">虚位以待</div>
              <div class="player-stats">
                <span class="stat">??? 步</span>
                <span class="stat">??:??</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 其余排名列表 -->
        <div class="rankings-list" v-if="leaderboardData.length > 3">
          <div
            class="ranking-item"
            v-for="(entry, index) in leaderboardData.slice(3)"
            :key="index + 3"
            :class="{ 'current-user': entry.isCurrentUser }"
          >
            <div class="rank-number">{{ index + 4 }}</div>
            <div class="player-avatar">
              {{ getAvatar(entry.username) }}
            </div>
            <div class="player-details">
              <div class="player-name">
                {{ entry.username }}
                <span v-if="entry.isCurrentUser" class="you-badge">(你)</span>
              </div>
              <div class="player-stats">
                <div class="stat-item">
                  <span class="stat-icon">👣</span>
                  <span class="stat-value">{{ entry.moves }} 步</span>
                </div>
                <div class="stat-item">
                  <span class="stat-icon">⏱️</span>
                  <span class="stat-value">{{ formatTime(entry.timeSpent) }}</span>
                </div>
              </div>
            </div>
            <div class="completion-date" v-if="entry.playedAt">
              {{ formatDate(entry.playedAt) }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 返回按钮 -->
    <div class="back-section">
      <button @click="goBack" class="back-btn">返回</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { apiService } from '@/services/api.ts'

const router = useRouter()
const loading = ref(false)

// 筛选选项
const selectedLevel = ref(1)

// 排行榜数据
const leaderboardData = ref<any[]>([])

// 关卡总数
const totalLevels = 4

// 获取用户头像
const getAvatar = (username: string): string => {
  const avatars = ['👤', '🎮', '🌟', '⚡', '🔥', '💎', '🎯', '🏆']
  return avatars[username.length % avatars.length]
}

// 格式化时间
const formatTime = (seconds: number): string => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
}

// 格式化日期
const formatDate = (dateString: string): string => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'short', day: 'numeric' })
}

// 当前用户
interface LocalUser { username: string; id?: number }
const getCurrentUser = (): LocalUser | null => {
  try {
    const data = localStorage.getItem('user')
    if (!data) return null
    const user = JSON.parse(data)
    if (user?.username) return { username: user.username, id: user.id }
    return null
  } catch { return null }
}

// 加载排行榜
const loadLeaderboard = async (): Promise<void> => {
  try {
    loading.value = true
    const response = await apiService.getLeaderboard(selectedLevel.value)
    if (response.data.success && response.data.leaderboard) {
      const currentUser = getCurrentUser()
      leaderboardData.value = response.data.leaderboard.map((entry: any) => ({
        ...entry,
        isCurrentUser: currentUser?.username === entry.username
      }))
    } else {
      leaderboardData.value = []
    }
  } catch (error) {
    console.error('加载排行榜失败:', error)
    leaderboardData.value = []
  } finally {
    loading.value = false
  }
}

// 监听关卡变化
watch(selectedLevel, () => {
  loadLeaderboard()
})

// 返回上一页
const goBack = () => router.back()

// 初始化
onMounted(() => {
  loadLeaderboard()
})
</script>

<style scoped>
/* 原有样式保持不变，只添加占位符样式 */

.podium-item.placeholder {
  background: rgba(255, 255, 255, 0.7);
  border: 2px dashed #d4af37;
  opacity: 0.6;
}

.podium-item.placeholder .player-name {
  color: #7f8c8d;
  font-style: italic;
}

.podium-item.placeholder .player-stats .stat {
  background: rgba(0, 0, 0, 0.1);
  color: #95a5a6;
}

/* 调整前三名布局的响应式 */
@media (max-width: 768px) {
  .top-three {
    flex-direction: column;
    align-items: center;
    gap: 15px;
  }

  .podium-item {
    max-width: 250px;
    width: 100%;
    margin-bottom: 0 !important;
  }

  .first-place {
    order: 1;
  }

  .second-place {
    order: 2;
  }

  .third-place {
    order: 3;
  }

  .podium-item.placeholder {
    order: 4;
  }
}

/* 其余原有样式保持不变 */
.leaderboard-page {
  min-height: 100vh;
  padding: 20px;
  background-image:
    linear-gradient(
      rgba(0, 0, 0, 0.6),
      rgba(0, 0, 0, 0.6)
    ),
    url('../assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed;
}

.loading-indicator {
  text-align: center;
  color: #d4af37;
  font-size: 1.2rem;
  margin: 20px 0;
  padding: 10px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  display: inline-block;
  margin-left: 50%;
  transform: translateX(-50%);
}

.page-title {
  font-size: 3rem;
  color: #d4af37;
  text-align: center;
  text-shadow:
    3px 3px 0 #8b6914,
    6px 6px 0 rgba(0, 0, 0, 0.4);
  margin-bottom: 2rem;
  letter-spacing: 2px;
  padding-top: 2rem;
}

.filters-container {
  display: flex;
  justify-content: center;
  gap: 30px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.filter-group label {
  color: #d4af37;
  font-weight: bold;
  font-size: 1.1rem;
  text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
}

.filter-group select {
  padding: 10px 15px;
  border: 2px solid #d4af37;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
  color: #2c3e50;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 150px;
}

.filter-group select:focus {
  outline: none;
  box-shadow: 0 0 0 3px rgba(212, 175, 55, 0.3);
}

.leaderboard-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
}

.empty-icon {
  font-size: 4rem;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-bottom: 10px;
  font-weight: bold;
}

.empty-subtext {
  color: #7f8c8d;
  font-size: 1rem;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 40px;
  padding: 0 10px;
}

.podium-item {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  padding: 20px;
  text-align: center;
  position: relative;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease;
  flex: 1;
  max-width: 200px;
}

.podium-item:hover {
  transform: translateY(-5px);
}

.first-place {
  order: 2;
  margin-bottom: 0;
  background: linear-gradient(145deg, #ffd700, #ffed4e);
  border: 3px solid #d4af37;
  z-index: 3;
}

.second-place {
  order: 1;
  margin-bottom: 30px;
  background: linear-gradient(145deg, #c0c0c0, #e8e8e8);
  border: 3px solid #a8a8a8;
  z-index: 2;
}

.third-place {
  order: 3;
  margin-bottom: 40px;
  background: linear-gradient(145deg, #cd7f32, #e89c5d);
  border: 3px solid #b87333;
  z-index: 1;
}

.rank-badge {
  position: absolute;
  top: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 30px;
  background: #2c3e50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1rem;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.3);
}

.crown {
  position: absolute;
  top: -25px;
  right: 10px;
  font-size: 1.5rem;
  transform: rotate(20deg);
}

.player-info {
  margin-top: 10px;
}

.player-name {
  font-weight: bold;
  font-size: 1.1rem;
  color: #2c3e50;
  margin-bottom: 8px;
  word-break: break-word;
}

.player-stats {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.stat {
  font-size: 0.9rem;
  color: #7f8c8d;
  padding: 3px 8px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

.rankings-list {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
}

.ranking-item {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  transition: background-color 0.3s ease;
}

.ranking-item:last-child {
  border-bottom: none;
}

.ranking-item:hover {
  background: rgba(212, 175, 55, 0.1);
}

.ranking-item.current-user {
  background: rgba(52, 152, 219, 0.15);
  border-left: 4px solid #3498db;
}

.rank-number {
  font-size: 1.3rem;
  font-weight: bold;
  color: #2c3e50;
  width: 40px;
  text-align: center;
}

.player-avatar {
  font-size: 1.8rem;
  margin: 0 15px;
  width: 40px;
  text-align: center;
}

.player-details {
  flex: 1;
}

.player-name {
  font-weight: bold;
  font-size: 1.1rem;
  color: #2c3e50;
  margin-bottom: 5px;
  display: flex;
  align-items: center;
}

.you-badge {
  background: #3498db;
  color: white;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 0.8rem;
  margin-left: 8px;
}

.player-stats {
  display: flex;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.9rem;
  color: #7f8c8d;
}

.stat-icon {
  font-size: 0.9rem;
}

.stat-value {
  font-weight: 500;
}

.completion-date {
  color: #95a5a6;
  font-size: 0.8rem;
  text-align: right;
  min-width: 100px;
}

.back-section {
  text-align: center;
  margin-top: 20px;
  padding-bottom: 40px;
}

.back-btn {
  padding: 12px 24px;
  background: linear-gradient(145deg, #3498db, #2980b9);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s ease;
  box-shadow:
    0 4px 0 #8b6914,
    0 6px 10px rgba(0, 0, 0, 0.3);
}

.back-btn:hover {
  transform: translateY(-2px);
  box-shadow:
    0 6px 0 #8b6914,
    0 8px 15px rgba(0, 0, 0, 0.4);
}

.back-btn:active {
  transform: translateY(2px);
  box-shadow:
    0 2px 0 #8b6914,
    0 4px 8px rgba(0, 0, 0, 0.3);
}

@media (max-width: 480px) {
  .page-title {
    font-size: 1.8rem;
  }

  .leaderboard-container {
    padding: 0 10px 30px;
  }

  .ranking-item {
    flex-wrap: wrap;
  }

  .player-details {
    flex-basis: calc(100% - 100px);
  }
}

.leaderboard-page * {
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}

.podium-item, .ranking-item, .empty-state {
  image-rendering: pixelated;
}
</style>
