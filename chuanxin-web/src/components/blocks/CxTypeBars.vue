<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";
import { TYPE_META } from "@/utils/format";
import type { TypeSlice } from "./types";

/**
 * 类型分布：每种资料一根横向条，按占比填色（用各自的类型色）。
 * 数字用 cx-nums，条在进视口时从 0 长起来。
 */
const props = defineProps<{ slices: TypeSlice[]; total?: number }>();

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, {
  threshold: 0.1,
  rootMargin: "0px 0px 15% 0px",
});
const sum = computed(
  () => props.total ?? props.slices.reduce((s, x) => s + x.count, 0),
);
const max = computed(() => Math.max(1, ...props.slices.map((s) => s.count)));
</script>

<template>
  <div ref="el" class="cx-bars" :class="{ 'is-in': inView }">
    <div v-for="(s, i) in slices" :key="s.type" class="cx-bars__row">
      <span class="cx-bars__k">
        <i :style="{ background: `var(${TYPE_META[s.type].varName})` }" />
        {{ TYPE_META[s.type].label }}
      </span>
      <span class="cx-bars__track">
        <span
          class="cx-bars__fill"
          :style="{
            '--w': `${(s.count / max) * 100}%`,
            background: `var(${TYPE_META[s.type].varName})`,
            transitionDelay: `${i * 60}ms`,
          }"
        />
      </span>
      <span class="cx-bars__v cx-nums">{{ s.count }}</span>
      <span class="cx-bars__p cx-nums"
        >{{ sum ? Math.round((s.count / sum) * 100) : 0 }}%</span
      >
    </div>
  </div>
</template>

<style scoped>
.cx-bars {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-bars__row {
  display: grid;
  grid-template-columns: 58px 1fr 30px 34px;
  align-items: center;
  gap: var(--cx-s-2);
}
.cx-bars__k {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-2);
  white-space: nowrap;
}
.cx-bars__k i {
  width: 7px;
  height: 7px;
  border-radius: var(--cx-r-full);
  flex: 0 0 auto;
}
.cx-bars__track {
  position: relative;
  height: 6px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-3);
  overflow: hidden;
}
.cx-bars__fill {
  position: absolute;
  inset: 0 auto 0 0;
  width: 0;
  border-radius: var(--cx-r-full);
  transition: width var(--cx-d-enter) var(--cx-ease-out);
}
.cx-bars.is-in .cx-bars__fill {
  width: var(--w);
}
.cx-bars__v {
  font-size: var(--cx-fs-micro);
  font-variant-numeric: tabular-nums;
  color: var(--cx-ink);
  text-align: right;
}
.cx-bars__p {
  font-size: var(--cx-fs-micro);
  font-variant-numeric: tabular-nums;
  color: var(--cx-ink-3);
  text-align: right;
}
@media (prefers-reduced-motion: reduce) {
  .cx-bars__fill {
    transition: none;
    width: var(--w);
  }
}
</style>
