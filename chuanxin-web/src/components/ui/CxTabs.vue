<script setup lang="ts" generic="T extends string | number">
defineProps<{
  modelValue: T;
  items: Array<{ value: T; label: string; count?: number }>;
  size?: "sm" | "md";
}>();
const emit = defineEmits<{ "update:modelValue": [T] }>();
</script>

<template>
  <div class="cx-tabs" role="tablist">
    <button
      v-for="it in items"
      :key="String(it.value)"
      role="tab"
      :aria-selected="it.value === modelValue"
      :class="['cx-tabs__item', { 'is-active': it.value === modelValue }]"
      @click="emit('update:modelValue', it.value)"
    >
      {{ it.label }}
      <span
        v-if="it.count !== undefined"
        class="cx-nums"
        style="opacity: 0.5"
        >{{ it.count }}</span
      >
    </button>
  </div>
</template>
