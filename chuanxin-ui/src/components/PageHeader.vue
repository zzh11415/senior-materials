<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
  eyebrow?: string
}>()
</script>

<template>
  <section class="page-hero">
    <div class="hero-inner">
      <span v-if="eyebrow" class="hero-badge">{{ eyebrow }}</span>
      <h1 class="hero-title">{{ title }}</h1>
      <p v-if="subtitle" class="hero-sub">{{ subtitle }}</p>
      <slot />
    </div>
  </section>
</template>
