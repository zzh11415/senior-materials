<script setup lang="ts">
const props = withDefaults(
  defineProps<{
    label: string;
    color?: string;
    tone?: "default" | "quiet" | "accent" | "danger" | "mint";
  }>(),
  { tone: "default" },
);
</script>

<template>
  <span
    :class="[
      'cx-chip',
      props.tone !== 'default' ? `cx-chip--${props.tone}` : '',
    ]"
    :style="
      props.color
        ? ({ '--cx-chip-color': props.color } as Record<string, string>)
        : undefined
    "
  >
    <i v-if="props.color" class="cx-chip__dot" />
    {{ props.label }}
  </span>
</template>
