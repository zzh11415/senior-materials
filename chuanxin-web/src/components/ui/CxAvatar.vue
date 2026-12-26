<script setup lang="ts">
import { computed } from "vue";

const props = withDefaults(
  defineProps<{ name: string; src?: string | null; size?: number }>(),
  {
    size: 36,
    src: null,
  },
);

const initial = computed(() => {
  const n = (props.name || "").trim();
  return n ? n.slice(0, 1).toUpperCase() : "?";
});
const style = computed(
  () => ({ "--cx-av": `${props.size}px` }) as Record<string, string>,
);
</script>

<template>
  <span class="cx-avatar" :style="style" :aria-label="name">
    <img v-if="src" :src="src" :alt="name" />
    <span v-else>{{ initial }}</span>
  </span>
</template>
