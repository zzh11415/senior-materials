<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";

type Mood = "curious" | "happy" | "sorry" | "sleepy";

const props = withDefaults(
  defineProps<{
    size?: number;
    mood?: Mood;
    /** 关闭瞳孔跟随（例如装饰性场景） */
    track?: boolean;
    label?: string;
  }>(),
  { size: 120, mood: "curious", track: true, label: "" },
);

const VB = 120;
const MAX_TRAVEL = 6.2; // 瞳孔在眼睛内可移动的用户单位半径
const IDLE_AFTER = 3600; // 无鼠标活动多久后进入「自己东张西望」

const svgEl = ref<SVGSVGElement | null>(null);
const eyeL = ref<SVGEllipseElement | null>(null);
const eyeR = ref<SVGEllipseElement | null>(null);
const pupilL = ref<SVGGElement | null>(null);
const pupilR = ref<SVGGElement | null>(null);

const idle = ref(false);
const watching = ref(false);

const pointer = { x: 0, y: 0, has: false };
let rafId = 0;
let idleTimer = 0;
let fine = true;

const MOUTHS: Record<Mood, string> = {
  curious: "M52 82q8 5 16 0",
  happy: "M47 79q13 12 26 0",
  sorry: "M52 85q8-6 16 0",
  sleepy: "M54 82q6 3 12 0",
};
const mouthD = computed(() => MOUTHS[props.mood]);
const browLift = computed(() =>
  props.mood === "curious" ? 1 : props.mood === "sorry" ? -1 : 0,
);
const eyeRy = computed(() => (props.mood === "sleepy" ? 2.5 : 17));

function draw() {
  rafId = 0;
  const svg = svgEl.value;
  if (!svg || !fine || !props.track || idle.value) return;
  const scale = VB / (svg.getBoundingClientRect().width || VB);
  const pairs: Array<[SVGEllipseElement | null, SVGGElement | null]> = [
    [eyeL.value, pupilL.value],
    [eyeR.value, pupilR.value],
  ];
  for (const [eye, pupil] of pairs) {
    if (!eye || !pupil) continue;
    const r = eye.getBoundingClientRect();
    const cx = r.left + r.width / 2;
    const cy = r.top + r.height / 2;
    const dx = (pointer.x - cx) * scale;
    const dy = (pointer.y - cy) * scale;
    const mag = Math.hypot(dx, dy);
    if (!mag) {
      pupil.style.transform = "translate(0px, 0px)";
      continue;
    }
    // 软逼近：近处慢、远处贴边，避免生硬
    const k = 1 - Math.exp(-mag / 90);
    const ox = (dx / mag) * MAX_TRAVEL * k;
    const oy = (dy / mag) * MAX_TRAVEL * k;
    pupil.style.transform = `translate(${ox.toFixed(2)}px, ${oy.toFixed(2)}px)`;
  }
}

function onPointerMove(e: PointerEvent) {
  pointer.x = e.clientX;
  pointer.y = e.clientY;
  pointer.has = true;
  if (idle.value) {
    idle.value = false;
    // 从idle回到跟随：先把瞳孔归位，避免动画与transform打架
    for (const p of [pupilL.value, pupilR.value]) if (p) p.style.transform = "";
  }
  window.clearTimeout(idleTimer);
  idleTimer = window.setTimeout(() => (idle.value = true), IDLE_AFTER);
  if (!rafId) rafId = requestAnimationFrame(draw);
}

function onLeave() {
  // 指针离开窗口：回到「自己待着」
  idle.value = true;
}

onMounted(() => {
  fine = window.matchMedia("(hover: hover) and (pointer: fine)").matches;
  const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  if (!fine || reduced) {
    idle.value = true;
    return;
  }
  window.addEventListener("pointermove", onPointerMove, { passive: true });
  window.addEventListener("pointerleave", onLeave);
  idleTimer = window.setTimeout(() => (idle.value = true), IDLE_AFTER);
});

onBeforeUnmount(() => {
  window.removeEventListener("pointermove", onPointerMove);
  window.removeEventListener("pointerleave", onLeave);
  window.clearTimeout(idleTimer);
  if (rafId) cancelAnimationFrame(rafId);
});

// 呼吸/悬停时眼睛放大一点点，制造「注意到你」的感觉
function onEnter() {
  if (fine) watching.value = true;
}
function onLeaveShape() {
  watching.value = false;
}
</script>

