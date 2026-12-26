import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { LoginForm, RegisterForm, UserVO } from '../types'

const STORAGE_KEY = 'chuanxin-user'

/** 从 localStorage 恢复登录态（骨架阶段没有后端 Session 探测） */
function restore(): UserVO | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as UserVO) : null
  } catch {
    return null
  }
}

/**
 * 用户状态（Pinia）
 * isAdmin 才能进后台；接后端后把 login/register/loadMe 换成 api/auth.ts 的真实调用。
 */
export const useUserStore = defineStore('user', () => {
  const user = ref<UserVO | null>(restore())
  const loaded = ref(true)

  const isAdmin = () => user.value?.role === 'ROLE_ADMIN'
  const isLoggedIn = () => user.value !== null

  function persist() {
    try {
      if (user.value) localStorage.setItem(STORAGE_KEY, JSON.stringify(user.value))
      else localStorage.removeItem(STORAGE_KEY)
    } catch {
      /* 隐私模式忽略 */
    }
  }

  /** 假登录：用户名 admin 进入管理员角色，其余为普通学生 */
  async function login(form: LoginForm) {
    const name = form.username.trim()
    const admin = name.toLowerCase() === 'admin'
    user.value = {
      id: admin ? 1 : 1001,
      username: name,
      nickname: admin ? '管理员' : name,
      role: admin ? 'ROLE_ADMIN' : 'ROLE_STUDENT',
      avatar: null,
      email: `${name}@example.com`,
      bio: admin ? '传薪平台管理员' : '正在努力学习的同学',
      createdAt: new Date().toISOString().slice(0, 10),
    }
    loaded.value = true
    persist()
    return user.value
  }

  /** 假注册：注册成功即登录 */
  async function register(form: RegisterForm) {
    return login({ username: form.username, password: form.password })
  }

  /** 接后端后改为请求 /auth/me */
  async function loadMe() {
    loaded.value = true
  }

  function logout() {
    user.value = null
    persist()
  }

  function updateProfile(patch: Partial<UserVO>) {
    if (!user.value) return
    user.value = { ...user.value, ...patch }
    persist()
  }

  return { user, loaded, isAdmin, isLoggedIn, login, register, loadMe, logout, updateProfile }
})
