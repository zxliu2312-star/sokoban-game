<template>
  <div class="game-container">
    <!-- 游戏头部信息 -->
    <div class="game-header">
      <div class="page-title">推"裤衩"物语</div>
      <div class="game-info">
        <div class="level-info">第 {{ currentLevel }} 关 - {{ currentMode.name }}</div>
        <div class="stats">
          <span class="stat">移动: {{ moves }}</span>
          <span class="stat">时间: {{ formattedTime }}</span>
        </div>
      </div>
    </div>

    <!-- 游戏地图 -->
    <div class="game-board">
      <div
        v-for="(row, y) in terrainMap"
        :key="y"
        class="row"
      >
        <div
          v-for="(cell, x) in row"
          :key="x"
          :class="['tile', `terrain-${cell}`, { 'has-element': hasElement(x, y) }]"
          @click="handleTileClick(x, y)"
        >
          <!-- 地形基础层 -->
          <div class="terrain-base"></div>

          <!-- 元素层：玩家、箱子、终点 -->
          <div v-if="playerPosition.x === x && playerPosition.y === y"
               class="element player">
          </div>
          <div v-else-if="isBox(x, y)"
               class="element box"
               :class="{ 'on-target': isBoxOnTarget(x, y) }">
          </div>
          <div v-else-if="isTarget(x, y)" class="element target"></div>

          <!-- 网格调试线 -->
          <div class="grid-debug" v-if="showGrid">({{x}},{{y}})</div>
        </div>
      </div>
    </div>

    <!-- 游戏控制按钮 -->
    <div class="game-controls">
      <button @click="resetLevel" class="control-btn">重置关卡</button>
      <button @click="undoMove" class="control-btn" :disabled="moveHistory.length === 0">撤销</button>
      <button @click="changeMode" class="control-btn" v-if="currentLevel > 1">切换模式</button>
      <button @click="toggleGrid" class="control-btn">{{ showGrid ? '隐藏网格' : '显示网格' }}</button>
      <router-link to="/levels" class="control-btn back-btn">返回选关</router-link>
    </div>

    <!-- 胜利弹窗 -->
    <div v-if="showWin" class="win-overlay">
      <div class="win-modal">
        <div class="win-title">🎉 关卡完成！</div>
        <div class="win-stats">
          <div class="stat-item">
            <span class="stat-label">移动步数:</span>
            <span class="stat-value">{{ moves }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">用时:</span>
            <span class="stat-value">{{ formattedTime }}</span>
          </div>
        </div>
        <div class="win-actions">
          <button @click="replayLevel" class="win-btn">重玩一次</button>
          <button @click="backToLevel" class="win-btn">返回选关</button>
          <button @click="nextLevel" class="win-btn primary">下一关</button>
        </div>
      </div>
    </div>

    <!-- 操作提示 -->
    <div class="hints">
      <div class="hint">使用 WASD 或方向键移动</div>
      <div class="hint">当前模式: {{ currentMode.description }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { apiService } from '@/services/api.ts'

const route = useRoute()
const router = useRouter()

// 游戏状态
const currentLevel = ref(1)
const moves = ref(0)
const time = ref(0)
const timer = ref<number | null>(null)
const showWin = ref(false)
const showGrid = ref(false)
const moveHistory = ref<Array<{player: {x: number, y: number}, boxes: Array<{x: number, y: number}>}>>([])

// 游戏模式
const currentMode = ref({
  id: 'push',
  name: '经典推箱',
  description: '推动前方的箱子前进'
})

const availableModes = [
  { id: 'push', name: '经典推箱', description: '推动前方的箱子前进' },
  { id: 'pull', name: '子箱推', description: '拉动身后的箱子移动' },
  { id: 'swap', name: '换箱子', description: '与箱子交换位置' },
  { id: 'playerAsBox', name: '换位思考', description: '玩家变成箱子，移动到终点获胜' }
]

// 关卡数据
const levels = [
  {
    terrainMap: [
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 2, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 2, 1, 2, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 2, 2, 1, 1, 1, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 2, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 2, 0, 0],
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
    ],
    playerPosition: { x: 4, y: 3 },
    boxes: [{ x: 6, y: 3 }],
    targets: [{ x: 10, y: 3 }],
    mode: 'push'
  },
  {
    terrainMap: [
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 2, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 1, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 2, 1, 2, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 2, 2, 1, 1, 2, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 2, 0, 0],
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
    ],
    playerPosition: { x: 4, y: 3 },
    boxes: [{ x: 6, y: 3 }],
    targets: [{ x: 10, y: 3 }],
    mode: 'pull'
  },
  {
    terrainMap: [
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 2, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 2, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 2, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 2, 0, 0],
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
    ],
    playerPosition: { x: 4, y: 3 },
    boxes: [{ x: 6, y: 3 }],
    targets: [{ x: 10, y: 3 }],
    mode: 'swap'
  },
  {
    terrainMap: [
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
      [0, 0, 2, 2, 2, 1, 1, 2, 2, 2, 2, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 2, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 1, 1, 1, 1, 1, 2, 2, 1, 1, 1, 2, 2, 0, 0],
      [0, 0, 2, 2, 1, 1, 1, 1, 2, 2, 2, 1, 2, 2, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 2, 2, 1, 1, 1, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 1, 1, 1, 1, 1, 1, 2, 1, 2, 0, 0],
      [0, 0, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 1, 1, 2, 0, 0],
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
    ],
    playerPosition: { x: 4, y: 3 },
    boxes: [{ x: 6, y: 3 }],
    targets: [{ x: 10, y: 3 }],
    mode: 'playerAsBox'
  }
]

