<script setup lang="ts">
import { BookOpen, ClipboardCheck, FileText, MessageCircle, Upload, Users } from 'lucide-vue-next'
import { mockCourses, mockDiscussions, mockMaterials } from '../../data/mock'

const stats = [
  { label: '资料总数', value: mockMaterials.length, icon: FileText },
  { label: '待审核', value: mockMaterials.filter((m) => m.status === 'PENDING').length, icon: ClipboardCheck },
  { label: '课程数量', value: mockCourses.length, icon: BookOpen },
  { label: '讨论帖', value: mockDiscussions.length, icon: MessageCircle },
  { label: '注册用户', value: 128, icon: Users },
]
</script>

<template>
  <div>
    <div class="admin-head">
      <h1>后台概览</h1>
      <span class="tag">演示数据</span>
    </div>

    <div class="stat-grid">
      <div v-for="s in stats" :key="s.label" class="stat-card">
        <component :is="s.icon" :size="18" />
        <strong>{{ s.value }}</strong>
        <span>{{ s.label }}</span>
      </div>
    </div>

    <div class="section-head"><h2>快捷入口</h2></div>
    <div class="quick-links">
      <RouterLink class="quick-link" :to="{ name: 'admin-audit' }"><ClipboardCheck :size="17" /> 审核待处理资料</RouterLink>
      <RouterLink class="quick-link" :to="{ name: 'admin-courses' }"><BookOpen :size="17" /> 维护课程列表</RouterLink>
      <RouterLink class="quick-link" to="/upload"><Upload :size="17" /> 上传一份资料</RouterLink>
      <RouterLink class="quick-link" to="/discussion"><MessageCircle :size="17" /> 查看讨论区</RouterLink>
    </div>
  </div>
</template>
