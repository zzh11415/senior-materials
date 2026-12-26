<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";
import type { RankItem } from "./types";

/**
 * 排行榜：序号色块 + 标题 + 右对齐数值；下方是带轨道的明确进度条
 * （轨道 = --cx-surface-3，填充 = 统一强调色 --cx-accent）。
 * 填充在进视口时从 0 长起来（transition，不用 JS 算帧）。
 */
const props = withDefaults(
  defineProps<{ items: RankItem[]; unit?: string }>(),
  { unit: "" },
);

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, {
  threshold: 0.1,
  rootMargin: "0px 0px 15% 0px",
});
const max = computed(() => Math.max(1, ...props.items.map((i) => i.value)));
</script>

<template>
  <ol ref="el" class="cx-rank" :class="{ 'is-in': inView }">
    <li v-for="(it, i) in items" :key="it.id" class="cx-rank__row">
      <component
        :is="it.to ? 'RouterLink' : 'div'"
        class="cx-rank__link"
        :to="it.to || undefined"
      >
        <span class="cx-rank__n cx-nums" :class="{ 'is-top': i < 3 }">{{
          i + 1
        }}</span>
        <span class="cx-rank__body">
          <span class="cx-rank__t">{{ it.label }}</span>
          <span v-if="it.sub" class="cx-rank__s">{{ it.sub }}</span>
        </span>
        <span class="cx-rank__v cx-nums">
          <b>{{ it.value }}</b>
          <i v-if="unit">{{ unit }}</i>
        </span>
      </component>
      <span class="cx-rank__track" aria-hidden="true">
        <i
          class="cx-rank__fill"
          :style="{
            '--w': `${(it.value / max) * 100}%`,
            transitionDelay: `${i * 40}ms`,
          }"
        />
      </span>
    </li>
  </ol>
</template>

<style scoped>
.cx-rank {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.cx-rank__row {
  min-width: 0;
}
.cx-rank__link {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  padding: 7px 6px 6px;
  border-radius: var(--cx-r-md);
  text-decoration: none;
  color: inherit;
  transition: background var(--cx-d-micro) var(--cx-ease);
}
@media (hover: hover) and (pointer: fine) {
  .cx-rank__link:hover {
    background: var(--cx-surface-2);
  }
  .cx-rank__link:hover .cx-rank__t {
    color: var(--cx-accent);
  }
}
/* 序号色块：前三名用强调色软底，其余中性色块 */
.cx-rank__n {
  flex: 0 0 22px;
  height: 22px;
  display: grid;
  place-items: center;
  border-radius: 7px;
  background: var(--cx-surface-3);
  font-size: 11.5px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  color: var(--cx-ink-2);
}
.cx-rank__n.is-top {
  background: var(--cx-accent-soft);
  color: var(--cx-accent);
}
.cx-rank__body {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding-top: 1px;
}
.cx-rank__t {
  font-size: 13.5px;
  font-weight: var(--cx-fw-body);
  color: var(--cx-ink);
  line-height: 1.38;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--cx-d-micro) var(--cx-ease);
}
.cx-rank__s {
  font-size: 12px;
  color: var(--cx-ink-2);
}
.cx-rank__v {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 1px;
  padding-top: 1px;
  white-space: nowrap;
  line-height: 1.2;
}
.cx-rank__v b {
  font-size: 14px;
  font-weight: 700;
  color: var(--cx-ink);
}
.cx-rank__v i {
  font-style: normal;
  font-size: 11px;
  color: var(--cx-ink-2);
}
/* 明确进度条：有轨道底，与标题左对齐，行间距用 padding 撑开 */
.cx-rank__track {
  display: block;
  height: 4px;
  margin: 1px 6px 7px 37px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-3);
  overflow: hidden;
}
.cx-rank__fill {
  display: block;
  height: 100%;
  width: 0;
  border-radius: inherit;
  background: var(--cx-accent);
  transition: width var(--cx-d-enter) var(--cx-ease-out);
}
.cx-rank.is-in .cx-rank__fill {
  width: var(--w);
}
@media (prefers-reduced-motion: reduce) {
  .cx-rank__fill {
    transition: none;
    width: var(--w);
  }
  .cx-rank__link,
  .cx-rank__t {
    transition: none;
  }
}
</style>