// 当前关卡数据
const terrainMap = ref<number[][]>([])
const playerPosition = ref({ x: 0, y: 0 })
const boxes = ref<Array<{x: number, y: number}>>([])
const targets = ref<Array<{x: number, y: number}>>([])

// 加载关卡数据
const loadLevel = (level: number) => {
  const levelIndex = Math.min(level - 1, levels.length - 1)
  const levelData = levels[levelIndex]

  // 深拷贝关卡数据
  terrainMap.value = JSON.parse(JSON.stringify(levelData.terrainMap))
  playerPosition.value = { ...levelData.playerPosition }
  boxes.value = JSON.parse(JSON.stringify(levelData.boxes))
  targets.value = JSON.parse(JSON.stringify(levelData.targets))

  // 根据关卡设置对应模式
  const mode = availableModes.find(m => m.id === levelData.mode) || availableModes[0]
  currentMode.value = { ...mode }
}

// 格式化时间
const formattedTime = computed(() => {
  const minutes = Math.floor(time.value / 60)
  const seconds = time.value % 60
  return `${minutes}:${seconds.toString().padStart(2, '0')}`
})

// 元素检查函数
const hasElement = (x: number, y: number) => {
  return (playerPosition.value.x === x && playerPosition.value.y === y) ||
    boxes.value.some(box => box.x === x && box.y === y) ||
    targets.value.some(target => target.x === x && target.y === y)
}

const isBox = (x: number, y: number) => {
  return boxes.value.some(box => box.x === x && box.y === y)
}

const isTarget = (x: number, y: number) => {
  return targets.value.some(target => target.x === x && target.y === y)
}

const isBoxOnTarget = (x: number, y: number) => {
  const box = boxes.value.find(box => box.x === x && box.y === y)
  return box ? targets.value.some(target => target.x === x && target.y === y) : false
}

// 移动逻辑
const canMoveTo = (x: number, y: number) => {
  if (x < 0 || x >= terrainMap.value[0].length || y < 0 || y >= terrainMap.value.length) {
    return false
  }
  const terrain = terrainMap.value[y][x]
  return terrain === 1
}

// 保存游戏状态到历史记录
const saveGameState = () => {
  moveHistory.value.push({
    player: { ...playerPosition.value },
    boxes: JSON.parse(JSON.stringify(boxes.value))
  })
}

// 经典推箱模式 - 推动箱子
const pushBox = (boxX: number, boxY: number, dirX: number, dirY: number) => {
  const newBoxX = boxX + dirX
  const newBoxY = boxY + dirY

  if (!canMoveTo(newBoxX, newBoxY)) return false
  if (boxes.value.some(box => box.x === newBoxX && box.y === newBoxY)) return false

  const boxIndex = boxes.value.findIndex(box => box.x === boxX && box.y === boxY)
  if (boxIndex !== -1) {
    boxes.value[boxIndex] = { x: newBoxX, y: newBoxY }
    return true
  }
  return false
}

// 换箱子模式 - 与箱子交换位置
const swapWithBox = (boxX: number, boxY: number) => {
  const boxIndex = boxes.value.findIndex(box => box.x === boxX && box.y === boxY)
  if (boxIndex !== -1) {
    const temp = { ...playerPosition.value }
    playerPosition.value = { x: boxX, y: boxY }
    boxes.value[boxIndex] = temp
    return true
  }
  return false
}

