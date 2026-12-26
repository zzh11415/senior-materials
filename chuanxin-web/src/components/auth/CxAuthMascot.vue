<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, useId, watch } from "vue";

/**
 * 登录 / 注册页左侧的「书堆上的猫」
 * - 瞳孔跟着鼠标走（只在精细指针设备上绑定监听），脑袋微微朝指针偏，尾巴和飘卡慢慢晃；
 * - 密码框聚焦时闭眼（closed=true）并抬起两只前爪，气泡同时换一句话；
 * - prefers-reduced-motion: reduce：不跟踪、不眨眼、不晃，只保留「闭眼」状态切换。
 */
const props = withDefaults(defineProps<{ closed?: boolean }>(), {
  closed: false,
});

const uid = useId().replace(/[^a-zA-Z0-9_-]/g, "");
const rootRef = ref<HTMLDivElement | null>(null);
const blinking = ref(false);

const AIM_RADIUS = 280;
const EASE = 10;
const SETTLE = 0.0015;

let targetX = 0;
let targetY = 0;
let curX = 0;
let curY = 0;
let pointerX = 0;
let pointerY = 0;
let hasPointer = false;
let rafId = 0;
let lastTime = 0;
let fine = false;
let reduce = false;
let pointerBound = false;
let blinkTimer = 0;
let blinkOffTimer = 0;
let mqFine: MediaQueryList | null = null;
let mqReduce: MediaQueryList | null = null;

const bubbleText = computed(() =>
  props.closed ? "闭眼了，放心输。" : "你输密码，我闭眼。",
);

function applyVars() {
  const el = rootRef.value;
  if (!el) return;
  el.style.setProperty("--cx-mascot-x", curX.toFixed(4));
  el.style.setProperty("--cx-mascot-y", curY.toFixed(4));
  el.style.setProperty("--cx-mascot-tilt", (curX * 2.6).toFixed(3));
}

/** 以两只眼睛的中点为原点，把指针方向压成 [-1, 1] 的柔和偏移 */
function aim() {
  const el = rootRef.value;
  if (!hasPointer || !el) {
    targetX = 0;
    targetY = 0;
    return;
  }
  const r = el.getBoundingClientRect();
  if (r.width < 1 || r.height < 1) {
    targetX = 0;
    targetY = 0;
    return;
  }
  const dx = pointerX - (r.left + r.width * 0.5);
  const dy = pointerY - (r.top + r.height * (252 / 520));
  const mag = Math.hypot(dx, dy);
  if (mag < 1) {
    targetX = 0;
    targetY = 0;
    return;
  }
  const k = 1 - Math.exp(-mag / AIM_RADIUS);
  targetX = (dx / mag) * k;
  targetY = (dy / mag) * k;
}

function tick(now: number) {
  rafId = 0;
  const dt = Math.min(0.05, Math.max(0.001, (now - lastTime) / 1000));
  lastTime = now;
  const a = 1 - Math.exp(-dt * EASE);
  curX += (targetX - curX) * a;
  curY += (targetY - curY) * a;
  if (Math.abs(targetX - curX) < SETTLE && Math.abs(targetY - curY) < SETTLE) {
    curX = targetX;
    curY = targetY;
    applyVars();
    return;
  }
  applyVars();
  rafId = requestAnimationFrame(tick);
}

function kick() {
  if (rafId || reduce) return;
  lastTime = performance.now();
  rafId = requestAnimationFrame(tick);
}

function onPointerMove(e: PointerEvent) {
  pointerX = e.clientX;
  pointerY = e.clientY;
  hasPointer = true;
  aim();
  kick();
}

function resetAim() {
  hasPointer = false;
  targetX = 0;
  targetY = 0;
  kick();
}

function onReflow() {
  aim();
  kick();
}

function bindPointer(on: boolean) {
  if (on === pointerBound) return;
  pointerBound = on;
  if (on) {
    window.addEventListener("pointermove", onPointerMove, { passive: true });
    window.addEventListener("blur", resetAim);
    window.addEventListener("scroll", onReflow, { passive: true });
    window.addEventListener("resize", onReflow, { passive: true });
    aim();
    kick();
    return;
  }
  window.removeEventListener("pointermove", onPointerMove);
  window.removeEventListener("blur", resetAim);
  window.removeEventListener("scroll", onReflow);
  window.removeEventListener("resize", onReflow);
  hasPointer = false;
  targetX = 0;
  targetY = 0;
  curX = 0;
  curY = 0;
  if (rafId) {
    cancelAnimationFrame(rafId);
    rafId = 0;
  }
  applyVars();
}