<template>
  <svg
    ref="svgEl"
    class="cx-mascot"
    :class="{
      'cx-mascot--idle': idle,
      'cx-mascot--watch': watching,
      'cx-mascot--sleepy': mood === 'sleepy',
    }"
    :width="size"
    :height="size"
    viewBox="0 0 120 120"
    role="img"
    :aria-label="label || '传薪小薪'"
    @pointerenter="onEnter"
    @pointerleave="onLeaveShape"
  >
    <defs>
      <linearGradient id="cx-mascot-body" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stop-color="var(--cx-accent)" />
        <stop offset="1" stop-color="var(--cx-accent-pressed)" />
      </linearGradient>
      <radialGradient id="cx-mascot-glow" cx="50%" cy="38%" r="60%">
        <stop offset="0" stop-color="#fff" stop-opacity="0.28" />
        <stop offset="1" stop-color="#fff" stop-opacity="0" />
      </radialGradient>
    </defs>

    <!-- 头顶小火苗 -->
    <path
      class="cx-mascot__flame"
      d="M60 9c-1.9 6.4-7.2 8.4-7.2 14 0 4.4 3.2 7 7.2 7s7.2-2.6 7.2-7c0-2.6-1.1-4.2-2.4-5.8.3 2.6-1 3.9-2 4.4.7-4.5-1.2-8.5-2.8-12.6Z"
      fill="var(--cx-accent)"
      opacity=".85"
    />

    <!-- 身体 -->
    <path
      class="cx-mascot__body"
      d="M60 24c22 0 36 13 36 33 0 22-15 39-36 39S24 79 24 57c0-20 14-33 36-33Z"
      fill="url(#cx-mascot-body)"
    />
    <path
      d="M60 24c22 0 36 13 36 33 0 22-15 39-36 39S24 79 24 57c0-20 14-33 36-33Z"
      fill="url(#cx-mascot-glow)"
    />

    <!-- 眉毛 -->
    <path
      class="cx-mascot__brow"
      :d="`M34 ${40 - browLift * 2}q10-4 19-1`"
      stroke="#fff"
      stroke-opacity=".55"
      stroke-width="2.6"
      stroke-linecap="round"
      fill="none"
    />
    <path
      class="cx-mascot__brow"
      :d="`M67 ${39 - browLift * 1}q9-3 19 1`"
      stroke="#fff"
      stroke-opacity=".55"
      stroke-width="2.6"
      stroke-linecap="round"
      fill="none"
    />

    <!-- 眼睛 -->
    <g class="cx-mascot__eye">
      <ellipse ref="eyeL" cx="44" cy="58" rx="15" :ry="eyeRy" fill="#fff" />
      <g ref="pupilL" class="cx-mascot__pupil">
        <circle cx="44" cy="58" r="7.4" fill="#1D1D1F" />
        <circle cx="41.4" cy="55.2" r="2.4" fill="#fff" opacity=".9" />
      </g>
    </g>
    <g class="cx-mascot__eye">
      <ellipse ref="eyeR" cx="76" cy="58" rx="15" :ry="eyeRy" fill="#fff" />
      <g ref="pupilR" class="cx-mascot__pupil">
        <circle cx="76" cy="58" r="7.4" fill="#1D1D1F" />
        <circle cx="73.4" cy="55.2" r="2.4" fill="#fff" opacity=".9" />
      </g>
    </g>

    <!-- 腮红 + 嘴 -->
    <ellipse cx="33" cy="72" rx="6" ry="3.4" fill="#fff" opacity=".22" />
    <ellipse cx="87" cy="72" rx="6" ry="3.4" fill="#fff" opacity=".22" />
    <path
      :d="mouthD"
      stroke="#fff"
      stroke-width="3"
      stroke-linecap="round"
      fill="none"
      opacity=".92"
    />

    <!-- 脚 -->
    <ellipse cx="46" cy="97" rx="9" ry="5" fill="var(--cx-accent-pressed)" />
    <ellipse cx="74" cy="97" rx="9" ry="5" fill="var(--cx-accent-pressed)" />
  </svg>
</template>

<style scoped>
.cx-mascot {
  display: block;
  overflow: visible;
  transform-origin: 50% 60%;
  animation: cx-mascot-breathe 5.6s var(--cx-ease) infinite;
}
.cx-mascot__pupil {
  transition: transform var(--cx-d-micro) var(--cx-ease-out);
  will-change: transform;
}
.cx-mascot__eye {
  transform-box: fill-box;
  transform-origin: center;
  animation: cx-mascot-blink 6.4s var(--cx-ease) infinite;
}
.cx-mascot__flame {
  transform-box: fill-box;
  transform-origin: 50% 100%;
  animation: cx-mascot-flicker 2.8s var(--cx-ease) infinite;
}
.cx-mascot__body,
.cx-mascot__brow {
  transition: transform var(--cx-d-settle) var(--cx-ease-spring);
}
/* 悬停：整只“看”得更认真一点 */
.cx-mascot--watch {
  transform: scale(1.04);
}
/* 无鼠标 / 减少动效 / 待机：自己慢慢东张西望 */
.cx-mascot--idle .cx-mascot__pupil {
  transition: none;
  animation: cx-mascot-look 7.2s var(--cx-ease) infinite;
}
.cx-mascot--idle .cx-mascot__eye:nth-child(2) .cx-mascot__pupil {
  animation-delay: -0.4s;
}
.cx-mascot--sleepy .cx-mascot__pupil {
  opacity: 0;
}
@media (prefers-reduced-motion: reduce) {
  .cx-mascot,
  .cx-mascot__eye,
  .cx-mascot__flame,
  .cx-mascot--idle .cx-mascot__pupil {
    animation: none;
  }
  .cx-mascot--watch {
    transform: none;
  }
}
@keyframes cx-mascot-breathe {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-2px);
  }
}
@keyframes cx-mascot-blink {
  0%,
  91%,
  100% {
    transform: scaleY(1);
  }
  94%,
  96% {
    transform: scaleY(0.1);
  }
}
@keyframes cx-mascot-flicker {
  0%,
  100% {
    transform: scale(1) rotate(0deg);
    opacity: 0.85;
  }
  35% {
    transform: scale(1.08) rotate(-3deg);
    opacity: 1;
  }
  70% {
    transform: scale(0.96) rotate(2deg);
    opacity: 0.78;
  }
}
@keyframes cx-mascot-look {
  0%,
  100% {
    transform: translate(0px, 0px);
  }
  22% {
    transform: translate(4.4px, -1.2px);
  }
  48% {
    transform: translate(-4px, 1.4px);
  }
  74% {
    transform: translate(1.6px, 3.4px);
  }
}
</style>