// 移动玩家
const movePlayer = (dirX: number, dirY: number) => {
  const newX = playerPosition.value.x + dirX
  const newY = playerPosition.value.y + dirY

  if (!canMoveTo(newX, newY)) return

  saveGameState()

  let moved = false

  switch (currentMode.value.id) {
    case 'push':
      const boxIndexPush = boxes.value.findIndex(box => box.x === newX && box.y === newY)
      if (boxIndexPush !== -1) {
        moved = pushBox(newX, newY, dirX, dirY)
        if (moved) {
          playerPosition.value = { x: newX, y: newY }
          moves.value++
        }
      } else {
        playerPosition.value = { x: newX, y: newY }
        moves.value++
        moved = true
      }
      break

    case 'pull':
      const oppositeX = playerPosition.value.x - dirX
      const oppositeY = playerPosition.value.y - dirY
      const boxIndexPull = boxes.value.findIndex(box => box.x === oppositeX && box.y === oppositeY)

      if (boxIndexPull !== -1) {
        if (canMoveTo(playerPosition.value.x, playerPosition.value.y)) {
          boxes.value[boxIndexPull] = { x: playerPosition.value.x, y: playerPosition.value.y }
          playerPosition.value = { x: newX, y: newY }
          moves.value++
          moved = true
        }
      } else {
        playerPosition.value = { x: newX, y: newY }
        moves.value++
        moved = true
      }
      break

    case 'swap':
      const boxIndexSwap = boxes.value.findIndex(box => box.x === newX && box.y === newY)
      if (boxIndexSwap !== -1) {
        moved = swapWithBox(newX, newY)
        if (moved) {
          moves.value++
        }
      } else {
        playerPosition.value = { x: newX, y: newY }
        moves.value++
        moved = true
      }
      break

    case 'playerAsBox':
      const box = boxes.value[0]
      const newBoxX = box.x + dirX
      const newBoxY = box.y + dirY

      if (!canMoveTo(newBoxX, newBoxY)) {
        moved = false
        break
      }

      boxes.value[0] = { x: newBoxX, y: newBoxY }
      moves.value++
      moved = true
      break
  }

  if (moved) {
    checkWinCondition()
  }
}

// 游戏控制函数
const handleTileClick = (x: number, y: number) => {
  const dirX = x - playerPosition.value.x
  const dirY = y - playerPosition.value.y

  if (Math.abs(dirX) + Math.abs(dirY) === 1) {
    movePlayer(dirX, dirY)
  }
}

const handleKeyPress = (event: KeyboardEvent) => {
  const keyMap: { [key: string]: { x: number, y: number } } = {
    'ArrowUp': { x: 0, y: -1 },
    'ArrowDown': { x: 0, y: 1 },
    'ArrowLeft': { x: -1, y: 0 },
    'ArrowRight': { x: 1, y: 0 },
    'w': { x: 0, y: -1 },
    's': { x: 0, y: 1 },
    'a': { x: -1, y: 0 },
    'd': { x: 1, y: 0 }
  }

  const direction = keyMap[event.key]
  if (direction) {
    event.preventDefault()
    movePlayer(direction.x, direction.y)
  }
}

// 检查胜利条件
const checkWinCondition = () => {
  let win = false

  win = boxes.value.every(
    box => targets.value.some(target => target.x === box.x && target.y === box.y)
  )
  if (win && !showWin.value) {
    showWin.value = true
    if (timer.value) clearInterval(timer.value)
    saveGameRecordToBackend()
  }
}

// ----------------------------
// 发送记录到后端
// ----------------------------
const saveGameRecordToBackend = async () => {
  try {
    const recordData = {
      level: currentLevel.value,
      mode: currentMode.value.id,
      moves: moves.value,
      timeSpent: time.value,
      completed: true
    }

    const res = await apiService.saveGameRecord(recordData)
    console.log('游戏记录发送成功', res)
  } catch (error) {
    console.error('发送游戏记录失败:', error)
  }
}

// ----------------------------
// 重置当前关卡
// ----------------------------
const resetLevel = () => {
  loadLevel(currentLevel.value)
  moves.value = 0
  time.value = 0
  showWin.value = false
  moveHistory.value = []

  if (timer.value) clearInterval(timer.value)
  timer.value = window.setInterval(() => {
    if (!showWin.value) time.value++
  }, 1000)
}

// ----------------------------
// 撤回一步
// ----------------------------
const undoMove = () => {
  if (moveHistory.value.length > 0) {
    const lastState = moveHistory.value.pop()!
    playerPosition.value = lastState.player
    boxes.value = lastState.boxes
    moves.value = Math.max(0, moves.value - 1)
  }
}