function clearBlink() {
  window.clearTimeout(blinkTimer);
  window.clearTimeout(blinkOffTimer);
  blinkTimer = 0;
  blinkOffTimer = 0;
}

function scheduleBlink() {
  window.clearTimeout(blinkTimer);
  blinkTimer = 0;
  if (reduce) return;
  const wait = 2600 + Math.random() * 3000;
  blinkTimer = window.setTimeout(() => {
    if (!props.closed && !document.hidden) {
      blinking.value = true;
      window.clearTimeout(blinkOffTimer);
      blinkOffTimer = window.setTimeout(() => {
        blinking.value = false;
        blinkOffTimer = 0;
      }, 150);
    }
    scheduleBlink();
  }, wait);
}

function onVisibility() {
  if (!document.hidden) return;
  blinking.value = false;
  window.clearTimeout(blinkOffTimer);
  blinkOffTimer = 0;
}

function syncMode() {
  fine = !!mqFine?.matches;
  reduce = !!mqReduce?.matches;
  bindPointer(fine && !reduce);
  if (reduce) {
    clearBlink();
    blinking.value = false;
  } else {
    scheduleBlink();
  }
}

watch(
  () => props.closed,
  (v) => {
    if (!v) return;
    blinking.value = false;
    window.clearTimeout(blinkOffTimer);
    blinkOffTimer = 0;
  },
);

onMounted(() => {
  mqFine = window.matchMedia("(hover: hover) and (pointer: fine)");
  mqReduce = window.matchMedia("(prefers-reduced-motion: reduce)");
  mqFine.addEventListener("change", syncMode);
  mqReduce.addEventListener("change", syncMode);
  document.addEventListener("visibilitychange", onVisibility);
  applyVars();
  syncMode();
});

onBeforeUnmount(() => {
  bindPointer(false);
  clearBlink();
  mqFine?.removeEventListener("change", syncMode);
  mqReduce?.removeEventListener("change", syncMode);
  document.removeEventListener("visibilitychange", onVisibility);
});
</script>

