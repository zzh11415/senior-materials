<script setup lang="ts">
import CxIcon from "./CxIcon.vue";
import CxEyeMascot from "@/components/motion/CxEyeMascot.vue";

withDefaults(
  defineProps<{
    icon?: string;
    title: string;
    text?: string;
    mascot?: boolean;
  }>(),
  { icon: "compass", mascot: false },
);
</script>

<template>
  <div class="cx-empty">
    <CxEyeMascot
      v-if="mascot"
      class="cx-empty__mascot"
      :size="76"
      mood="sorry"
      label="没有找到"
    />
    <span v-else class="cx-empty__ico"><CxIcon :name="icon" :size="22" /></span>
    <p class="cx-empty__title">{{ title }}</p>
    <p v-if="text" class="cx-empty__text">{{ text }}</p>
    <slot />
  </div>
</template>
