<script setup lang="ts">
import { useToastStore } from "@/stores/toast";
import CxIcon from "./CxIcon.vue";

const store = useToastStore();

const ICON: Record<string, string> = {
  success: "check",
  error: "alert",
  info: "info",
};
</script>

<template>
  <Teleport to="body">
    <div class="cx-toasts" role="status" aria-live="polite">
      <TransitionGroup name="cx-toast">
        <div
          v-for="t in store.items"
          :key="t.id"
          :class="['cx-toast', `cx-toast--${t.kind}`]"
          @click="store.remove(t.id)"
        >
          <span class="cx-toast__ico">
            <CxIcon :name="ICON[t.kind] || 'info'" :size="18" :stroke="2" />
          </span>
          <span class="cx-toast__text">{{ t.text }}</span>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>
