<script setup lang="ts">
import { computed, ref } from 'vue'
import { Download, FileText, Flame, Search } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { mockCourses, mockMaterials } from '../data/mock'

const TYPE_LABELS: Record<string, string> = { NOTE: '笔记', EXAM: '真题', PROJECT: '项目', OTHER: '其他' }
const types = [
  { value: 'NOTE', label: '笔记' },
  { value: 'EXAM', label: '真题' },
  { value: 'PROJECT', label: '项目' },
  { value: 'OTHER', label: '其他' },
]

const keyword = ref('')
const activeCourse = ref<number | null>(null)
const activeType = ref<string | null>(null)

const filtered = computed(() =>
  mockMaterials
    .filter((m) => m.status === 'APPROVED')
    .filter((m) => !keyword.value || m.title.includes(keyword.value) || (m.description ?? '').includes(keyword.value))
    .filter((m) => activeCourse.value == null || m.courseId === activeCourse.value)
    .filter((m) => !activeType.value || m.type === activeType.value),
)

function typeLabel(t: string) {
  return TYPE_LABELS[t] ?? '资料'
}

function toggleCourse(id: number) {
  activeCourse.value = activeCourse.value === id ? null : id
}

function toggleType(value: string) {
  activeType.value = activeType.value === value ? null : value
}
</script>

<template>
  <div>
    <PageHeader
      eyebrow="CHUANXIN LIBRARY"
      title="把走过弯路，变成下一届的捷径"
      subtitle="课程笔记、期末真题、课程设计……来自学长学姐的真实积累，按课程与类型快速筛选。"
    >
      <div class="search-bar" style="width: min(560px, 100%)">
        <Search :size="17" />
        <input v-model="keyword" type="search" placeholder="搜索资料标题、课程或关键词…" />
      </div>
    </PageHeader>

    <div class="page-body">
      <div class="page-inner wide">
        <div class="panel" style="padding: 1.1rem 1.3rem">
          <div class="filter-bar" style="margin-top: 0">
            <span class="muted text-sm" style="margin-right: .2rem">课程</span>
            <button
              v-for="c in mockCourses"
              :key="c.id"
              class="cat-btn"
              :class="{ active: activeCourse === c.id }"
              @click="toggleCourse(c.id)"
            >
              {{ c.name }}<small>{{ c.materialCount }}</small>
            </button>
          </div>
          <div class="filter-bar">
            <span class="muted text-sm" style="margin-right: .2rem">类型</span>
            <button
              v-for="t in types"
              :key="t.value"
              class="cat-btn"
              :class="{ active: activeType === t.value }"
              @click="toggleType(t.value)"
            >
              {{ t.label }}
            </button>
            <button v-if="activeCourse || activeType || keyword" class="cat-btn" @click="activeCourse = null; activeType = null; keyword = ''">
              清空筛选
            </button>
          </div>
        </div>

        <div class="section-head">
          <h2>资料列表</h2>
          <span class="section-note">共 {{ filtered.length }} 份资料</span>
        </div>

        <div v-if="filtered.length" class="material-grid">
          <RouterLink
            v-for="m in filtered"
            :key="m.id"
            class="material-card"
            :to="`/material/${m.id}`"
          >
            <div class="mc-top">
              <span class="mc-icon"><FileText :size="19" /></span>
              <span class="tag accent">{{ typeLabel(m.type) }}</span>
            </div>
            <h3>{{ m.title }}</h3>
            <p class="mc-desc">{{ m.description }}</p>
            <div class="row" style="gap: .35rem">
              <span v-for="tag in m.tags" :key="tag" class="tag">{{ tag }}</span>
            </div>
            <div class="mc-meta">
              <span><Flame :size="12" />{{ m.uploaderName }}</span>
              <span class="dot"></span>
              <span>{{ m.courseName }}</span>
              <span class="spacer"><Download :size="12" />{{ m.downloadCount }}</span>
            </div>
          </RouterLink>
        </div>

        <div v-else class="empty-state">
          <FileText :size="34" />
          <p>没有匹配的资料，换个关键词试试。</p>
        </div>

        <div class="pager">
          <button disabled>上一页</button>
          <button class="active">1</button>
          <button disabled>下一页</button>
        </div>
      </div>
    </div>
  </div>
</template>
