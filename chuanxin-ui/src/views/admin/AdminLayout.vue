<script setup lang="ts">
import { ArrowLeft, BookOpen, ClipboardCheck, LayoutDashboard } from 'lucide-vue-next'
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-side">
      <div class="admin-eyebrow">管理后台</div>
      <nav class="admin-nav">
        <RouterLink :to="{ name: 'admin-dashboard' }"><LayoutDashboard :size="16" /> 概览</RouterLink>
        <RouterLink :to="{ name: 'admin-audit' }"><ClipboardCheck :size="16" /> 资料审核</RouterLink>
        <RouterLink :to="{ name: 'admin-courses' }"><BookOpen :size="16" /> 课程管理</RouterLink>
      </nav>
      <div style="margin-top: .8rem; padding-top: .8rem; border-top: 1px dashed var(--line)">
        <RouterLink class="btn ghost sm" to="/" style="width: 100%"><ArrowLeft :size="14" /> 返回站点</RouterLink>
      </div>
    </aside>

    <section class="admin-main">
      <RouterView />
    </section>
  </div>
</template>
