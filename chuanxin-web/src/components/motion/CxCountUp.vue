<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from "vue";
import { useInView } from "@/composables/useInView";

/** 数字滚动：进视口跑一次，值变化时补间（单一 rAF，卸载即取消） */
const props = withDefaults(
  defineProps<{
    value: number;
    duration?: number;
    decimals?: number;
    prefix?: string;
    suffix?: string;
  }>(),
  { duration: 1100, decimals: 0, prefix: "", suffix: "" },
);

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, {
  threshold: 0.2,
  rootMargin: "0px 0px 15% 0px",
});
const current = ref(0);
let raf = 0;

function prefersReduce(): boolean {
  return window.matchMedia("(prefers-reduced-motion: reduce)").matches;
}

function run() {
  cancelAnimationFrame(raf);
  const from = current.value;
  const to = props.value;
  if (prefersReduce() || from === to) {
    current.value = to;
    return;
  }
  const t0 = performance.now();
  const tick = (now: number) => {
    const p = Math.min(1, (now - t0) / props.duration);
    const e = 1 - Math.pow(1 - p, 3);
    current.value = from + (to - from) * e;
    if (p < 1) raf = requestAnimationFrame(tick);
    else current.value = to;
  };
  raf = requestAnimationFrame(tick);
}

watch(inView, (v) => v && run());
watch(
  () => props.value,
  () => inView.value && run(),
);

onBeforeUnmount(() => cancelAnimationFrame(raf));

const text = computed(() => current.value.toFixed(props.decimals));
</script>

<template>
  <span ref="el" class="cx-nums"
    >{{ props.prefix }}{{ text }}{{ props.suffix }}</span
  >
</template>
