<script setup lang="ts">
import { ref } from "vue";
import { useInView } from "@/composables/useInView";

/**
 * 页边批注卡（把左右死区变成"学长在页边写便利贴"）
 * - 进视口：侧向 16px 滑入 + 淡入，引线从 0 画到 12px
 * - 悬停：整卡抬 2px（只 transform），引线不重新计算
 * - side 决定引线朝哪边指；≤1100px 由父级隐藏或改横排
 */
const props = withDefaults(
  defineProps<{
    num?: string;
    side?: "left" | "right";
    tone?: string;
    delay?: number;
  }>(),
  {
    num: "",
    side: "right",
    tone: "var(--cx-tint-note)",
    delay: 0,
  },
);

const el = ref<HTMLElement | null>(null);
const { inView } = useInView(() => el.value, { threshold: 0.35 });
</script>

<template>
  <aside
    ref="el"
    class="cx-note"
    :class="[{ 'is-in': inView }, `cx-note--${props.side}`]"
    :style="{
      '--cx-note-tone': props.tone,
      transitionDelay: `${props.delay}ms`,
    }"
  >
    <span class="cx-note__lead" aria-hidden="true"
      ><i class="cx-note__pin"
    /></span>
    <div class="cx-note__body">
      <p v-if="props.num" class="cx-note__num cx-mono">{{ props.num }}</p>
      <p class="cx-note__text"><slot /></p>
    </div>
  </aside>
</template>

<style scoped>
.cx-note {
  position: relative;
  display: flex;
  align-items: center;
  gap: 0;
  max-width: 224px;
  opacity: 0;
  transform: translateX(16px);
  transition:
    opacity var(--cx-d-slow) var(--cx-ease),
    transform var(--cx-d-slow) var(--cx-spring);
}
.cx-note--left {
  transform: translateX(-16px);
  flex-direction: row-reverse;
}
.cx-note.is-in {
  opacity: 1;
  transform: translateX(0);
}

/* 引线：1px 线 + 端点圆，指向被标注的内容 */
.cx-note__lead {
  position: relative;
  width: 14px;
  height: 1px;
  flex: none;
  background: var(--cx-line-2);
  transform: scaleX(0);
  transform-origin: right center;
  transition: transform var(--cx-d-slow) var(--cx-out) 120ms;
}
.cx-note--left .cx-note__lead {
  transform-origin: left center;
}
.cx-note.is-in .cx-note__lead {
  transform: scaleX(1);
}
.cx-note__pin {
  position: absolute;
  top: 50%;
  right: -3px;
  width: 6px;
  height: 6px;
  margin-top: -3px;
  border-radius: var(--cx-r-full);
  background: var(--cx-accent);
}
.cx-note--left .cx-note__pin {
  right: auto;
  left: -3px;
}

.cx-note__body {
  flex: 1;
  padding: 11px 14px 12px;
  border-radius: var(--cx-r-md);
  background: var(--cx-note-tone);
  box-shadow: var(--cx-shadow);
  transition: transform var(--cx-d-fast) var(--cx-spring);
}
@media (hover: hover) and (pointer: fine) {
  .cx-note:hover .cx-note__body {
    transform: translateY(-2px);
  }
}

.cx-note__num {
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--cx-ink-3);
  margin: 0 0 3px;
}
.cx-note__text {
  margin: 0;
  font-size: 13px;
  line-height: 1.45;
  color: var(--cx-ink-2);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
}

@media (prefers-reduced-motion: reduce) {
  .cx-note,
  .cx-note__lead,
  .cx-note__body {
    transition-duration: 1ms;
    transition-delay: 0ms;
  }
  .cx-note {
    opacity: 1;
    transform: none;
  }
  .cx-note__lead {
    transform: scaleX(1);
  }
}
</style>
