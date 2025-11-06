<template>
  <div class="levels-page">
    <!-- 页面标题 -->
    <div class="page-title">关卡选择</div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-indicator">
      加载中...
    </div>

    <!-- 关卡网格 -->
    <div class="levels-grid">
      <div
        class="level-card"
        v-for="level in totalLevels"
        :key="level"
        :class="getLevelStatus(level)"
        @click="startLevel(level)"
      >
        <div class="level-number">第 {{ level }} 关</div>
        <div class="level-title">{{ getLevelTitle(level) }}</div>
        <div class="level-status">
          <span v-if="getLevelStatus(level) === 'completed'">✅ 已完成</span>
          <span v-else-if="getLevelStatus(level) === 'in-progress'">🎮 进行中</span>
          <span v-else>🔒 未开始</span>
        </div>
        <div class="level-stats" v-if="getLevelStatus(level) === 'completed'">
        </div>
        <div class="level-preview" v-if="getLevelStatus(level) !== 'locked'">
          {{ getLevelDescription(level) }}
        </div>
      </div>
    </div>

    <!-- 重置进度按钮 -->
    <div class="reset-section">
      <button @click="goToLeaderboard" class="reset-btn">查看排行榜</button>
      <button @click="goToLogin" class="reset-btn">返回登陆</button>
      <button @click="resetProgress" class="reset-btn">重置游戏进度</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted} from 'vue'
import { useRouter } from 'vue-router'
import { apiService } from '@/services/api'

const router = useRouter()
const totalLevels = 4
const isLoggedIn = ref(false)

const gameProgress = ref({
  currentLevel: 1,
  completedLevels: [] as number[],
  levelStats: {} as Record<number, { moves: number; time: string; completed: boolean }>
})

// 关卡标题和描述
const levelInfo = [
  { id: 1, title: '经典推箱', description: '推动箱子到目标点', mode: 'push' },
  { id: 2, title: '子箱推', description: '拉动身后的箱子移动', mode: 'pull' },
  { id: 3, title: '换箱子', description: '与箱子交换位置', mode: 'swap' },
  { id: 4, title: '换位思考', description: '玩家变成箱子移动到终点', mode: 'playerAsBox' }
]

