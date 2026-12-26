<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { FileText, Trash2, Upload } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { mockMaterials } from '../data/mock'
import type { MaterialVO } from '../types'

const route = useRoute()
const list = ref<MaterialVO[]>(mockMaterials.slice(0, 4))
const toast = ref('')

const STATUS: Record<string, { label: string; cls: string }> = {
  APPROVED: { label: '已通过', cls: 'ok' },
  PENDING: { label: '审核中', cls: 'warn' },
  REJECTED: { label: '未通过', cls: 'bad' },
}

function remove(id: number) {
  list.value = list.value.filter((m) => m.id !== id)
  toast.value = '已删除（演示数据）'
  window.setTimeout(() => (toast.value = ''), 2000)
}

onMounted(() => {
  if (route.query.uploaded === '1') {
    toast.value = '资料已提交审核（演示环境）'
    window.setTimeout(() => (toast.value = ''), 2200)
  }
})
</script>

<template>
  <div>
    <PageHeader eyebrow="MY UPLOADS" title="我的资料" subtitle="查看自己上传过的资料与审核状态。" />

    <div class="page-body">
      <div class="page-inner">
        <div class="section-head">
          <h2>上传记录</h2>
          <RouterLink class="btn sm" to="/upload"><Upload :size="14" /> 上传新资料</RouterLink>
        </div>

        <div class="panel" style="padding: 1rem 1.2rem">
          <div v-if="list.length" class="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>标题</th>
                  <th>课程</th>
                  <th>状态</th>
                  <th>下载</th>
                  <th>上传时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="m in list" :key="m.id">
                  <td>
                    <RouterLink :to="`/material/${m.id}`">{{ m.title }}</RouterLink>
                  </td>
                  <td>{{ m.courseName }}</td>
                  <td>
                    <span class="tag" :class="STATUS[m.status]?.cls">{{ STATUS[m.status]?.label }}</span>
                  </td>
                  <td class="num">{{ m.downloadCount }}</td>
                  <td class="muted">{{ m.createdAt }}</td>
                  <td>
                    <div class="row-actions">
                      <RouterLink class="btn ghost sm" :to="`/material/${m.id}`">查看</RouterLink>
                      <button class="btn danger sm" @click="remove(m.id)"><Trash2 :size="13" /> 删除</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-else class="empty-state">
            <FileText :size="34" />
            <p>还没有上传过资料。</p>
          </div>
        </div>
      </div>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
