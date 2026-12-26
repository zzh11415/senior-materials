<script setup lang="ts">
import { computed, ref } from "vue";
import { useInView } from "@/composables/useInView";

type Tone = "gray" | "white" | "dark" | "black";

const props = withDefaults(
  defineProps<{
    tone?: Tone;
    tight?: boolean;
    loose?: boolean;
    eyebrow?: string;
    lines?: string[];
    align?: "left" | "center";
    id?: string;
  }>(),
  { tone: "gray", align: "left", tight: false, loose: false },
);

const head = ref<HTMLElement | null>(null);
const { inView } = useInView(() => head.value, { threshold: 0.2 });

const cls = computed(() => [
  "cx-section",
  `cx-section--${props.tone}`,
  { "cx-section--tight": props.tight, "cx-section--loose": props.loose },
]);
</script>

<template>
  <section :id="props.id" :class="cls">
    <div class="cx-container">
      <header
        v-if="props.eyebrow || props.lines"
        ref="head"
        :class="[
          'cx-sec-head',
          { 'is-in': inView, 'cx-sec-head--center': props.align === 'center' },
        ]"
      >
        <div class="cx-sec-head__main">
          <p v-if="props.eyebrow" class="cx-eyebrow cx-mask-line">
            <span>{{ props.eyebrow }}</span>
          </p>
          <h2 v-if="props.lines" class="cx-sec-title">
            <span
              v-for="(l, i) in props.lines"
              :key="i"
              class="cx-mask-line"
              :style="{ '--cx-mask-i': i }"
              ><span>{{ l }}</span></span
            >
          </h2>
          <div v-if="$slots.lead" class="cx-sec-lead">
            <slot name="lead" />
          </div>
        </div>
        <div v-if="$slots.aside" class="cx-sec-head__aside">
          <slot name="aside" />
        </div>
      </header>
      <slot />
    </div>
  </section>
</template>

<style scoped>
.cx-sec-head {
  margin-bottom: var(--cx-s-8);
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--cx-s-9);
}
.cx-sec-head__main {
  flex: 1 1 auto;
  min-width: 0;
}
/* 标题右侧的一段短话：填住分区上方的死区，顺便解释“为什么这样分” */
.cx-sec-head__aside {
  flex: 0 1 320px;
  min-width: 0;
  padding-bottom: 4px;
  padding-left: var(--cx-s-5);
  border-left: 1px solid var(--cx-line);
  font-size: var(--cx-fs-body);
  line-height: 1.75;
  color: var(--cx-ink-3);
}
.cx-sec-head__aside :first-child {
  margin-top: 0;
}
.cx-sec-head--center {
  display: block;
  text-align: center;
}
.cx-sec-head--center .cx-sec-head__aside {
  border-left: 0;
  padding-left: 0;
  margin-top: var(--cx-s-5);
}
.cx-sec-title {
  margin-top: var(--cx-s-4);
}
.cx-sec-lead {
  margin-top: var(--cx-s-5);
  max-width: 620px;
}
.cx-sec-head--center .cx-sec-lead {
  margin-inline: auto;
}
@media (max-width: 980px) {
  .cx-sec-head {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--cx-s-4);
  }
  .cx-sec-head__aside {
    flex: none;
    width: 100%;
    border-left: 0;
    padding-left: 0;
    border-top: 1px solid var(--cx-line);
    padding-top: var(--cx-s-4);
  }
}
</style>
