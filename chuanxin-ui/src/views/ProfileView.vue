<script setup lang="ts">
import { reactive, ref } from 'vue'
import { Mail, Save, UserRound } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { useUserStore } from '../stores/user'

const store = useUserStore()

const form = reactive({
  nickname: store.user?.nickname ?? '',
  email: store.user?.email ?? '',
  bio: store.user?.bio ?? '',
})
const toast = ref('')

function onSave() {
  store.updateProfile({
    nickname: form.nickname.trim() || store.user?.username,
    email: form.email.trim(),
    bio: form.bio.trim(),
  })
  toast.value = '资料已保存'
  window.setTimeout(() => (toast.value = ''), 2200)
}
</script>

<template>
  <div>
    <PageHeader eyebrow="PROFILE" title="个人中心" subtitle="管理你的昵称、联系方式与个人简介。" />

    <div class="page-body">
      <div class="page-inner">
        <div class="profile-layout">
          <aside class="profile-card">
            <span class="avatar lg">{{ (store.user?.nickname || store.user?.username || '?').slice(0, 1) }}</span>
            <div class="profile-name">{{ store.user?.nickname || store.user?.username }}</div>
            <div class="profile-role">{{ store.isAdmin() ? '管理员' : '学生用户' }} · {{ store.user?.username }}</div>
            <p class="profile-bio">{{ store.user?.bio || '这个人很懒，还没有写简介。' }}</p>
            <div class="profile-stats">
              <div class="profile-stat"><strong>4</strong><span>上传资料</span></div>
              <div class="profile-stat"><strong>6</strong><span>收藏</span></div>
              <div class="profile-stat"><strong>3</strong><span>讨论</span></div>
            </div>
          </aside>

          <div class="panel">
            <h2 class="panel-title"><UserRound :size="17" /> 编辑资料</h2>

            <form @submit.prevent="onSave">
              <div class="form-grid">
                <div class="form-field">
                  <label for="nickname">昵称</label>
                  <input id="nickname" v-model="form.nickname" type="text" placeholder="展示在资料和讨论中" />
                </div>
                <div class="form-field">
                  <label for="email">邮箱</label>
                  <input id="email" v-model="form.email" type="email" placeholder="you@example.com" />
                </div>
              </div>

              <div class="form-field">
                <label for="bio">个人简介</label>
                <textarea id="bio" v-model="form.bio" placeholder="介绍一下你自己，比如专业、年级、擅长的课程…"></textarea>
              </div>

              <div class="row">
                <button class="btn" type="submit"><Save :size="15" /> 保存</button>
                <RouterLink class="btn outline" to="/my">我的资料</RouterLink>
              </div>
            </form>

            <div class="mt-3" style="border-top: 1px dashed var(--line); padding-top: 1rem">
              <p class="text-sm muted row"><Mail :size="14" /> 账号：{{ store.user?.username }} · 注册于 {{ store.user?.createdAt }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
