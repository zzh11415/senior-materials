<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  BookOpen, Flame, LayoutDashboard, LogOut, MessageCircle,
  Moon, Sun, SunMoon, Upload, UserRound, FileText,
} from 'lucide-vue-next'
import { useUserStore } from './stores/user'
import { useTheme } from './composables/useTheme'

const router = useRouter()
const store = useUserStore()
const theme = useTheme()

const menuOpen = ref(false)
const menuRef = ref<HTMLElement | null>(null)
const toast = ref('')
let toastTimer: number | undefined

const themeTitle = computed(() => {
  const labels = { system: '主题：跟随系统', light: '主题：浅色模式', dark: '主题：深色模式' }
  return labels[theme.mode.value] + '（点击切换）'
})

const initial = computed(() => {
  const name = store.user?.nickname || store.user?.username || ''
  return name.slice(0, 1)
})

function showToast(msg: string) {
  toast.value = msg
  window.clearTimeout(toastTimer)
  toastTimer = window.setTimeout(() => (toast.value = ''), 2200)
}

function onThemeCycle() {
  theme.cycle()
  const msg = { system: '已切换为跟随系统', light: '已切换为浅色模式', dark: '已切换为深色模式' }
  showToast(msg[theme.mode.value])
}

function onDocClick(e: MouseEvent) {
  if (menuOpen.value && menuRef.value && !menuRef.value.contains(e.target as Node)) {
    menuOpen.value = false
  }
}

function onLogout() {
  store.logout()
  menuOpen.value = false
  router.push('/')
}

onMounted(() => document.addEventListener('click', onDocClick))
onBeforeUnmount(() => {
  document.removeEventListener('click', onDocClick)
  window.clearTimeout(toastTimer)
})
</script>

<template>
  <div class="app-shell">
    <header class="site-header">
      <nav class="nav-pill">
        <RouterLink class="brand" to="/">
          <span class="brand-icon"><Flame :size="19" /></span>
          <span>
            <span class="brand-name">传薪</span>
            <span class="brand-sub">学长学姐资料库</span>
          </span>
        </RouterLink>

        <span class="nav-sep"></span>

        <div class="nav-links">
          <RouterLink to="/"><BookOpen :size="15" /><span>资料库</span></RouterLink>
          <RouterLink to="/discussion"><MessageCircle :size="15" /><span>讨论区</span></RouterLink>
          <RouterLink to="/upload"><Upload :size="15" /><span>上传</span></RouterLink>
          <RouterLink to="/my"><FileText :size="15" /><span>我的资料</span></RouterLink>
        </div>

        <div class="nav-tools">
          <button class="nav-tool" :title="themeTitle" :aria-label="themeTitle" @click="onThemeCycle">
            <SunMoon v-if="theme.mode.value === 'system'" :size="16" />
            <Moon v-else-if="theme.mode.value === 'dark'" :size="16" />
            <Sun v-else :size="16" />
          </button>

          <template v-if="store.isLoggedIn()">
            <div ref="menuRef" class="user-menu">
              <button class="avatar-btn" :title="store.user?.username" @click="menuOpen = !menuOpen">
                <span class="avatar">{{ initial }}</span>
                <span class="nav-uname">{{ store.user?.nickname || store.user?.username }}</span>
              </button>
              <div v-if="menuOpen" class="user-dropdown">
                <RouterLink to="/profile" @click="menuOpen = false"><UserRound :size="14" /> 个人中心</RouterLink>
                <RouterLink v-if="store.isAdmin()" to="/admin"><LayoutDashboard :size="14" /> 后台管理</RouterLink>
                <button @click="onLogout"><LogOut :size="14" /> 退出登录</button>
              </div>
            </div>
          </template>
          <RouterLink v-else class="login-pill" to="/login">登录</RouterLink>
        </div>
      </nav>
    </header>

    <main class="site-main">
      <RouterView v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <component :is="Component" />
        </transition>
      </RouterView>
    </main>

    <footer class="site-footer">
      <div class="footer-inner">
        <span>传薪 · 把经验传给下一届</span>
        <span class="dot"></span>
        <span>Vue 3 + Vite + Pinia</span>
        <span class="dot"></span>
        <span>&copy; 2026 传薪</span>
      </div>
    </footer>

    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