// ----------------------------
// 切换模式
// ----------------------------
const changeMode = () => {
  const currentIndex = availableModes.findIndex(m => m.id === currentMode.value.id)
  const nextMode = availableModes[(currentIndex + 1) % availableModes.length]
  currentMode.value = nextMode
  resetLevel()
}

// ----------------------------
// 显示/隐藏网格
// ----------------------------
const toggleGrid = () => {
  showGrid.value = !showGrid.value
}

// ----------------------------
// 下一关
// ----------------------------
const nextLevel = () => {
  if (currentLevel.value < levels.length) {
    currentLevel.value++
    resetLevel()
  } else {
    router.push('/levels')
  }
}

// ----------------------------
// 重新开始当前关卡
// ----------------------------
const replayLevel = () => {
  resetLevel()
}

const backToLevel = () => {
  router.push('/levels')
}

// ----------------------------
// 生命周期钩子
// ----------------------------
onMounted(() => {
  if (route.query.level) currentLevel.value = parseInt(route.query.level as string)
  loadLevel(currentLevel.value)
  window.addEventListener('keydown', handleKeyPress)

  timer.value = window.setInterval(() => {
    if (!showWin.value) time.value++
  }, 1000)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyPress)
  if (timer.value) clearInterval(timer.value)
})
</script>

