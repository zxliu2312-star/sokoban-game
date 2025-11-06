<template>
  <div class="login-page">
    <div class="login-container">
      <!-- 游戏标题 - 使用中文字体 -->
      <div class="game-title">推"裤衩"物语</div>

      <!-- 登录卡片 -->
      <div class="login-card">
        <!-- 输入框 -->
        <input
          v-model="username"
          type="text"
          class="username-input"
          placeholder="输入你的游戏昵称"
          maxlength="20"
          required
          autofocus
        >

        <!-- 开始游戏按钮 -->
        <button
          @click="handleLogin"
          class="start-btn"
          :disabled="loading || !username.trim()"
        >
          {{ loading ? '登录中...' : '开始游戏' }}
        </button>
      </div>

      <!-- 错误信息 -->
      <div v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const username = ref('')
const loading = ref(false)
const errorMessage = ref('')
const router = useRouter()
const authStore = useAuthStore()

// 检查是否已登录
onMounted(() => {
  if (authStore.isLoggedIn) {
    router.push('/levels')
  }
})

watch(username, () => {
  if (errorMessage.value) {
    errorMessage.value = ''
  }
})

const handleLogin = async () => {
  errorMessage.value = ''

  if (!username.value.trim()) {
    errorMessage.value = '请输入用户名'
    return
  }

  if (username.value.trim().length < 2) {
    errorMessage.value = '用户名至少需要2个字符'
    return
  }

  try {
    const result = await authStore.quickLogin(username.value.trim())
    console.log("result is:", result)
    if (result) {
      router.push('/levels')
    }
  } catch (error) {
    errorMessage.value = error instanceof Error ? error.message : '登录失败，请重试'
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  /* 使用本地背景图 */
  background-image: url('../assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 550px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2.5rem;
}

/* 游戏标题 - 使用中文字体，增强像素效果 */
.game-title {
  /* 不需要单独设置 font-family，会继承全局的 XiangSu 字体 */
  font-size: 4rem;
  font-weight: normal; /* 像素字体通常不需要加粗 */
  color: #d4af37;
  text-align: center;
  text-shadow:
    4px 4px 0 #8b6914,
    8px 8px 0 rgba(0, 0, 0, 0.4);
  margin-bottom: 2rem;
  letter-spacing: 2px;
  line-height: 1.2;
  /* 增强像素效果 */
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}

/* 登录卡片 */
.login-card {
  background: rgba(255, 255, 255, 0.95);
  padding: 2.5rem;
  border-radius: 20px;
  border: 4px solid #d4af37;
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  width: 100%;
  max-width: 400px;
  box-sizing: border-box;
  backdrop-filter: blur(10px);
  box-shadow:
    0 15px 35px rgba(0, 0, 0, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

/* 用户名输入框 */
.username-input {
  width: 100%;
  box-sizing: border-box;
  padding: 20px 25px;
  font-size: 1.3rem;
  border: 4px solid #d4af37;
  border-radius: 15px;
  background: white;
  text-align: center;
  transition: all 0.3s ease;
  box-shadow:
    inset 0 3px 6px rgba(0, 0, 0, 0.1),
    0 5px 10px rgba(0, 0, 0, 0.1);
  line-height: 1.5;
  min-height: 60px;
  /* 像素效果 */
  image-rendering: pixelated;
}

.username-input:focus {
  outline: none;
  border-color: #ffd700;
  box-shadow:
    inset 0 3px 6px rgba(0, 0, 0, 0.1),
    0 0 20px rgba(212, 175, 55, 0.6);
  transform: translateY(-3px);
}

.username-input::placeholder {
  color: #aaa;
  font-size: 1rem;
  line-height: 1.5;
}

/* 开始游戏按钮 */
.start-btn {
  width: 100%;
  box-sizing: border-box;
  padding: 20px;
  font-size: 1.4rem;
  background: linear-gradient(145deg, #d4af37, #ffd700);
  color: #8b4513;
  border: none;
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  text-shadow: 2px 2px 0 rgba(255, 255, 255, 0.5);
  box-shadow:
    0 8px 0 #8b6914,
    0 10px 20px rgba(0, 0, 0, 0.3);
  position: relative;
  top: 0;
  line-height: 1.5;
  min-height: 70px;
  /* 像素效果 */
  image-rendering: pixelated;
}

.start-btn:hover:not(:disabled) {
  background: linear-gradient(145deg, #ffd700, #ffec8b);
  transform: translateY(-3px);
  box-shadow:
    0 10px 0 #8b6914,
    0 15px 25px rgba(0, 0, 0, 0.4);
}

.start-btn:active:not(:disabled) {
  transform: translateY(6px);
  box-shadow:
    0 4px 0 #8b6914,
    0 6px 12px rgba(0, 0, 0, 0.3);
}

.start-btn:disabled {
  background: linear-gradient(145deg, #cccccc, #aaaaaa);
  color: #666666;
  cursor: not-allowed;
  box-shadow:
    0 5px 0 #666666,
    0 8px 15px rgba(0, 0, 0, 0.2);
  transform: translateY(3px);
}

/* 错误信息 */
.error-message {
  color: #e74c3c;
  background: rgba(255, 255, 255, 0.9);
  padding: 15px 20px;
  border-radius: 10px;
  border: 3px solid #e74c3c;
  font-size: 0.9rem;
  text-align: center;
  max-width: 400px;
  width: 100%;
  box-sizing: border-box;
  box-shadow: 0 5px 10px rgba(0, 0, 0, 0.2);
  line-height: 1.5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .game-title {
    font-size: 3rem;
    text-shadow:
      3px 3px 0 #8b6914,
      6px 6px 0 rgba(0, 0, 0, 0.3);
  }

  .login-container {
    gap: 2rem;
  }

  .login-card {
    padding: 2rem;
    max-width: 350px;
  }

  .username-input {
    padding: 18px 20px;
    font-size: 1.1rem;
    min-height: 55px;
  }

  .start-btn {
    padding: 18px;
    font-size: 1.2rem;
    min-height: 65px;
  }
}

@media (max-width: 480px) {
  .game-title {
    font-size: 2.2rem;
  }

  .login-container {
    gap: 1.5rem;
  }

  .login-card {
    padding: 1.5rem;
    max-width: 300px;
  }

  .username-input {
    padding: 15px;
    font-size: 1rem;
    min-height: 50px;
  }

  .start-btn {
    padding: 15px;
    font-size: 1rem;
    min-height: 60px;
  }
}
</style>
