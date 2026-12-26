<script setup lang="ts">
import { RouterView } from "vue-router";
import CxToasts from "@/components/ui/CxToasts.vue";
import { useTheme } from "@/composables/useTheme";

useTheme();
</script>

<template>
  <RouterView v-slot="{ Component, route }">
    <Transition name="cx-page" mode="out-in">
      <component :is="Component" :key="route.path" />
    </Transition>
  </RouterView>
  <CxToasts />
</template>