<style scoped>
.game-container {
  min-height: 100vh;
  padding: 20px;
  background-image:
    linear-gradient(rgba(0, 0, 0, 0.7), rgba(0, 0, 0, 0.7)),
    url('../../assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  display: flex;
  flex-direction: column;
  align-items: center;
}

/* 游戏头部 */
.game-header {
  width: 100%;
  max-width: 800px;
  margin-bottom: 30px;
  text-align: center;
}

.page-title {
  font-size: 3rem;
  color: #d4af37;
  text-shadow:
    3px 3px 0 #8b6914,
    6px 6px 0 rgba(0, 0, 0, 0.4);
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.game-info {
  background: rgba(255, 255, 255, 0.9);
  padding: 15px 25px;
  border-radius: 15px;
  border: 3px solid #d4af37;
  display: inline-block;
}

.level-info {
  font-size: 1.3rem;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 8px;
}

.stats {
  display: flex;
  gap: 20px;
  justify-content: center;
}

.stat {
  font-size: 1.1rem;
  color: #34495e;
  font-weight: bold;
}

/* 游戏地图 */
.game-board {
  background: rgba(0, 0, 0, 0.5);
  padding: 20px;
  border-radius: 20px;
  border: 4px solid #d4af37;
  margin-bottom: 25px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
}

.row {
  display: flex;
}

.tile {
  width: 60px;
  height: 60px;
  position: relative;
  cursor: pointer;
  transition: all 0.2s ease;
  image-rendering: pixelated;
}

.tile:hover {
  transform: scale(1.05);
  z-index: 2;
}

/* 地形样式 */
.terrain-base {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  image-rendering: pixelated;
}

.terrain-0 { /* 水 */
  background: url('../../assets/images/terrain/water.jpg') center/cover;
}

.terrain-1 { /* 平地 */
  background: url('../../assets/images/terrain/road.jpg') center/cover;
  box-shadow: inset 0 -4px 0 rgba(0, 0, 0, 0.2);
}

.terrain-2 { /* 高地 */
  background: url('../../assets/images/terrain/grass.jpg') center/cover;
  box-shadow:
    inset 0 -8px 0 rgba(0, 0, 0, 0.3),
    0 4px 8px rgba(0, 0, 0, 0.4);
  transform: translateY(-4px);
}

/* 元素样式 */
.element {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80%;
  height: 80%;
  image-rendering: pixelated;
  z-index: 1;
}

.player {
  background: url('../../assets/images/elements/player.png') center/contain no-repeat;
  animation: float 2s ease-in-out infinite;
}

.box {
  background: url('../../assets/images/elements/box.png') center/contain no-repeat;
  transition: all 0.3s ease;
}

.box.on-target {
  background: url('../../assets/images/elements/box-on-target.png') center/contain no-repeat;
  animation: pulse 1.5s ease-in-out infinite;
}

.target {
  background: url('../../assets/images/elements/target.png') center/contain no-repeat;
  opacity: 0.8;
  animation: glow 2s ease-in-out infinite alternate;
}

.player-as-box {
  border: 2px solid #ffd700;
  animation: playerBoxGlow 2s ease-in-out infinite;
}

@keyframes playerBoxGlow {
  0%, 100% { box-shadow: 0 0 5px #ffd700; }
  50% { box-shadow: 0 0 15px #ffd700; }
}

/* 网格调试 */
.grid-debug {
  position: absolute;
  top: 2px;
  left: 2px;
  font-size: 8px;
  color: rgba(255, 255, 255, 0.5);
  z-index: 3;
}

/* 游戏控制 */
.game-controls {
  display: flex;
  gap: 15px;
  margin-bottom: 25px;
  flex-wrap: wrap;
  justify-content: center;
}

.control-btn {
  padding: 12px 20px;
  background: linear-gradient(145deg, #d4af37, #ffd700);
  color: #8b4513;
  border: none;
  border-radius: 10px;
  cursor: pointer;
  font-weight: bold;
  text-decoration: none;
  display: inline-block;
  transition: all 0.3s ease;
  box-shadow:
    0 4px 0 #8b6914,
    0 6px 10px rgba(0, 0, 0, 0.3);
  image-rendering: pixelated;
}

.control-btn:hover {
  transform: translateY(-2px);
  box-shadow:
    0 6px 0 #8b6914,
    0 8px 15px rgba(0, 0, 0, 0.4);
}

.control-btn:active {
  transform: translateY(2px);
  box-shadow:
    0 2px 0 #8b6914,
    0 4px 8px rgba(0, 0, 0, 0.3);
}

.control-btn:disabled {
  background: linear-gradient(145deg, #cccccc, #aaaaaa);
  color: #666666;
  cursor: not-allowed;
  transform: translateY(2px);
  box-shadow:
    0 2px 0 #666666,
    0 4px 8px rgba(0, 0, 0, 0.2);
}

.back-btn {
  background: linear-gradient(145deg, #e74c3c, #c0392b);
  color: white;
}

/* 胜利弹窗 */
.win-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.win-modal {
  background: rgba(255, 255, 255, 0.95);
  padding: 40px;
  border-radius: 20px;
  border: 4px solid #d4af37;
  text-align: center;
  max-width: 400px;
  width: 90%;
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.5);
  animation: modalAppear 0.5s ease-out;
}

.win-title {
  font-size: 2rem;
  color: #27ae60;
  margin-bottom: 20px;
  text-shadow: 2px 2px 0 rgba(0, 0, 0, 0.2);
}

.win-stats {
  margin-bottom: 25px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.stat-label {
  color: #7f8c8d;
  font-weight: bold;
}

.stat-value {
  color: #2c3e50;
  font-weight: bold;
}

.stat-value.perfect {
  color: #e74c3c;
}

.win-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

.win-btn {
  padding: 12px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s ease;
  min-width: 100px;
}

.win-btn.primary {
  background: linear-gradient(145deg, #27ae60, #2ecc71);
  color: white;
}

.win-btn:not(.primary) {
  background: #ecf0f1;
  color: #2c3e50;
}

.win-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

/* 提示信息 */
.hints {
  display: flex;
  gap: 30px;
  justify-content: center;
  flex-wrap: wrap;
}

.hint {
  background: rgba(255, 255, 255, 0.8);
  padding: 10px 15px;
  border-radius: 8px;
  color: #2c3e50;
  font-size: 0.9rem;
  border: 2px solid #d4af37;
}

/* 动画 */
@keyframes float {
  0%, 100% { transform: translate(-50%, -50%) translateY(0px); }
  50% { transform: translate(-50%, -50%) translateY(-4px); }
}

@keyframes pulse {
  0%, 100% { transform: translate(-50%, -50%) scale(1); }
  50% { transform: translate(-50%, -50%) scale(1.1); }
}

@keyframes glow {
  0% { opacity: 0.6; }
  100% { opacity: 1; }
}

@keyframes modalAppear {
  0% {
    opacity: 0;
    transform: scale(0.8) translateY(20px);
  }
  100% {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .tile {
    width: 50px;
    height: 50px;
  }

  .page-title {
    font-size: 2.2rem;
  }

  .game-controls {
    gap: 10px;
  }

  .control-btn {
    padding: 10px 15px;
    font-size: 0.9rem;
  }

  .hints {
    flex-direction: column;
    gap: 10px;
    align-items: center;
  }
}

@media (max-width: 480px) {
  .tile {
    width: 40px;
    height: 40px;
  }

  .page-title {
    font-size: 1.8rem;
  }

  .game-info {
    padding: 10px 15px;
  }

  .stats {
    flex-direction: column;
    gap: 5px;
  }
}
</style>
