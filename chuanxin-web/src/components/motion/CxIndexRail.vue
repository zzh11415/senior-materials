<script setup lang="ts">
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
  watch,
} from "vue";

/**
 * 左栏分区索引轨 —— 它同时是「目录」和「滚动进度」
 * - 编号常显：01…05 一直看得见，读起来才是一份目录，而不是只有当前项才出现的装饰
 * - 进度线：填充到「当前章节的圆点」为止（不是整页滚动比例），线停在哪一格就是哪一章
 * - 当前章节：编号与圆点转成统一蓝，未选中整排降到低权重灰
 * - 交互：点击平滑滚动，滚动时 IntersectionObserver 自动更新当前章节
 * - 降级：≤1100px 由父级隐藏；prefers-reduced-motion 关掉补间
 */
const props = withDefaults(
  defineProps<{
    items: { id: string; num: string; label: string }[];
    offset?: number;
  }>(),
  {
    offset: 92,
  },
);

const active = ref(0);
const railEl = ref<HTMLElement | null>(null);
const nodeEls = ref<(HTMLElement | null)[]>([]);
/** 进度线从轨道顶部到当前圆点中心的距离（px） */
const fillPx = ref(0);

let io: IntersectionObserver | null = null;
let ro: ResizeObserver | null = null;

function setNode(el: unknown, i: number) {
  nodeEls.value[i] = el instanceof HTMLElement ? el : null;
}

function measure() {
  const rail = railEl.value;
  const node = nodeEls.value[active.value];
  if (!rail || !node) return;
  const rr = rail.getBoundingClientRect();
  const nr = node.getBoundingClientRect();
  fillPx.value = Math.max(0, nr.top - rr.top + nr.height / 2);
}

const filled = computed(() => `${fillPx.value.toFixed(1)}px`);

onMounted(() => {
  const els = props.items
    .map((i) => document.getElementById(i.id))
    .filter((e): e is HTMLElement => !!e);
  if (!els.length) return;
  io = new IntersectionObserver(
    (entries) => {
      // 取交叉面积比最大且已进视口的那个作为当前分区
      let best = -1;
      let bestRatio = 0;
      for (const e of entries) {
        if (e.isIntersecting && e.intersectionRatio > bestRatio) {
          bestRatio = e.intersectionRatio;
          best = els.indexOf(e.target as HTMLElement);
        }
      }
      if (best >= 0) active.value = best;
    },
    { rootMargin: `-40% 0px -50% 0px`, threshold: [0, 0.2, 0.5, 0.8, 1] },
  );
  els.forEach((el) => io!.observe(el));

  nextTick(measure);
  if (typeof ResizeObserver !== "undefined") {
    ro = new ResizeObserver(measure);
    if (railEl.value) ro.observe(railEl.value);
  }
  window.addEventListener("resize", measure);
});

watch(active, () => nextTick(measure));

onBeforeUnmount(() => {
  io?.disconnect();
  ro?.disconnect();
  window.removeEventListener("resize", measure);
});

function jump(id: string) {
  const el = document.getElementById(id);
  if (!el) return;
  const y = el.getBoundingClientRect().top + window.scrollY - props.offset;
  window.scrollTo({ top: y, behavior: "smooth" });
}
</script>

<template>
  <nav ref="railEl" class="cx-rail" aria-label="页面分区索引">
    <span class="cx-rail__line" />
    <span
      class="cx-rail__fill"
      :style="{ height: filled }"
      aria-hidden="true"
    />
    <button
      v-for="(it, i) in items"
      :key="it.id"
      :ref="(el) => setNode(el, i)"
      class="cx-rail__node"
      :class="{ 'is-active': i === active }"
      :aria-current="i === active ? 'true' : undefined"
      type="button"
      @click="jump(it.id)"
    >
      <span class="cx-rail__tag cx-mono">{{ it.num }}</span>
      <span class="cx-rail__dot" />
      <span class="cx-rail__label">{{ it.label }}</span>
    </button>
  </nav>
</template>

<style scoped>
.cx-rail {
  position: fixed;
  left: var(--cx-gutter);
  top: 50%;
  transform: translateY(-50%);
  z-index: var(--cx-z-rail);
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 4px 0;
}

/* 发丝线轨道：从第一格上方延伸到最后一格下方 */
.cx-rail__line,
.cx-rail__fill {
  position: absolute;
  left: 15px;
  top: -12px;
  bottom: -12px;
  width: var(--cx-rail-w);
  pointer-events: none;
}
.cx-rail__line {
  background: var(--cx-line-2);
}
/* 进度线：高度由 JS 量到当前圆点，补间而不是 scroll timeline —— 这样线停在哪一格是明确的 */
.cx-rail__fill {
  bottom: auto;
  height: 0;
  background: var(--cx-accent);
  transition: height var(--cx-d-slow) var(--cx-ease-out);
}

.cx-rail__node {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 1px 10px 1px 0;
  background: none;
  border: 0;
  cursor: pointer;
  /* 未选中：整排降权，只留可读下限以上的灰 */
  color: var(--cx-ink-3);
  font-family: inherit;
  transition:
    color var(--cx-d-base) var(--cx-ease),
    transform var(--cx-d-base) var(--cx-spring);
}

.cx-rail__tag {
  width: 15px;
  flex: none;
  text-align: right;
  font-size: 10.5px;
  letter-spacing: 0.04em;
  opacity: 0.62;
  transition:
    opacity var(--cx-d-base) var(--cx-ease),
    color var(--cx-d-base) var(--cx-ease);
}

.cx-rail__dot {
  width: 7px;
  height: 7px;
  flex: none;
  border-radius: var(--cx-r-full);
  background: var(--cx-page);
  border: 1.5px solid var(--cx-line-2);
  transition:
    transform var(--cx-d-base) var(--cx-spring),
    border-color var(--cx-d-base) var(--cx-ease),
    background-color var(--cx-d-base) var(--cx-ease);
}

.cx-rail__label {
  font-size: 12.5px;
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
  white-space: nowrap;
  opacity: 0.66;
  transition:
    opacity var(--cx-d-base) var(--cx-ease),
    color var(--cx-d-base) var(--cx-ease);
}

.cx-rail__node:hover .cx-rail__tag,
.cx-rail__node:hover .cx-rail__label {
  opacity: 1;
}
.cx-rail__node:hover .cx-rail__dot {
  border-color: var(--cx-ink-3);
}

/* 当前章节：蓝色编号 + 蓝色实心点，标签转成主墨色 */
.cx-rail__node.is-active {
  color: var(--cx-accent);
  transform: translateX(2px);
}
.cx-rail__node.is-active .cx-rail__tag {
  opacity: 1;
  color: var(--cx-accent);
  font-weight: 700;
}
.cx-rail__node.is-active .cx-rail__dot {
  background: var(--cx-accent);
  border-color: var(--cx-accent);
  transform: scale(1.5);
}
.cx-rail__node.is-active .cx-rail__label {
  opacity: 1;
  color: var(--cx-ink);
}

/* 触屏与窄屏：整条轨道退场，避免遮挡正文 */
@media (max-width: 1100px) {
  .cx-rail {
    display: none;
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-rail__fill {
    transition: none;
  }
  .cx-rail__node,
  .cx-rail__dot,
  .cx-rail__tag,
  .cx-rail__label {
    transition-duration: 1ms;
  }
}
</style>
