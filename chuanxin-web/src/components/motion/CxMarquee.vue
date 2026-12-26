<script setup lang="ts">
withDefaults(defineProps<{ dur?: number }>(), { dur: 28 });
</script>

<template>
  <div class="cx-marquee" :style="{ '--cx-marquee-dur': `${dur}s` }">
    <div class="cx-marquee__track">
      <slot name="items" />
      <slot name="items" />
    </div>
  </div>
</template>