// 格式化时间
const formatTime = (seconds: number): string => {
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`
}

// 修复：简化进度加载，只从本地存储加载
const loadProgress = (): void => {
  try {
    const savedProgress = localStorage.getItem('gameProgress')
    console.log('从本地存储加载进度:', savedProgress)

    if (savedProgress) {
      const parsedProgress = JSON.parse(savedProgress)

      // 转换 levelStats 中的时间格式
      const convertedLevelStats: Record<number, { moves: number; time: string; completed: boolean }> = {}
      if (parsedProgress.levelStats) {
        Object.entries(parsedProgress.levelStats).forEach(([level, stats]: [string, any]) => {
          convertedLevelStats[parseInt(level)] = {
            moves: stats.moves || 0,
            time: formatTime(stats.timeSpent || 0),
            completed: stats.completed || false
          }
        })
      }

      gameProgress.value = {
        currentLevel: parsedProgress.currentLevel || 1,
        completedLevels: parsedProgress.completedLevels || [],
        levelStats: convertedLevelStats
      }

      console.log('加载后的游戏进度:', gameProgress.value)
    } else {
      // 初始化默认进度
      initializeDefaultProgress()
    }
  } catch (error) {
    console.error('加载进度失败:', error)
    initializeDefaultProgress()
  }
}

// 初始化默认进度
const initializeDefaultProgress = () => {
  const defaultProgress = {
    currentLevel: 1,
    completedLevels: [],
    levelStats: {}
  }
  gameProgress.value = defaultProgress
  localStorage.setItem('gameProgress', JSON.stringify(defaultProgress))
  console.log('初始化默认游戏进度')
}

// 开始关卡
const startLevel = async (level: number) => {
  if (!isLoggedIn.value) {
    alert('请先登录后再开始游戏')
    router.push('/')
    return
  }

  const status = getLevelStatus(level)
  console.log(`关卡 ${level} 状态:`, status)

  if (status !== 'locked') {
    router.push(`/game?level=${level}`)
  } else {
    alert('该关卡尚未解锁！')
  }
}

// 获取关卡状态
const getLevelStatus = (level: number): string => {
  if (!gameProgress.value) {
    return level === 1 ? 'in-progress' : 'locked'
  }

  if (gameProgress.value.completedLevels.includes(level)) {
    return 'completed'
  } else if (level <= gameProgress.value.currentLevel) {
    return 'in-progress'
  } else {
    return 'locked'
  }
}

// 获取关卡标题
const getLevelTitle = (level: number): string => {
  const info = levelInfo.find(info => info.id === level)
  return info ? info.title : `关卡 ${level}`
}

// 获取关卡描述
const getLevelDescription = (level: number): string => {
  const info = levelInfo.find(info => info.id === level)
  return info ? info.description : '探索新的推箱玩法'
}

// 获取关卡统计信息
const getLevelStats = (level: number) => {
  return gameProgress.value.levelStats[level] || { moves: 0, time: '0:00' }
}

// 重置游戏进度
const resetProgress = async () => {
  if (!isLoggedIn.value) {
    alert('请先登录后再操作')
    return
  }

  if (confirm('确定要重置所有游戏进度吗？这将清除所有关卡记录。')) {
    initializeDefaultProgress()
    alert('游戏进度已重置！')
  }
}

const goToLeaderboard = () => {
  if (!isLoggedIn.value) {
    alert('请先登录后再查看排行榜')
    router.push('/')
    return
  }
  router.push('/leaderboard')
}

const goToLogin = () => {
  router.push('/')
}

// 初始化
onMounted(async () => {
  const storedLogin = localStorage.getItem('isLoggedIn')
  isLoggedIn.value = storedLogin === 'true'

  console.log('Levels 页面初始化，本地登录状态:', isLoggedIn.value)

  if (!isLoggedIn.value) {
    console.log('未登录，跳回登录页')
    router.push('/')
    return
  }

  // 从 localStorage 获取 user id
  const userDataStr = localStorage.getItem('user')
  if (!userDataStr) {
    console.warn('本地没有 user 数据，尝试回到登录页')
    router.push('/')
    return
  }

  const user = JSON.parse(userDataStr) as { id?: number; username?: string; totalGamesPlayed?: number }
  const userId = user.id

  if (!userId) {
    console.warn('userId 不存在，回到登录页')
    router.push('/')
    return
  }

  try {
    // 向后端请求，获得最新的 totalGamesPlayed
    const resp = await apiService.getUserProgressById(userId)
    // resp 期望是 { success: true, user: { id, username, totalGamesPlayed } }
    console.log('后端返回的 progressById:', resp)

    let totalGamesPlayed = 0
    if (resp) {
      // 两种防护写法：兼容 resp.user 或 resp.data.user
      const userFromResp = resp.user ?? resp.data?.user
      if (userFromResp && typeof userFromResp.totalGamesPlayed === 'number') {
        totalGamesPlayed = userFromResp.totalGamesPlayed
      }
    }

    // 计算解锁到第几关 (n + 1)，并限制在 [1, totalLevels]
    const unlocked = Math.min(Math.max(totalGamesPlayed + 1, 1), totalLevels)
    console.log(`用户已通关 ${totalGamesPlayed} 关，解锁至第 ${unlocked} 关`)

    // 更新 gameProgress
    gameProgress.value.currentLevel = unlocked
    gameProgress.value.completedLevels = Array.from({ length: totalGamesPlayed }, (_, i) => i + 1)

    const savedProgress = {
      currentLevel: gameProgress.value.currentLevel,
      completedLevels: gameProgress.value.completedLevels,
      levelStats: gameProgress.value.levelStats
    }
    localStorage.setItem('gameProgress', JSON.stringify(savedProgress))

  } catch (error) {
    console.error('请求用户进度失败，使用本地进度作为回退：', error)
    loadProgress()
  }
})
</script>

<style scoped>
.levels-page {
  min-height: 100vh;
  padding: 20px;
  /* 使用与登录页相同的背景，但变淡 */
  background-image:
    linear-gradient(
      rgba(0, 0, 0, 0.6), /* 深色遮罩让背景变淡 */
      rgba(0, 0, 0, 0.6)
    ),
    url('../assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-attachment: fixed; /* 背景固定，滚动时不动 */
}

/* 加载指示器 */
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

/* 页面标题 */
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

/* 关卡网格布局 */
.levels-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 25px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

/* 关卡卡片基础样式 */
.level-card {
  background: rgba(255, 255, 255, 0.95);
  padding: 25px 20px;
  border-radius: 15px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 3px solid transparent;
  box-shadow:
    0 8px 20px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
}

/* 进行中关卡的特殊样式 */
.level-card.in-progress {
  border-color: #3498db;
  background: rgba(52, 152, 219, 0.1);
  box-shadow:
    0 8px 25px rgba(52, 152, 219, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

.level-card.in-progress::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(52, 152, 219, 0.2),
    transparent
  );
  animation: shimmer 2s infinite;
}

/* 已完成关卡的特殊样式 */
.level-card.completed {
  border-color: #27ae60;
  background: rgba(39, 174, 96, 0.1);
  box-shadow:
    0 8px 25px rgba(39, 174, 96, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

/* 锁定关卡的特殊样式 */
.level-card.locked {
  border-color: #95a5a6;
  background: rgba(149, 165, 166, 0.1);
  cursor: not-allowed;
  opacity: 0.7;
  filter: grayscale(0.5);
}

/* 可点击关卡的悬停效果 */
.level-card:not(.locked):hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow:
    0 15px 30px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

.level-card.in-progress:hover {
  box-shadow:
    0 15px 30px rgba(52, 152, 219, 0.5),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

.level-card.completed:hover {
  box-shadow:
    0 15px 30px rgba(39, 174, 96, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

/* 关卡编号 */
.level-number {
  font-size: 1.5rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 8px;
  text-shadow: 1px 1px 0 rgba(255, 255, 255, 0.5);
}

/* 关卡标题 */
.level-title {
  font-size: 1.2rem;
  font-weight: bold;
  color: #3498db;
  margin-bottom: 8px;
}

/* 关卡状态 */
.level-status {
  font-size: 1rem;
  margin-bottom: 15px;
  padding: 8px 12px;
  border-radius: 8px;
  display: inline-block;
}

.level-card.in-progress .level-status {
  background: rgba(52, 152, 219, 0.2);
  color: #2980b9;
}

.level-card.completed .level-status {
  background: rgba(39, 174, 96, 0.2);
  color: #27ae60;
}

.level-card.locked .level-status {
  background: rgba(149, 165, 166, 0.2);
  color: #7f8c8d;
}

/* 关卡统计信息 */
.level-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 15px;
  font-size: 0.9rem;
  color: #7f8c8d;
}

.stat {
  padding: 4px 8px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 4px;
}

/* 关卡预览区域 */
.level-preview {
  height: 60px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 8px;
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #7f8c8d;
  font-size: 0.9rem;
  border: 2px dashed rgba(0, 0, 0, 0.1);
  padding: 0 10px;
  text-align: center;
}

/* 重置进度区域 */
.reset-section {
  text-align: center;
  margin-top: 20px;
  padding-bottom: 40px;
}

.reset-btn {
  padding: 12px 24px;
  background: linear-gradient(145deg, #e74c3c, #c0392b);
  color: white;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s ease;
  margin: 10px;
  box-shadow:
    0 4px 0 #8b6914,
    0 6px 10px rgba(0, 0, 0, 0.3);
}

.reset-btn:hover {
  transform: translateY(-2px);
  box-shadow:
    0 6px 0 #8b6914,
    0 8px 15px rgba(0, 0, 0, 0.4);
}

.reset-btn:active {
  transform: translateY(2px);
  box-shadow:
    0 2px 0 #8b6914,
    0 4px 8px rgba(0, 0, 0, 0.3);
}

/* 闪烁动画 */
@keyframes shimmer {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 2.2rem;
    padding-top: 1rem;
    margin-bottom: 1.5rem;
  }

  .levels-grid {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 20px;
    padding: 0 15px 30px;
  }

  .level-card {
    padding: 20px 15px;
  }

  .level-number {
    font-size: 1.3rem;
  }

  .level-title {
    font-size: 1.1rem;
  }

  .level-status {
    font-size: 0.9rem;
  }
}

@media (max-width: 480px) {
  .page-title {
    font-size: 1.8rem;
  }

  .levels-grid {
    grid-template-columns: 1fr;
    max-width: 300px;
  }

  .level-card {
    padding: 18px 15px;
  }

  .level-card:not(.locked):hover {
    transform: translateY(-5px) scale(1.01);
  }
}

/* 像素风格增强 */
.levels-page * {
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}

.level-card {
  image-rendering: pixelated;
}
</style>
