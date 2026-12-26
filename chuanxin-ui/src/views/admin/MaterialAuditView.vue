<script setup lang="ts">
import { computed, ref } from 'vue'
import { Check, ClipboardCheck, X } from 'lucide-vue-next'
import { mockMaterials } from '../../data/mock'
import type { MaterialVO, MaterialStatus } from '../../types'

const list = ref<MaterialVO[]>(mockMaterials.filter((m) => m.status === 'PENDING'))
const decided = ref<Array<{ id: number; title: string; result: MaterialStatus }>>([])
const toast = ref('')

const remaining = computed(() => list.value.length)

function decide(m: MaterialVO, result: MaterialStatus) {
  list.value = list.value.filter((item) => item.id !== m.id)
  decided.value.unshift({ id: m.id, title: m.title, result })
  toast.value = result === 'APPROVED' ? `已通过：${m.title}` : `已驳回：${m.title}`
  window.setTimeout(() => (toast.value = ''), 2200)
}
</script>

<template>
  <div>
    <div class="admin-head">
      <h1>资料审核</h1>
      <span class="section-note">{{ remaining }} 份待处理</span>
    </div>

    <div class="panel" style="padding: 1rem 1.2rem">
      <div v-if="list.length" class="table-wrap">
        <table>
          <thead>
            <tr><th>标题</th><th>上传者</th><th>课程</th><th>类型</th><th>上传时间</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="m in list" :key="m.id">
              <td>{{ m.title }}</td>
              <td>{{ m.uploaderName }}</td>
              <td>{{ m.courseName }}</td>
              <td><span class="tag">{{ m.type }}</span></td>
              <td class="muted">{{ m.createdAt }}</td>
              <td>
                <div class="row-actions">
                  <button class="btn sm" @click="decide(m, 'APPROVED')"><Check :size="13" /> 通过</button>
                  <button class="btn danger sm" @click="decide(m, 'REJECTED')"><X :size="13" /> 驳回</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state">
        <ClipboardCheck :size="34" />
        <p>待审核队列已清空。</p>
      </div>
    </div>

    <div v-if="decided.length" class="panel" style="padding: 1rem 1.2rem">
      <h3 class="panel-title">本次处理记录</h3>
      <div class="table-wrap">
        <table>
          <thead><tr><th>标题</th><th>结果</th></tr></thead>
          <tbody>
            <tr v-for="d in decided" :key="d.id">
              <td>{{ d.title }}</td>
              <td>
                <span class="tag" :class="d.result === 'APPROVED' ? 'ok' : 'bad'">
                  {{ d.result === 'APPROVED' ? '已通过' : '已驳回' }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
