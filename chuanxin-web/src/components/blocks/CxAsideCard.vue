<script setup lang="ts">
import CxIcon from "@/components/ui/CxIcon.vue";

/**
 * 侧栏卡片外壳：标题 + 可选跳转。列表页右侧死区的最小单元。
 */
withDefaults(
  defineProps<{
    title: string;
    icon?: string;
    hint?: string;
    more?: string;
    to?: string;
  }>(),
  { icon: "", hint: "", more: "", to: "" },
);
</script>

<template>
  <section class="cx-aside-card">
    <header class="cx-aside-card__hd">
      <CxIcon v-if="icon" :name="icon" :size="15" class="cx-aside-card__ico" />
      <h3 class="cx-aside-card__t">{{ title }}</h3>
      <RouterLink v-if="to" class="cx-aside-card__more" :to="to">{{
        more || "更多"
      }}</RouterLink>
      <span v-else-if="more" class="cx-aside-card__more is-plain">{{
        more
      }}</span>
    </header>
    <p v-if="hint" class="cx-aside-card__hint">{{ hint }}</p>
    <div class="cx-aside-card__bd">
      <slot />
    </div>
  </section>
</template>

<style scoped>
.cx-aside-card {
  padding: var(--cx-s-5);
  border-radius: var(--cx-r-xl);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
}
.cx-aside-card__hd {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: var(--cx-s-4);
}
.cx-aside-card__ico {
  color: var(--cx-ink-3);
}
.cx-aside-card__t {
  margin: 0;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
  color: var(--cx-ink);
}
.cx-aside-card__more {
  margin-left: auto;
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
  text-decoration: none;
  white-space: nowrap;
  transition: color var(--cx-d-micro) var(--cx-ease);
}
.cx-aside-card__more:hover {
  color: var(--cx-accent);
}
.cx-aside-card__more.is-plain {
  color: var(--cx-ink-3);
}
.cx-aside-card__hint {
  margin: -6px 0 var(--cx-s-4);
  font-size: var(--cx-fs-micro);
  line-height: 1.5;
  color: var(--cx-ink-3);
}
.cx-aside-card__bd {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
</style>
