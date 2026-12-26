<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";
import type { TagItem } from "./types";

/**
 * 标签云：字号按热度分四档，进场时逐颗淡入上移。
 * 计数独立成右侧小圆徽章，不和课程名混成一行字。
 * 点一颗 = 带着这个筛选条件回列表。
 */
const props = withDefaults(defineProps<{ tags: TagItem[]; max?: number }>(), {
  max: 0,
});

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, {
  threshold: 0.1,
  rootMargin: "0px 0px 15% 0px",
});

const ceiling = computed(
  () => props.max || Math.max(1, ...props.tags.map((t) => t.weight ?? 0)),
);
const floor = computed(() =>
  props.tags.length ? Math.min(...props.tags.map((t) => t.weight ?? 0)) : 0,
);

/**
 * 字号分档按“这批权重自己的跨度”归一，而不是按绝对比例。
 * 一门课 4 份、其余 3 份时，绝对比例（3/4 = 0.75）会把七颗全推成最大档，
 * 标签云就变成一排行数相同的字——归一到 [min, max] 才有层次感。
 */
function tier(t: TagItem): number {
  const r = ratio(t);
  if (r > 0.66) return 0;
  if (r > 0.33) return 1;
  if (r > 0.12) return 2;
  return 3;
}

/** 归一到 [0,1]：给字号做连续插值用 */
function ratio(t: TagItem): number {
  const span = ceiling.value - floor.value;
  return span > 0 ? ((t.weight ?? 0) - floor.value) / span : 0.5;
}
</script>

<template>
  <div ref="el" class="cx-cloud" :class="{ 'is-in': inView }" role="list">
    <component
      v-for="(t, i) in tags"
      :key="t.id"
      :is="t.to ? 'RouterLink' : 'span'"
      role="listitem"
      class="cx-cloud__t"
      :class="[`is-t${tier(t)}`]"
      :style="{
        '--r': ratio(t),
        transitionDelay: `${Math.min(i, 18) * 22}ms`,
      }"
      :to="t.to || undefined"
    >
      <span class="cx-cloud__name">{{ t.label }}</span>
      <em v-if="t.weight" class="cx-cloud__n cx-nums">{{ t.weight }}</em>
    </component>
    <p v-if="!tags.length" class="cx-cloud__none">这一页还数不出热门标签。</p>
  </div>
</template>

<style scoped>
.cx-cloud {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 8px;
}
.cx-cloud__none {
  margin: 0;
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-3);
}
.cx-cloud__t {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 3px 4px 3px 10px;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface-2);
  color: var(--cx-ink-2);
  text-decoration: none;
  line-height: 1.4;
  opacity: 0;
  transform: translateY(6px);
  transition:
    opacity var(--cx-d-slow) var(--cx-ease),
    transform var(--cx-d-slow) var(--cx-spring),
    border-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease),
    background var(--cx-d-micro) var(--cx-ease);
}
.cx-cloud.is-in .cx-cloud__t {
  opacity: 1;
  transform: translateY(0);
}
/* 字号跟权重连续插值，而不是分四档跳：
   8 个标签里 6 个权重相同时，分档会把整片糊成一个大小；
   连续插值至少能看出谁多谁少。档位只用来加重底色与字重。 */
.cx-cloud__name {
  font-size: calc(var(--cx-fs-micro) + 4px * var(--r, 0.5));
}
/* 计数徽章：固定字号、独立圆底，不再跟着标签字号一起变大变小 */
.cx-cloud__n {
  flex: none;
  min-width: 20px;
  height: 20px;
  padding: 0 5px;
  display: inline-grid;
  place-items: center;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  font-style: normal;
  font-size: 11px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  line-height: 1;
  color: var(--cx-ink-2);
}
.cx-cloud__t.is-t0 {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
  background: var(--cx-accent-soft);
  border-color: transparent;
}
.cx-cloud__t.is-t0 .cx-cloud__n {
  background: var(--cx-accent);
  border-color: transparent;
  color: var(--cx-accent-ink);
}
.cx-cloud__t.is-t1 {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
}
.cx-cloud__t.is-t3 {
  color: var(--cx-ink-2);
}
@media (hover: hover) and (pointer: fine) {
  .cx-cloud__t:hover {
    color: var(--cx-accent);
    border-color: var(--cx-accent-soft);
    background: var(--cx-surface);
    transform: translateY(-2px);
  }
  .cx-cloud__t.is-t0:hover {
    background: var(--cx-accent-soft);
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-cloud__t {
    transition: none;
    opacity: 1;
    transform: none;
  }
}
</style>
