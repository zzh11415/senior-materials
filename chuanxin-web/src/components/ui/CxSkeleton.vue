<script setup lang="ts">
withDefaults(
  defineProps<{ w?: string; h?: string; r?: string; round?: boolean }>(),
  {
    w: "100%",
    h: "16px",
    r: "var(--cx-r-md)",
  },
);
</script>

<template>
  <span
    class="cx-skeleton"
    :style="{
      width: w,
      height: h,
      borderRadius: round ? 'var(--cx-r-full)' : r,
      display: 'block',
    }"
  />
</template>
