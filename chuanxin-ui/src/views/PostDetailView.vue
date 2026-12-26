<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, MessageCircle, Send } from 'lucide-vue-next'
import { mockDiscussions, mockReplies } from '../data/mock'
import type { ReplyVO } from '../types'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

const discussion = computed(() =>
  mockDiscussions.find((d) => String(d.id) === String(route.params.id)) ?? null,
)

const replies = ref<ReplyVO[]>(
  mockReplies.filter((r) => String(r.discussionId) === String(route.params.id)),
)
const replyText = ref('')
const toast = ref('')

function onReply() {
  if (!store.isLoggedIn()) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (!replyText.value.trim()) return
  replies.value.push({
    id: Date.now(),
    discussionId: Number(route.params.id),
    authorName: store.user?.nickname || store.user?.username || '我',
    content: replyText.value.trim(),
    createdAt: new Date().toISOString().slice(0, 16).replace('T', ' '),
  })
  replyText.value = ''
  toast.value = '回复已发布（演示数据）'
  window.setTimeout(() => (toast.value = ''), 2000)
}
</script>

<template>
  <div class="page-body">
    <div class="page-inner">
      <button class="btn ghost sm" style="margin-bottom: 1rem" @click="router.back()">
        <ArrowLeft :size="15" /> 返回
      </button>

      <template v-if="discussion">
        <div class="panel">
          <h1 class="detail-title">{{ discussion.title }}</h1>
          <div class="meta-line">
            <span>{{ discussion.authorName }}</span>
            <span>{{ discussion.courseName }}</span>
            <span>{{ discussion.createdAt }}</span>
            <span><MessageCircle :size="13" />{{ discussion.replyCount }} 回复</span>
          </div>
          <p class="mt-2" style="color: var(--text)">{{ discussion.content }}</p>
          <div class="row mt-2">
            <span v-for="tag in discussion.tags" :key="tag" class="tag">{{ tag }}</span>
          </div>
        </div>

        <div class="panel">
          <h3 class="panel-title"><MessageCircle :size="16" /> 回复（{{ replies.length }}）</h3>
          <div v-if="replies.length">
            <div v-for="r in replies" :key="r.id" class="reply">
              <span class="avatar">{{ r.authorName.slice(0, 1) }}</span>
              <div class="reply-body">
                <div class="reply-head">
                  <strong>{{ r.authorName }}</strong>
                  <time>{{ r.createdAt }}</time>
                </div>
                <p>{{ r.content }}</p>
              </div>
            </div>
          </div>
          <p v-else class="muted text-sm">还没有回复，来做第一个回复的人吧。</p>

          <div class="form-field mt-2" style="margin-bottom: .6rem">
            <label for="reply">写下你的回复</label>
            <textarea id="reply" v-model="replyText" placeholder="友善交流，分享你的经验…"></textarea>
          </div>
          <button class="btn" @click="onReply"><Send :size="15" /> 发布回复</button>
        </div>
      </template>

      <div v-else class="panel empty-state">
        <p>讨论不存在或已被删除。</p>
        <RouterLink class="btn outline" to="/discussion">回到讨论区</RouterLink>
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