<template>
  <div
    ref="rootRef"
    class="cx-mascot"
    :class="{ 'is-closed': closed, 'is-blinking': blinking }"
  >
    <div class="cx-mascot__bubble" role="status" aria-live="polite">
      <Transition name="cx-mascot-bubble" mode="out-in">
        <span :key="closed ? 'shut' : 'open'">{{ bubbleText }}</span>
      </Transition>
    </div>

    <svg
      class="cx-mascot__art"
      viewBox="0 0 600 520"
      aria-hidden="true"
      focusable="false"
    >
      <defs>
        <linearGradient :id="`${uid}-cat`" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="var(--cx-auth-cat-top)" />
          <stop offset="1" stop-color="var(--cx-auth-cat-bottom)" />
        </linearGradient>
        <linearGradient :id="`${uid}-halo`" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stop-color="var(--cx-auth-halo)" />
          <stop
            offset="1"
            stop-color="var(--cx-auth-halo)"
            stop-opacity="0.2"
          />
        </linearGradient>
        <clipPath :id="`${uid}-eye-l`">
          <ellipse cx="258" cy="252" rx="35" ry="39" />
        </clipPath>
        <clipPath :id="`${uid}-eye-r`">
          <ellipse cx="342" cy="252" rx="35" ry="39" />
        </clipPath>
      </defs>

      <!-- 背景圆盘、轨道与地面 -->
      <circle
        class="cx-mascot__halo"
        cx="300"
        cy="262"
        r="178"
        :fill="`url(#${uid}-halo)`"
      />
      <circle class="cx-mascot__ring" cx="300" cy="262" r="204" />
      <ellipse class="cx-mascot__ground" cx="300" cy="498" rx="198" ry="16" />

      <!-- 左侧飘卡：笔记 -->
      <g class="cx-mascot__float cx-mascot__float--a">
        <g transform="rotate(-9 96 176)">
          <rect
            class="cx-mascot__card"
            x="46"
            y="118"
            width="100"
            height="118"
            rx="14"
          />
          <circle cx="66" cy="142" r="5.5" fill="var(--cx-h-note)" />
          <text class="cx-mascot__tag" x="79" y="147.5">笔记</text>
          <rect
            class="cx-mascot__line"
            x="62"
            y="164"
            width="68"
            height="7"
            rx="3.5"
          />
          <rect
            class="cx-mascot__line"
            x="62"
            y="181"
            width="52"
            height="7"
            rx="3.5"
          />
          <rect
            class="cx-mascot__line"
            x="62"
            y="198"
            width="60"
            height="7"
            rx="3.5"
          />
        </g>
      </g>

      <!-- 右侧飘卡：真题 -->
      <g class="cx-mascot__float cx-mascot__float--b">
        <g transform="rotate(8 506 240)">
          <rect
            class="cx-mascot__card"
            x="456"
            y="176"
            width="100"
            height="118"
            rx="14"
          />
          <circle cx="476" cy="200" r="5.5" fill="var(--cx-h-exam)" />
          <text class="cx-mascot__tag" x="489" y="205.5">真题</text>
          <rect
            class="cx-mascot__line"
            x="472"
            y="222"
            width="68"
            height="7"
            rx="3.5"
          />
          <rect
            class="cx-mascot__line"
            x="472"
            y="239"
            width="52"
            height="7"
            rx="3.5"
          />
          <rect
            class="cx-mascot__line"
            x="472"
            y="256"
            width="60"
            height="7"
            rx="3.5"
          />
        </g>
      </g>

      <!-- 零星纸屑点 -->
      <circle cx="168" cy="112" r="5" fill="var(--cx-amber)" opacity="0.7" />
      <circle cx="474" cy="98" r="4" fill="var(--cx-accent)" opacity="0.55" />
      <circle cx="528" cy="372" r="6" fill="var(--cx-auth-halo-ring)" />
      <circle cx="86" cy="344" r="4.5" fill="var(--cx-accent)" opacity="0.45" />

      <!-- 书堆 -->
      <g transform="rotate(-1.5 300 466)">
        <rect
          x="128"
          y="446"
          width="344"
          height="44"
          rx="12"
          fill="var(--cx-auth-book-deep)"
        />
        <rect
          x="152"
          y="446"
          width="12"
          height="44"
          fill="var(--cx-auth-book-deep-2)"
        />
        <rect
          x="444"
          y="454"
          width="18"
          height="28"
          rx="4"
          fill="var(--cx-auth-pages)"
        />
        <path
          d="M450 463h8M450 472h8"
          fill="none"
          stroke="var(--cx-auth-book-cream-2)"
          stroke-width="2.4"
          stroke-linecap="round"
        />
      </g>
      <g transform="rotate(2 300 431)">
        <rect
          x="148"
          y="412"
          width="304"
          height="40"
          rx="11"
          fill="var(--cx-auth-book-cream)"
        />
        <rect
          x="172"
          y="412"
          width="12"
          height="40"
          fill="var(--cx-auth-book-cream-2)"
        />
        <rect
          x="430"
          y="419"
          width="18"
          height="26"
          rx="4"
          fill="var(--cx-auth-pages)"
        />
        <path
          d="M436 427h8M436 436h8"
          fill="none"
          stroke="var(--cx-auth-book-cream-2)"
          stroke-width="2.4"
          stroke-linecap="round"
        />
      </g>
      <g transform="rotate(-1.5 300 400)">
        <rect
          x="162"
          y="381"
          width="276"
          height="38"
          rx="10"
          fill="var(--cx-auth-book-amber)"
        />
        <rect
          x="184"
          y="381"
          width="12"
          height="38"
          fill="var(--cx-auth-book-amber-2)"
        />
        <rect
          x="416"
          y="387"
          width="18"
          height="26"
          rx="4"
          fill="var(--cx-auth-pages)"
        />
        <path
          d="M422 395h8M422 404h8"
          fill="none"
          stroke="var(--cx-auth-book-amber-2)"
          stroke-width="2.4"
          stroke-linecap="round"
        />
      </g>

      <!-- 书签 -->
      <path
        d="M388 392 H404 V452 L396 444 L388 452 Z"
        fill="var(--cx-auth-ribbon)"
      />

      <!-- 尾巴（垂在书堆右侧） -->
      <g class="cx-mascot__tail">
        <path
          d="M376 372 C 432 376 470 406 462 442 C 456 468 426 472 414 452"
          fill="none"
          stroke="var(--cx-auth-cat-bottom)"
          stroke-width="28"
          stroke-linecap="round"
        />
        <circle cx="415" cy="453" r="14" fill="var(--cx-auth-cat-cream)" />
      </g>

      <!-- 猫（整体随指针微倾、闭眼时略低一点） -->
      <g class="cx-mascot__char">
        <!-- 身体与肚皮 -->
        <path
          d="M300 250 C 352 250 384 286 386 326 C 388 356 372 382 340 388 C 322 392 278 392 260 388 C 228 382 212 356 214 326 C 216 286 248 250 300 250 Z"
          :fill="`url(#${uid}-cat)`"
        />
        <ellipse
          cx="300"
          cy="356"
          rx="50"
          ry="38"
          fill="var(--cx-auth-cat-cream)"
        />

        <!-- 耳朵（在头后面） -->
        <path
          d="M204 208 C 196 178 190 148 192 118 C 218 124 252 146 278 172 Z"
          :fill="`url(#${uid}-cat)`"
        />
        <path
          d="M213 190 C 208 168 205 150 206 136 C 222 142 242 156 258 172 Z"
          fill="var(--cx-auth-cat-ear)"
        />
        <path
          d="M396 208 C 404 178 410 148 408 118 C 382 124 348 146 322 172 Z"
          :fill="`url(#${uid}-cat)`"
        />
        <path
          d="M387 190 C 392 168 395 150 394 136 C 378 142 358 156 342 172 Z"
          fill="var(--cx-auth-cat-ear)"
        />

        <!-- 头 -->
        <path
          d="M300 158 C 352 158 398 180 414 220 C 424 242 426 270 416 296 C 402 332 358 352 300 352 C 242 352 198 332 184 296 C 174 270 176 242 186 220 C 202 180 248 158 300 158 Z"
          :fill="`url(#${uid}-cat)`"
        />

        <!-- 额头虎斑 -->
        <g
          fill="none"
          stroke="var(--cx-auth-cat-deep)"
          stroke-width="7"
          stroke-linecap="round"
          opacity="0.85"
        >
          <path d="M300 168 V 188" />
          <path d="M280 172 L 275 190" />
          <path d="M320 172 L 325 190" />
        </g>

        <!-- 腮红 -->
        <ellipse
          class="cx-mascot__blush"
          cx="211"
          cy="300"
          rx="21"
          ry="10"
          fill="var(--cx-auth-cat-blush)"
        />
        <ellipse
          class="cx-mascot__blush"
          cx="389"
          cy="300"
          rx="21"
          ry="10"
          fill="var(--cx-auth-cat-blush)"
        />

        <!-- 左眼 -->
        <g class="cx-mascot__eye">
          <g class="cx-mascot__eye-open">
            <ellipse
              cx="258"
              cy="252"
              rx="35"
              ry="39"
              fill="var(--cx-auth-cat-eye)"
            />
            <g :clip-path="`url(#${uid}-eye-l)`">
              <g class="cx-mascot__pupil">
                <ellipse
                  cx="258"
                  cy="252"
                  rx="19"
                  ry="26"
                  fill="var(--cx-auth-cat-pupil)"
                />
                <ellipse
                  cx="258"
                  cy="266"
                  rx="13"
                  ry="9.5"
                  fill="var(--cx-auth-cat-iris)"
                  opacity="0.85"
                />
                <circle
                  cx="251.5"
                  cy="241.5"
                  r="6.5"
                  fill="var(--cx-auth-cat-eye)"
                />
                <circle
                  cx="264"
                  cy="262"
                  r="2.8"
                  fill="var(--cx-auth-cat-eye)"
                  opacity="0.85"
                />
              </g>
            </g>
          </g>
          <path class="cx-mascot__eye-shut" d="M226 252 Q256 278 286 252" />
        </g>

        <!-- 右眼 -->
        <g class="cx-mascot__eye">
          <g class="cx-mascot__eye-open">
            <ellipse
              cx="342"
              cy="252"
              rx="35"
              ry="39"
              fill="var(--cx-auth-cat-eye)"
            />
            <g :clip-path="`url(#${uid}-eye-r)`">
              <g class="cx-mascot__pupil">
                <ellipse
                  cx="342"
                  cy="252"
                  rx="19"
                  ry="26"
                  fill="var(--cx-auth-cat-pupil)"
                />
                <ellipse
                  cx="342"
                  cy="266"
                  rx="13"
                  ry="9.5"
                  fill="var(--cx-auth-cat-iris)"
                  opacity="0.85"
                />
                <circle
                  cx="335.5"
                  cy="241.5"
                  r="6.5"
                  fill="var(--cx-auth-cat-eye)"
                />
                <circle
                  cx="348"
                  cy="262"
                  r="2.8"
                  fill="var(--cx-auth-cat-eye)"
                  opacity="0.85"
                />
              </g>
            </g>
          </g>
          <path class="cx-mascot__eye-shut" d="M314 252 Q344 278 374 252" />
        </g>

        <!-- 胡须 -->
        <g
          class="cx-mascot__whisker"
          fill="none"
          stroke="var(--cx-auth-cat-whisker)"
          stroke-width="4"
          stroke-linecap="round"
        >
          <path d="M224 286 L166 274" />
          <path d="M224 298 L164 304" />
          <path d="M376 286 L434 274" />
          <path d="M376 298 L436 304" />
        </g>

        <!-- 鼻子与嘴巴 -->
        <path
          d="M291 279 Q300 274 309 279 Q306 288 300 290 Q294 288 291 279 Z"
          fill="var(--cx-auth-cat-nose)"
        />
        <g
          fill="none"
          stroke="var(--cx-auth-cat-ink)"
          stroke-width="5"
          stroke-linecap="round"
        >
          <path d="M300 291 C 299 299 291 301 286 296" />
          <path d="M300 291 C 301 299 309 301 314 296" />
        </g>

        <!-- 前爪：平时搭在书沿，闭眼时抬到脸颊 -->
        <g class="cx-mascot__paw cx-mascot__paw--l">
          <ellipse
            cx="262"
            cy="383"
            rx="27"
            ry="17"
            fill="var(--cx-auth-cat-cream)"
          />
          <path
            d="M252 380 v7 M262 381 v7 M272 380 v7"
            fill="none"
            stroke="var(--cx-auth-cat-deep)"
            stroke-width="3.2"
            stroke-linecap="round"
            opacity="0.5"
          />
        </g>
        <g class="cx-mascot__paw cx-mascot__paw--r">
          <ellipse
            cx="338"
            cy="383"
            rx="27"
            ry="17"
            fill="var(--cx-auth-cat-cream)"
          />
          <path
            d="M328 380 v7 M338 381 v7 M348 380 v7"
            fill="none"
            stroke="var(--cx-auth-cat-deep)"
            stroke-width="3.2"
            stroke-linecap="round"
            opacity="0.5"
          />
        </g>
      </g>
    </svg>
  </div>
