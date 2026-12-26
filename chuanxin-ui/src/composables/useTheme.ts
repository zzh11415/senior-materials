/**
 * 主题系统 —— 三态：浅色 / 深色 / 跟随系统
 *
 * 1. 首屏防闪烁：初始值由 index.html 内联脚本在 CSS 生效前写入。
 * 2. 切换时给 <html> 临时加 .theme-anim，让颜色平滑过渡。
 * 3. 同步 meta[theme-color]。
 */
import { computed, readonly, ref } from 'vue'

export type ThemeMode = 'light' | 'dark' | 'system'

const STORAGE_KEY = 'theme'

function readStored(): ThemeMode {
  try {
    const v = localStorage.getItem(STORAGE_KEY)
    if (v === 'light' || v === 'dark' || v === 'system') return v
  } catch { /* 隐私模式下 localStorage 可能不可用 */ }
  return 'system'
}

function systemPrefersDark(): boolean {
  return typeof matchMedia === 'function' && matchMedia('(prefers-color-scheme: dark)').matches
}

const mode = ref<ThemeMode>(readStored())
const resolved = ref<'light' | 'dark'>(
  document.documentElement.dataset.theme === 'dark' ? 'dark' : 'light',
)

let animTimer: number | undefined

function apply(next?: ThemeMode, animate = true) {
  if (next) mode.value = next
  const target = mode.value === 'system' ? (systemPrefersDark() ? 'dark' : 'light') : mode.value
  const el = document.documentElement

  if (animate && el.dataset.theme !== target) {
    el.classList.add('theme-anim')
    window.clearTimeout(animTimer)
    animTimer = window.setTimeout(() => el.classList.remove('theme-anim'), 420)
  }

  el.dataset.theme = target
  el.style.colorScheme = target
  resolved.value = target

  const meta = document.querySelector('meta[name="theme-color"]')
  if (meta) meta.setAttribute('content', target === 'dark' ? '#16120f' : '#f4f8f6')

  try { localStorage.setItem(STORAGE_KEY, mode.value) } catch { /* ignore */ }
}

/** 三态循环：system → light → dark → system */
function cycle() {
  const order: ThemeMode[] = ['system', 'light', 'dark']
  apply(order[(order.indexOf(mode.value) + 1) % order.length])
}

if (typeof matchMedia === 'function') {
  matchMedia('(prefers-color-scheme: dark)').addEventListener?.('change', () => {
    if (mode.value === 'system') apply(undefined, false)
  })
}

export function useTheme() {
  return {
    mode: readonly(mode),
    resolved: readonly(resolved),
    isDark: computed(() => resolved.value === 'dark'),
    cycle,
    apply,
  }
}
