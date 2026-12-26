<script setup lang="ts">
import CxCountUp from "@/components/motion/CxCountUp.vue";
import type { MiniStat } from "./types";

/** 一小排关键数字：侧栏顶部或分区之间，用来看，不是用来点的 */
const props = withDefaults(
  defineProps<{ items: MiniStat[]; cols?: number }>(),
  { cols: 0 },
);
</script>

<template>
  <dl
    class="cx-mini"
    :style="{ '--cx-mini-cols': String(props.cols || items.length) }"
  >
    <div v-for="s in items" :key="s.label" class="cx-mini__i">
      <dt>{{ s.label }}</dt>
      <dd class="cx-nums">
        <CxCountUp :value="s.value" :suffix="s.suffix" :duration="900" />
      </dd>
    </div>
  </dl>
</template>

<style scoped>
.cx-mini {
  display: grid;
  grid-template-columns: repeat(var(--cx-mini-cols, 3), minmax(0, 1fr));
  gap: var(--cx-s-2);
  margin: 0;
}
.cx-mini__i {
  padding: var(--cx-s-3);
  border-radius: var(--cx-r-md);
  background: var(--cx-surface-3);
  min-width: 0;
}
.cx-mini dt {
  font-size: 10.5px;
  color: var(--cx-ink-3);
  letter-spacing: 0.04em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.cx-mini dd {
  margin: 3px 0 0;
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-strong);
  font-variant-numeric: tabular-nums;
  line-height: 1.1;
  color: var(--cx-ink);
}
</style>
