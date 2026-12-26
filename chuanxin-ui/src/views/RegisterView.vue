<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { UserPlus } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const store = useUserStore()

const username = ref('')
const email = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const loading = ref(false)

async function onSubmit() {
  error.value = ''
  if (!username.value.trim()) {
    error.value = '请输入用户名'
    return
  }
  if (password.value.length < 6) {
    error.value = '密码至少 6 位'
    return
  }
  if (password.value !== confirm.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  loading.value = true
  try {
    await store.register({ username: username.value.trim(), password: password.value, email: email.value.trim() || undefined })
    router.push('/')
  } catch (e) {
    error.value = (e as Error).message || '注册失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div>
    <PageHeader eyebrow="JOIN US" title="注册账号" subtitle="注册后就能上传资料、收藏内容和参与讨论。" />

    <div class="page-body">
      <div class="auth-wrap">
        <div class="panel auth-card">
          <h1 class="auth-title">创建账号</h1>
          <p class="auth-sub">只需几十秒</p>

          <div v-if="error" class="alert error">{{ error }}</div>

          <form @submit.prevent="onSubmit">
            <div class="form-field">
              <label for="username">用户名</label>
              <input id="username" v-model="username" type="text" autocomplete="username" placeholder="用于登录，如 lin_xuezhang" autofocus />
            </div>
            <div class="form-field">
              <label for="email">邮箱（选填）</label>
              <input id="email" v-model="email" type="email" autocomplete="email" placeholder="用于找回密码" />
            </div>
            <div class="form-grid">
              <div class="form-field">
                <label for="password">密码</label>
                <input id="password" v-model="password" type="password" autocomplete="new-password" placeholder="至少 6 位" />
              </div>
              <div class="form-field">
                <label for="confirm">确认密码</label>
                <input id="confirm" v-model="confirm" type="password" autocomplete="new-password" placeholder="再输入一次" />
              </div>
            </div>
            <button class="btn auth-submit" type="submit" :disabled="loading">
              <UserPlus :size="15" /> {{ loading ? '注册中…' : '注册' }}
            </button>
          </form>

          <p class="auth-foot">
            已有账号？<RouterLink to="/login">去登录</RouterLink>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>
