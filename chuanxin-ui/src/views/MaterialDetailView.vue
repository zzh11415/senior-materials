<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ArrowLeft, Calendar, Download, FileQuestion, FileText,
  HardDrive, Tag, UserRound,
} from 'lucide-vue-next'
import { mockMaterials } from '../data/mock'

const route = useRoute()
const router = useRouter()

const toast = ref('')
const downloaded = ref(false)

const material = computed(() =>
  mockMaterials.find((m) => String(m.id) === String(route.params.id)) ?? null,
)

const related = computed(() =>
  mockMaterials
    .filter((m) => m.id !== material.value?.id && m.courseId === material.value?.courseId)
    .slice(0, 3),
)

function formatSize(bytes?: number | null) {
  if (!bytes) return '未知'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + ' KB'
  return (bytes / 1024 / 1024).toFixed(1) + ' MB'
}

function onDownload() {
  downloaded.value = true
  toast.value = '演示环境：已模拟下载（尚未连接后端）'
  window.setTimeout(() => (toast.value = ''), 2200)
}
</script>

<template>
  <div class="page-body">
    <div class="page-inner">
      <button class="btn ghost sm" style="margin-bottom: 1rem" @click="router.back()">
        <ArrowLeft :size="15" /> 返回
      </button>

      <template v-if="material">
        <div class="detail-layout">
          <div>
            <div class="panel" style="margin-bottom: 1rem">
              <div class="row" style="margin-bottom: .6rem">
                <span class="tag accent">{{ material.courseName }}</span>
                <span class="tag">{{ material.type }}</span>
              </div>
              <h1 class="detail-title">{{ material.title }}</h1>
              <div class="meta-line">
                <span><UserRound :size="13" />{{ material.uploaderName }}</span>
                <span><Calendar :size="13" />{{ material.createdAt }}</span>
                <span><Download :size="13" />{{ material.downloadCount }} 次下载</span>
              </div>

              <div class="prose mt-2">
                <p>{{ material.description }}</p>
                <p>资料由 {{ material.uploaderName }} 上传，仅供学习交流使用。如涉及版权问题，请联系管理员处理。</p>
              </div>

              <div class="row mt-2">
                <button class="btn" :disabled="downloaded" @click="onDownload">
                  <Download :size="15" /> {{ downloaded ? '已下载' : '下载资料' }}
                </button>
                <RouterLink class="btn outline" to="/discussion">去讨论区提问</RouterLink>
              </div>
            </div>

            <div v-if="related.length" class="panel">
              <h3 class="panel-title"><FileText :size="16" /> 同课程资料</h3>
              <div class="material-grid">
                <RouterLink v-for="r in related" :key="r.id" class="material-card" :to="`/material/${r.id}`">
                  <h3>{{ r.title }}</h3>
                  <p class="mc-desc">{{ r.description }}</p>
                  <div class="mc-meta"><span>{{ r.uploaderName }}</span><span class="spacer">{{ r.downloadCount }} 次下载</span></div>
                </RouterLink>
              </div>
            </div>
          </div>

          <aside>
            <div class="side-card">
              <h4><HardDrive :size="15" /> 文件信息</h4>
              <div class="kv"><span>文件名</span><span>{{ material.fileName }}</span></div>
              <div class="kv"><span>大小</span><span>{{ formatSize(material.fileSize) }}</span></div>
              <div class="kv"><span>上传时间</span><span>{{ material.createdAt }}</span></div>
              <div class="kv"><span>审核状态</span><span><span class="tag ok">已通过</span></span></div>
            </div>
            <div class="side-card">
              <h4><Tag :size="15" /> 标签</h4>
              <div class="row" style="gap: .35rem">
                <span v-for="tag in material.tags" :key="tag" class="tag">{{ tag }}</span>
              </div>
            </div>
          </aside>
        </div>
      </template>

      <div v-else class="panel empty-state">
        <FileQuestion :size="36" />
        <p>资料不存在或已被删除。</p>
        <RouterLink class="btn outline" to="/">回到资料库</RouterLink>
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
