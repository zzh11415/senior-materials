<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";

/**
 * 贡献方格图（把右栏空档变成"上传节奏"的硬证据）
 * - 12 周 × 7 天 = 84 格，每格 8px + 2px 间距 = 118px 宽，正好落进 152px 死区
 * - 四级明度用 --cx-cell-0..3（单色系，不引入新强调色）
 * - 进场：按列 stagger 34ms，scale .8→1 + 淡入
 * - 悬停：格子弹到 1.35 并显出 data-tip（纯 CSS，无第二层 JS 状态）
 */
const props = withDefaults(
  defineProps<{ dates: string[]; weeks?: number; label?: string }>(),
  {
    weeks: 12,
    label: "近 12 周上传节奏",
  },
);

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, { threshold: 0.4 });

interface Cell {
  week: number;
  day: number;
  count: number;
  tip: string;
}

const grid = computed<Cell[][]>(() => {
  const buckets = new Map<string, number>();
  for (const d of props.dates) {
    const dt = new Date(d);
    if (Number.isNaN(dt.getTime())) continue;
    const key = `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, "0")}-${String(dt.getDate()).padStart(2, "0")}`;
    buckets.set(key, (buckets.get(key) || 0) + 1);
  }

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  // 找到"本周五"作为右端锚点，往回推 weeks 周
  const end = new Date(today);
  end.setDate(end.getDate() + ((5 - end.getDay() + 7) % 7));

  const cols: Cell[][] = [];
  for (let w = props.weeks - 1; w >= 0; w--) {
    const colStart = new Date(end);
    colStart.setDate(colStart.getDate() - w * 7 - 5); // 周一为一列的起点
    const col: Cell[] = [];
    for (let d = 0; d < 7; d++) {
      const day = new Date(colStart);
      day.setDate(day.getDate() + d);
      const key = `${day.getFullYear()}-${String(day.getMonth() + 1).padStart(2, "0")}-${String(day.getDate()).padStart(2, "0")}`;
      const count = day > today ? -1 : buckets.get(key) || 0;
      col.push({
        week: props.weeks - w,
        day: d,
        count,
        tip: count < 0 ? "尚未开始" : `${key} · ${count} 份`,
      });
    }
    cols.push(col);
  }
  return cols;
});

function level(n: number): string {
  if (n < 0) return "var(--cx-line)";
  if (n === 0) return "var(--cx-cell-0)";
  if (n <= 1) return "var(--cx-cell-1)";
  if (n <= 3) return "var(--cx-cell-2)";
  return "var(--cx-cell-3)";
}

const total = computed(() =>
  grid.value.flat().reduce((s, c) => s + Math.max(0, c.count), 0),
);
</script>

<template>
  <figure ref="el" class="cx-contrib" :class="{ 'is-in': inView }">
    <figcaption class="cx-contrib__cap">
      <span class="cx-contrib__label">{{ label }}</span>
      <span class="cx-contrib__num cx-nums">{{ total }}</span>
    </figcaption>

    <div
      class="cx-contrib__grid"
      role="img"
      :aria-label="`${label}，共 ${total} 次上传`"
    >
      <div
        v-for="(col, ci) in grid"
        :key="ci"
        class="cx-contrib__col"
        :style="{ '--cx-col': ci }"
      >
        <span
          v-for="(cell, ri) in col"
          :key="ri"
          class="cx-contrib__cell"
          :class="{ 'is-blank': cell.count < 0 }"
          :style="{ background: level(cell.count), '--cx-cell-i': ri }"
          :data-tip="cell.tip"
        />
      </div>
    </div>

    <div class="cx-contrib__legend">
      <span>少</span>
      <i class="cx-contrib__key" style="background: var(--cx-cell-0)" />
      <i class="cx-contrib__key" style="background: var(--cx-cell-1)" />
      <i class="cx-contrib__key" style="background: var(--cx-cell-2)" />
      <i class="cx-contrib__key" style="background: var(--cx-cell-3)" />
      <span>多</span>
    </div>
  </figure>
</template>

<style scoped>
.cx-contrib {
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: max-content;
}

.cx-contrib__cap {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}
.cx-contrib__label {
  font-size: 11px;
  letter-spacing: 0.04em;
  color: var(--cx-ink-3);
  text-transform: none;
}
.cx-contrib__num {
  font-size: 15px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
}

.cx-contrib__grid {
  display: flex;
  gap: 3px;
}
.cx-contrib__col {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.cx-contrib__cell {
  position: relative;
  width: 8px;
  height: 8px;
  border-radius: 2.5px;
  opacity: 0;
  transform: scale(0.8);
  transition:
    opacity var(--cx-d-base) var(--cx-ease),
    transform var(--cx-d-base) var(--cx-spring);
  transition-delay: calc(var(--cx-col) * 34ms + var(--cx-cell-i) * 6ms);
}
.cx-contrib.is-in .cx-contrib__cell {
  opacity: 1;
  transform: scale(1);
}
.cx-contrib__cell.is-blank {
  background: transparent !important;
  box-shadow: inset 0 0 0 1px var(--cx-line);
  opacity: 0.5;
}

/* 悬停：该格抬起并显出日期气泡（纯 CSS） */
@media (hover: hover) and (pointer: fine) {
  .cx-contrib__cell:hover {
    transform: scale(1.35);
    z-index: 2;
  }
  .cx-contrib__cell:hover::after {
    content: attr(data-tip);
    position: absolute;
    bottom: calc(100% + 8px);
    left: 50%;
    transform: translateX(-50%);
    padding: 5px 8px;
    border-radius: var(--cx-r-sm);
    background: var(--cx-ink);
    color: var(--cx-page);
    font-size: 11px;
    font-family: var(--cx-font-mono);
    white-space: nowrap;
    pointer-events: none;
  }
}

.cx-contrib__legend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 10.5px;
  color: var(--cx-ink-3);
}
.cx-contrib__key {
  width: 8px;
  height: 8px;
  border-radius: 2.5px;
  display: inline-block;
}

@media (prefers-reduced-motion: reduce) {
  .cx-contrib__cell {
    opacity: 1;
    transform: none;
    transition-duration: 1ms;
    transition-delay: 0ms;
  }
}
</style>
