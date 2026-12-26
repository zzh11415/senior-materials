<script setup lang="ts">
import { computed, ref } from 'vue'
import { MessageCircle, MessagesSquare, Search } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { mockDiscussions } from '../data/mock'

const keyword = ref('')

const filtered = computed(() =>
  mockDiscussions.filter((d) => !keyword.value || d.title.includes(keyword.value) || (d.content ?? '').includes(keyword.value)),
)
</script>

<template>
  <div>
    <PageHeader
      eyebrow="DISCUSSION"
      title="讨论区"
      subtitle="课程疑问、经验分享、资料求助……在这里和同学、学长学姐交流。"
    >
      <div class="search-bar" style="width: min(520px, 100%)">
        <Search :size="17" />
        <input v-model="keyword" type="search" placeholder="搜索讨论标题…" />
      </div>
    </PageHeader>

    <div class="page-body">
      <div class="page-inner">
        <div class="section-head">
          <h2>最新讨论</h2>
          <span class="section-note">{{ filtered.length }} 条</span>
        </div>

        <div v-if="filtered.length" class="discussion-list">
          <RouterLink v-for="d in filtered" :key="d.id" class="discussion-card" :to="`/discussion/${d.id}`">
            <div class="row" style="justify-content: space-between">
              <h3>{{ d.title }}</h3>
              <span class="tag"><MessageCircle :size="12" /> {{ d.replyCount }}</span>
            </div>
            <p>{{ d.content }}</p>
            <div class="meta-line">
              <span>{{ d.authorName }}</span>
              <span>{{ d.courseName }}</span>
              <span>{{ d.createdAt }}</span>
              <span v-for="tag in d.tags" :key="tag" class="tag">{{ tag }}</span>
            </div>
          </RouterLink>
        </div>

        <div v-else class="empty-state">
          <MessagesSquare :size="34" />
          <p>还没有匹配的讨论。</p>
        </div>
      </div>
    </div>
  </div>
</template>
