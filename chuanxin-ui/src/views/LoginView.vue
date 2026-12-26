<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Eye, EyeOff, LogIn } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const username = ref('')
const password = ref('')
const showPwd = ref(false)
const error = ref('')
const loading = ref(false)

async function onSubmit() {
  error.value = ''
  if (!username.value.trim() || !password.value) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  try {
    await store.login({ username: username.value.trim(), password: password.value })
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.push(redirect)
  } catch (e) {
    error.value = (e as Error).message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <PageHeader eyebrow="SIGN IN" title="登录传薪" subtitle="登录后即可上传资料、参与讨论并管理个人主页。" />

    <div class="page-body">
      <div class="auth-wrap">
        <div class="panel auth-card">
          <h1 class="auth-title">欢迎回来</h1>
          <p class="auth-sub">使用你的账号继续</p>

          <div v-if="error" class="alert error">{{ error }}</div>

          <form @submit.prevent="onSubmit">
            <div class="form-field">
              <label for="username">用户名</label>
              <input id="username" v-model="username" type="text" autocomplete="username" placeholder="你的用户名" autofocus />
            </div>
            <div class="form-field">
              <label for="password">密码</label>
              <div style="position: relative">
                <input
                  id="password"
                  v-model="password"
                  :type="showPwd ? 'text' : 'password'"
                  autocomplete="current-password"
                  placeholder="你的密码"
                />
                <button
                  type="button"
                  class="nav-tool"
                  style="position: absolute; right: .35rem; top: 50%; transform: translateY(-50%)"
                  :aria-label="showPwd ? '隐藏密码' : '显示密码'"
                  @click="showPwd = !showPwd"
                >
                  <EyeOff v-if="showPwd" :size="16" />
                  <Eye v-else :size="16" />
                </button>
              </div>
            </div>
            <button class="btn auth-submit" type="submit" :disabled="loading">
              <LogIn :size="15" /> {{ loading ? '登录中…' : '登录' }}
            </button>
          </form>

          <div class="demo-hint">
            演示账号：<code>admin</code> + 任意密码 → 管理员；其他用户名 + 任意密码 → 学生。
          </div>

          <p class="auth-foot">
            还没有账号？<RouterLink to="/register">立即注册</RouterLink>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
