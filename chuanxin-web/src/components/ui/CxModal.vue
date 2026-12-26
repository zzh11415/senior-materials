<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from "vue";
import CxIcon from "./CxIcon.vue";

const props = withDefaults(
  defineProps<{ open: boolean; title?: string; wide?: boolean }>(),
  {
    wide: false,
  },
);
const emit = defineEmits<{ "update:open": [boolean] }>();

const visible = ref(false);
const rendered = ref(false);
let hideTimer: ReturnType<typeof setTimeout> | null = null;

function close() {
  emit("update:open", false);
}

watch(
  () => props.open,
  (v) => {
    if (hideTimer) {
      clearTimeout(hideTimer);
      hideTimer = null;
    }
    if (v) {
      rendered.value = true;
      requestAnimationFrame(() =>
        requestAnimationFrame(() => (visible.value = true)),
      );
    } else {
      visible.value = false;
      hideTimer = setTimeout(() => {
        rendered.value = false;
        hideTimer = null;
      }, 260);
    }
  },
  { immediate: true },
);

function onKey(e: KeyboardEvent) {
  if (e.key === "Escape" && props.open) close();
}

onMounted(() => {
  document.addEventListener("keydown", onKey);
});
onBeforeUnmount(() => {
  document.removeEventListener("keydown", onKey);
  if (hideTimer) clearTimeout(hideTimer);
  document.body.style.overflow = "";
});
watch(rendered, (v) => {
  document.body.style.overflow = v ? "hidden" : "";
});
</script>

<template>
  <Teleport to="body">
    <div
      v-if="rendered"
      :class="['cx-overlay', { 'is-open': visible }]"
      role="dialog"
      aria-modal="true"
      :aria-label="title"
      @click.self="close"
    >
      <div :class="['cx-modal', { 'cx-modal--wide': wide }]">
        <div class="cx-modal__head">
          <h3 class="cx-modal__title">{{ title }}</h3>
          <button class="cx-modal__close" aria-label="关闭" @click="close">
            <CxIcon name="close" :size="16" />
          </button>
        </div>
        <div class="cx-modal__body">
          <slot />
        </div>
        <div v-if="$slots.foot" class="cx-modal__foot">
          <slot name="foot" />
        </div>
      </div>
    </div>
  </Teleport>
</template>
