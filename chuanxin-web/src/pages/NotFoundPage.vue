<script setup lang="ts">
import { RouterLink } from "vue-router";
import CxButton from "@/components/ui/CxButton.vue";
import CxEyeMascot from "@/components/motion/CxEyeMascot.vue";
</script>

<template>
  <div class="cx-404">
    <CxEyeMascot
      class="cx-404__mascot"
      :size="132"
      mood="curious"
      label="小薪在张望"
    />
    <p class="cx-eyebrow">404</p>
    <h1>这个地址<br />没有对应的页面</h1>
    <p class="cx-lead">资料可能已被下架，或者链接写错了。</p>
    <div
      class="cx-row"
      style="justify-content: center; margin-top: var(--cx-s-6)"
    >
      <CxButton :to="{ name: 'home' }" variant="primary" size="lg" icon="home"
        >回到首页</CxButton
      >
      <RouterLink class="cx-404__alt" :to="{ name: 'materials' }"
        >浏览资料库 →</RouterLink
      >
    </div>
  </div>
</template>

<style scoped>
.cx-404 {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--cx-s-4);
  text-align: center;
  padding: var(--cx-s-6);
  background: var(--cx-page);
}
.cx-404 h1 {
  font-size: clamp(36px, 6vw, 72px);
  margin-top: var(--cx-s-3);
}
.cx-404__mascot {
  margin-bottom: var(--cx-s-2);
}
.cx-404__alt {
  color: var(--cx-accent);
  font-weight: var(--cx-fw-strong);
  font-size: var(--cx-fs-small);
}
</style>