</template>

<style scoped>
.cx-mascot {
  --cx-mascot-x: 0;
  --cx-mascot-y: 0;
  --cx-mascot-tilt: 0;
  position: relative;
  aspect-ratio: 600 / 520;
  max-width: 100%;
  -webkit-user-select: none;
  user-select: none;
}

.cx-mascot__art {
  display: block;
  width: 100%;
  height: 100%;
  overflow: visible;
}

/* ---------- 飘卡气泡 ---------- */
.cx-mascot__bubble {
  position: absolute;
  top: 0.5%;
  right: 1.5%;
  z-index: 2;
  padding: 8px 15px;
  border-radius: 16px;
  border: 1px solid var(--cx-auth-card-line);
  background: var(--cx-auth-card-paper);
  color: var(--cx-auth-card-ink);
  box-shadow: var(--cx-card-shadow);
  font-size: clamp(12.5px, 1.02vw, 13.5px);
  font-weight: var(--cx-fw-strong);
  line-height: 1.2;
  letter-spacing: 0;
  white-space: nowrap;
  pointer-events: none;
}
/* 气泡小尾巴，朝下指向猫 */
.cx-mascot__bubble::after {
  content: "";
  position: absolute;
  left: 26px;
  bottom: -6px;
  width: 10px;
  height: 10px;
  background: var(--cx-auth-card-paper);
  border-right: 1px solid var(--cx-auth-card-line);
  border-bottom: 1px solid var(--cx-auth-card-line);
  border-radius: 0 0 3px 0;
  transform: rotate(45deg);
}

