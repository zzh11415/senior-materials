<script setup lang="ts">
import { ref } from "vue";
import { useInView } from "@/composables/useInView";

/**
 * 清单：进场时逐条点亮，勾是描边动画（stroke-dashoffset），不是贴上去的图标。
 * 用在「提问指南」「上传须知」这类需要一眼扫完的地方。
 */
withDefaults(defineProps<{ items: string[]; accent?: boolean }>(), {
  accent: false,
});

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, {
  threshold: 0.1,
  rootMargin: "0px 0px 15% 0px",
});
</script>

<template>
  <ul
    ref="el"
    class="cx-check"
    :class="{ 'is-in': inView, 'is-accent': accent }"
  >
    <li
      v-for="(t, i) in items"
      :key="t"
      class="cx-check__i"
      :style="{ transitionDelay: `${i * 70}ms` }"
    >
      <span class="cx-check__box" aria-hidden="true">
        <svg
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="3"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <path d="M20 6 9 17l-5-5" />
        </svg>
      </span>
      <span class="cx-check__t">{{ t }}</span>
    </li>
  </ul>
</template>

<style scoped>
.cx-check {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-2);
}
.cx-check__i {
  display: flex;
  align-items: flex-start;
  gap: var(--cx-s-2);
  opacity: 0;
  transform: translateX(-6px);
  transition:
    opacity var(--cx-d-slow) var(--cx-ease),
    transform var(--cx-d-slow) var(--cx-spring);
}
.cx-check.is-in .cx-check__i {
  opacity: 1;
  transform: translateX(0);
}
.cx-check__box {
  flex: none;
  width: 17px;
  height: 17px;
  margin-top: 2px;
  border-radius: var(--cx-r-sm);
  border: 0.5px solid var(--cx-line-2);
  background: var(--cx-surface-3);
  color: var(--cx-ink-3);
  display: grid;
  place-items: center;
}
.cx-check.is-accent .cx-check__box {
  color: var(--cx-accent);
  border-color: var(--cx-accent-soft);
  background: var(--cx-surface);
}
.cx-check__box svg {
  width: 11px;
  height: 11px;
}
/* 勾：由左下往右上描出来 */
.cx-check__box path {
  stroke-dasharray: 30;
  stroke-dashoffset: 30;
  transition: stroke-dashoffset var(--cx-d-slow) var(--cx-ease-out);
}
.cx-check.is-in .cx-check__box path {
  stroke-dashoffset: 0;
}
.cx-check__t {
  font-size: var(--cx-fs-small);
  line-height: 1.6;
  color: var(--cx-ink-2);
}
@media (prefers-reduced-motion: reduce) {
  .cx-check__i,
  .cx-check__box path {
    transition: none;
    opacity: 1;
    transform: none;
    stroke-dashoffset: 0;
  }
}
</style>
