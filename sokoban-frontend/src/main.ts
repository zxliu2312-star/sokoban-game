import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.mount('#app')

const bgm = new Audio('/summer.mp3')
bgm.loop = true
bgm.volume = 0.4

window.addEventListener('click', () => {
  bgm.play()
}, { once: true })