.cx-mascot-bubble-enter-active,
.cx-mascot-bubble-leave-active {
  transition:
    opacity 140ms var(--cx-ease),
    transform 140ms var(--cx-ease);
}
.cx-mascot-bubble-enter-from {
  opacity: 0;
  transform: translateY(4px);
}
.cx-mascot-bubble-leave-to {
  opacity: 0;
  transform: translateY(-3px);
}

/* ---------- 背景与场景 ---------- */
.cx-mascot__ring {
  fill: none;
  stroke: var(--cx-auth-halo-ring);
  stroke-width: 2.2;
  stroke-dasharray: 3 11;
  stroke-linecap: round;
}
.cx-mascot__ground {
  fill: var(--cx-auth-ground);
}

.cx-mascot__card {
  fill: var(--cx-auth-card-paper);
  stroke: var(--cx-auth-card-line);
  stroke-width: 2;
}
.cx-mascot__line {
  fill: var(--cx-auth-card-line);
}
.cx-mascot__tag {
  fill: var(--cx-auth-card-ink);
  font-family: var(--cx-font);
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 0.04em;
}

.cx-mascot__float {
  animation: cx-mascot-float 4.8s var(--cx-ease) infinite alternate;
}
.cx-mascot__float--b {
  animation-duration: 5.6s;
  animation-delay: -1.8s;
}

