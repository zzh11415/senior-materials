<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";

/** 相机感推镜入场：opacity + translateY + scale + blur（只动合成属性） */
const props = withDefaults(
  defineProps<{ delay?: number; subtle?: boolean; tag?: string }>(),
  { delay: 0, subtle: false, tag: "div" },
);

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value);
const done = ref(false);

const cls = computed(() => [
  "cx-reveal",
  {
    "cx-reveal--subtle": props.subtle,
    "is-in": inView.value,
    "is-done": done.value,
  },
]);
const style = computed(() =>
  props.delay
    ? ({ "--cx-reveal-delay": `${props.delay}ms` } as Record<string, string>)
    : undefined,
);
</script>

<template>
  <component
    :is="props.tag"
    ref="el"
    :class="cls"
    :style="style"
    @transitionend.self="done = true"
  >
    <slot />
  </component>
</template>