.cx-mascot__tail {
  transform-box: view-box;
  transform-origin: 380px 376px;
  animation: cx-mascot-tail 4.2s var(--cx-ease) infinite alternate;
}

/* ---------- 猫 ---------- */
.cx-mascot__char {
  transform-box: view-box;
  transform-origin: 50% 77%;
  transform: rotate(calc(var(--cx-mascot-tilt, 0) * 1deg));
  transition: translate 320ms var(--cx-ease-spring);
}
.cx-mascot.is-closed .cx-mascot__char {
  translate: 0 5px;
}

.cx-mascot__pupil {
  transform: translate(
    calc(var(--cx-mascot-x, 0) * 12px),
    calc(var(--cx-mascot-y, 0) * 8px)
  );
}

.cx-mascot__eye-open {
  transform-box: fill-box;
  transform-origin: center;
  transition:
    transform 170ms var(--cx-ease),
    opacity 90ms linear;
}
.cx-mascot__eye-shut {
  fill: none;
  stroke: var(--cx-auth-cat-ink);
  stroke-width: 6.5;
  stroke-linecap: round;
  opacity: 0;
  transform: scaleY(0.5);
  transform-box: fill-box;
  transform-origin: center;
  transition:
    opacity 140ms var(--cx-ease) 60ms,
    transform 220ms var(--cx-spring);
}
.cx-mascot.is-closed .cx-mascot__eye-open,
.cx-mascot.is-blinking .cx-mascot__eye-open {
  transform: scaleY(0.08);
  opacity: 0;
}
.cx-mascot.is-closed .cx-mascot__eye-shut,
.cx-mascot.is-blinking .cx-mascot__eye-shut {
  opacity: 1;
  transform: scaleY(1);
}

.cx-mascot.is-blinking .cx-mascot__eye-open {
  transition:
    transform 80ms var(--cx-ease),
    opacity 50ms linear;
}
.cx-mascot.is-blinking .cx-mascot__eye-shut {
  transition:
    opacity 70ms var(--cx-ease),
    transform 110ms var(--cx-spring);
}

.cx-mascot__blush {
  opacity: 0.85;
  transform-box: fill-box;
  transform-origin: center;
  transition:
    transform 320ms var(--cx-ease-spring),
    opacity 220ms var(--cx-ease);
}
.cx-mascot.is-closed .cx-mascot__blush {
  transform: scale(1.16);
  opacity: 1;
}

.cx-mascot__paw {
  transform-box: fill-box;
  transform-origin: center;
  transition:
    transform 360ms var(--cx-ease-spring),
    opacity 200ms var(--cx-ease);
}
.cx-mascot__paw--l {
  opacity: 0;
  transform: translate(-34px, 86px) rotate(0deg);
}
.cx-mascot__paw--r {
  opacity: 0;
  transform: translate(34px, 86px) rotate(0deg);
}
.cx-mascot.is-closed .cx-mascot__paw--l {
  opacity: 1;
  transform: translate(-36px, -72px) rotate(-24deg);
}
.cx-mascot.is-closed .cx-mascot__paw--r {
  opacity: 1;
  transform: translate(36px, -72px) rotate(24deg);
}

@keyframes cx-mascot-float {
  from {
    transform: translateY(-5px);
  }
  to {
    transform: translateY(6px);
  }
}

@keyframes cx-mascot-tail {
  from {
    transform: rotate(-3deg);
  }
  to {
    transform: rotate(3deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-mascot__float,
  .cx-mascot__tail {
    animation: none;
  }
  .cx-mascot__char,
  .cx-mascot__eye-open,
  .cx-mascot__eye-shut,
  .cx-mascot__blush,
  .cx-mascot__paw {
    transition: none;
  }
  .cx-mascot-bubble-enter-active,
  .cx-mascot-bubble-leave-active {
    transition: none;
  }
}
</style>
