<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from "vue";

/**
 * 纸纹掠光（全站固定底层：纸纹 + 缓慢斜掠的柔光带 + 跟随指针的光池）
 * - 纸纹：程序生成的可平铺纸纤维贴图（Canvas 2D，无图片、无依赖），同时含
 *   「暖白纤维高光」与「深色纸齿暗粒」：浅色纸面显出暗粒，深色底显出纤维高光；
 * - 掠光：CSS 动画驱动的一条大斜向柔光带，28s 缓慢来回斜掠，只动 transform；
 * - 光池：精细指针设备上，暖光池带一点延迟跟着鼠标走，同时把掠光带轻轻拉向同一侧；
 * - 触屏 / 无悬停设备：光池与掠光带保持 CSS 默认位置，仅保留掠光动画；
 * - prefers-reduced-motion: reduce：掠光带停在静止位置，不启动 rAF 与指针监听。
 * 颜色全部来自 tokens.css 的 --cx-paper-*，深浅主题由令牌切换。
 */

const rootRef = ref<HTMLDivElement | null>(null);
const canvasRef = ref<HTMLCanvasElement | null>(null);

const TILE = 256;

type Triplet = [number, number, number];

function parseTriplet(v: string): Triplet | null {
  const parts = v.split(",").map((s) => parseFloat(s.trim()));
  return parts.length === 3 && parts.every((n) => Number.isFinite(n))
    ? [parts[0], parts[1], parts[2]]
    : null;
}

/** 固定种子伪随机：每次刷新纸纹一致 */
function mulberry32(seed: number) {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

/** 生成 256×256 可平铺纸纹：细颗粒纸齿 + 低频云斑 + 短纤维 + 纸屑小点 */
function buildTile(hi: Triplet, lo: Triplet): HTMLCanvasElement | null {
  const tile = document.createElement("canvas");
  tile.width = TILE;
  tile.height = TILE;
  const tc = tile.getContext("2d");
  if (!tc) return null;

  const rnd = mulberry32(0x20261225);
  const img = tc.createImageData(TILE, TILE);
  const data = img.data;
  const TAU = Math.PI * 2;
  const p1 = rnd() * TAU;
  const p2 = rnd() * TAU;
  const p3 = rnd() * TAU;

  for (let y = 0; y < TILE; y++) {
    const yn = y / TILE;
    for (let x = 0; x < TILE; x++) {
      const xn = x / TILE;
      // 周期性低频斑驳（整数周期，保证平铺无缝）
      const mott =
        Math.sin(TAU * (xn * 2 + p1)) * Math.sin(TAU * (yn * 1 + p2)) * 0.55 +
        Math.sin(TAU * (xn * 1 + p3) + Math.cos(TAU * (yn * 3 + p1))) * 0.3 +
        Math.sin(TAU * (xn * 3 + yn * 2 + p2)) * 0.25;
      const tooth = rnd() - 0.5;
      const tone = tooth * 1.25 + mott * 0.34;
      const idx = (y * TILE + x) * 4;
      const isHi = tone >= 0;
      const c = isHi ? hi : lo;
      const mag = Math.pow(Math.min(1, Math.abs(tone)), 1.35);
      data[idx] = c[0];
      data[idx + 1] = c[1];
      data[idx + 2] = c[2];
      data[idx + 3] = Math.round(
        Math.min(1, mag * (isHi ? 0.115 : 0.17)) * 255,
      );
    }
  }
  tc.putImageData(img, 0, 0);

  const wrap = (
    x: number,
    y: number,
    draw: (dx: number, dy: number) => void,
  ) => {
    for (const dy of [-TILE, 0, TILE]) {
      for (const dx of [-TILE, 0, TILE]) draw(x + dx, y + dy);
    }
  };

  // 短纤维：略带弯曲的细线，高光 / 暗色各半
  tc.lineCap = "round";
  for (let i = 0; i < 50; i++) {
    const isHi = rnd() < 0.5;
    const c = isHi ? hi : lo;
    const a = 0.035 + rnd() * 0.085;
    const x = rnd() * TILE;
    const y = rnd() * TILE;
    const ang = rnd() * Math.PI;
    const len = 6 + rnd() * 26;
    const bend = (rnd() - 0.5) * len * 0.6;
    const ex = x + Math.cos(ang) * len;
    const ey = y + Math.sin(ang) * len;
    const mx = (x + ex) / 2 - Math.sin(ang) * bend;
    const my = (y + ey) / 2 + Math.cos(ang) * bend;
    tc.strokeStyle = `rgba(${c[0]}, ${c[1]}, ${c[2]}, ${a.toFixed(3)})`;
    tc.lineWidth = 0.5 + rnd() * 0.7;
    wrap(x, y, (sx, sy) => {
      tc.beginPath();
      tc.moveTo(sx, sy);
      tc.quadraticCurveTo(
        mx + (sx - x),
        my + (sy - y),
        ex + (sx - x),
        ey + (sy - y),
      );
      tc.stroke();
    });
  }

  // 纸屑小点：手工纸里零星的浆块 / 杂质
  for (let i = 0; i < 76; i++) {
    const isHi = rnd() < 0.45;
    const c = isHi ? hi : lo;
    const a = 0.05 + rnd() * 0.1;
    const rad = 0.45 + rnd() * 0.7;
    const x = rnd() * TILE;
    const y = rnd() * TILE;
    tc.fillStyle = `rgba(${c[0]}, ${c[1]}, ${c[2]}, ${a.toFixed(3)})`;
    wrap(x, y, (sx, sy) => {
      tc.beginPath();
      tc.arc(sx, sy, rad, 0, Math.PI * 2);
      tc.fill();
    });
  }

  return tile;
}

let tile: HTMLCanvasElement | null = null;
let raf = 0;
let resizeRaf = 0;
let last = 0;
let curX = 0;
let curY = 0;
let tgtX = 0;
let tgtY = 0;
let lean = 0;
let fine = false;
let reduce = false;
let moved = false;
let mqFine: MediaQueryList | null = null;
let mqReduce: MediaQueryList | null = null;

const clamp = (v: number, min: number, max: number) =>
  Math.max(min, Math.min(max, v));

function clearVars() {
  const root = rootRef.value;
  if (!root) return;
  root.style.removeProperty("--cx-paper-lamp-x");
  root.style.removeProperty("--cx-paper-lamp-y");
  root.style.removeProperty("--cx-paper-px");
}

function syncVars() {
  const root = rootRef.value;
  if (!root) return;
  root.style.setProperty("--cx-paper-lamp-x", `${curX.toFixed(1)}px`);
  root.style.setProperty("--cx-paper-lamp-y", `${curY.toFixed(1)}px`);
  root.style.setProperty("--cx-paper-px", lean.toFixed(3));
}

function renderGrain() {
  const canvas = canvasRef.value;
  if (!canvas || !tile) return;
  const w = Math.max(1, window.innerWidth);
  const h = Math.max(1, window.innerHeight);
  const dpr = Math.min(window.devicePixelRatio || 1, 1.5);
  const pw = Math.round(w * dpr);
  const ph = Math.round(h * dpr);
  if (canvas.width !== pw || canvas.height !== ph) {
    canvas.width = pw;
    canvas.height = ph;
  }
  const c = canvas.getContext("2d");
  if (!c) return;
  c.setTransform(1, 0, 0, 1, 0, 0);
  c.clearRect(0, 0, pw, ph);
  c.setTransform(dpr, 0, 0, dpr, 0, 0);
  const pat = c.createPattern(tile, "repeat");
  if (!pat) return;
  c.fillStyle = pat;
  c.fillRect(0, 0, w, h);
}

function onPointer(e: PointerEvent) {
  if (e.pointerType === "touch") return;
  tgtX = clamp(e.clientX, 0, window.innerWidth);
  tgtY = clamp(e.clientY, 0, window.innerHeight);
  moved = true;
  kick();
}

/** 逐帧缓动追随目标；靠拢后自动停表，静止时不占 rAF */
function frame(now: number) {
  raf = 0;
  if (!last) last = now;
  const dt = Math.min(0.05, (now - last) / 1000);
  last = now;
  const k = 1 - Math.exp(-dt * 2.4);
  curX += (tgtX - curX) * k;
  curY += (tgtY - curY) * k;
  const w = Math.max(1, window.innerWidth);
  const targetLean = clamp((tgtX / w - 0.5) * 2, -1, 1);
  lean += (targetLean - lean) * Math.min(1, dt * 2.2);
  syncVars();
  if (
    Math.abs(tgtX - curX) > 0.2 ||
    Math.abs(tgtY - curY) > 0.2 ||
    Math.abs(targetLean - lean) > 0.002
  ) {
    raf = requestAnimationFrame(frame);
  }
}

function kick() {
  if (raf || !fine || reduce || document.hidden) return;
  last = 0;
  raf = requestAnimationFrame(frame);
}

function start() {
  if (!fine || reduce || document.hidden) return;
  window.addEventListener("pointermove", onPointer, { passive: true });
  if (!moved) {
    const w = Math.max(1, window.innerWidth);
    const h = Math.max(1, window.innerHeight);
    curX = tgtX = w * 0.5;
    curY = tgtY = h * 0.34;
  }
  syncVars();
  kick();
}

function stop() {
  if (raf) cancelAnimationFrame(raf);
  raf = 0;
  window.removeEventListener("pointermove", onPointer);
}

function applyPointerMode() {
  if (reduce || !fine) {
    stop();
    clearVars();
  } else {
    start();
  }
}

function onMediaChange() {
  reduce = mqReduce?.matches ?? false;
  fine = mqFine?.matches ?? false;
  applyPointerMode();
}

function onResize() {
  if (resizeRaf) return;
  resizeRaf = requestAnimationFrame(() => {
    resizeRaf = 0;
    renderGrain();
    const w = Math.max(1, window.innerWidth);
    const h = Math.max(1, window.innerHeight);
    if (moved) {
      tgtX = clamp(tgtX, 0, w);
      tgtY = clamp(tgtY, 0, h);
      curX = clamp(curX, 0, w);
      curY = clamp(curY, 0, h);
    } else {
      curX = tgtX = w * 0.5;
      curY = tgtY = h * 0.34;
    }
    if (fine && !reduce) {
      syncVars();
      kick();
    }
  });
}

function onVisibility() {
  if (document.hidden) stop();
  else if (fine && !reduce) start();
}

onMounted(() => {
  const canvas = canvasRef.value;
  if (!canvas) return;
  const cs = getComputedStyle(canvas);
  const hi = parseTriplet(cs.getPropertyValue("--cx-paper-grain-hi"));
  const lo = parseTriplet(cs.getPropertyValue("--cx-paper-grain-lo"));
  if (hi && lo) {
    tile = buildTile(hi, lo);
    renderGrain();
  }

  mqReduce = window.matchMedia("(prefers-reduced-motion: reduce)");
  mqFine = window.matchMedia("(hover: hover) and (pointer: fine)");
  reduce = mqReduce.matches;
  fine = mqFine.matches;
  mqReduce.addEventListener("change", onMediaChange);
  mqFine.addEventListener("change", onMediaChange);
  applyPointerMode();

  window.addEventListener("resize", onResize, { passive: true });
  document.addEventListener("visibilitychange", onVisibility);
});

onBeforeUnmount(() => {
  stop();
  cancelAnimationFrame(resizeRaf);
  resizeRaf = 0;
  window.removeEventListener("resize", onResize);
  document.removeEventListener("visibilitychange", onVisibility);
  mqReduce?.removeEventListener("change", onMediaChange);
  mqFine?.removeEventListener("change", onMediaChange);
});
</script>

<template>
  <div ref="rootRef" class="cx-paper" aria-hidden="true">
    <canvas ref="canvasRef" class="cx-paper__grain"></canvas>
    <div class="cx-paper__sweep-wrap">
      <span class="cx-paper__sweep"></span>
    </div>
    <span class="cx-paper__lamp"></span>
  </div>
</template>

<style scoped>
.cx-paper {
  position: fixed;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  pointer-events: none;
}

/* 纸纹层：程序生成的静态纤维贴图 */
.cx-paper__grain {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
}

/* 掠光带：斜向大柔光条，缓慢从右上掠向左下再返回 */
.cx-paper__sweep-wrap {
  position: absolute;
  left: 50%;
  top: 46%;
  width: 150vmax;
  height: 50vmax;
  margin-left: -75vmax;
  margin-top: -25vmax;
  translate: calc(var(--cx-paper-px, 0) * 36px) 0;
}
.cx-paper__sweep {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    var(--cx-paper-sweep-cool) 14%,
    var(--cx-paper-sweep-soft) 28%,
    var(--cx-paper-sweep-mid) 48%,
    var(--cx-paper-sweep-mid) 52%,
    var(--cx-paper-sweep-soft) 72%,
    transparent 88%
  );
  /* 光带沿长轴渐变，短轴两端用蒙版收边，旋转后不会留下直边接缝 */
  -webkit-mask-image: linear-gradient(
    180deg,
    transparent 0%,
    black 24%,
    black 76%,
    transparent 100%
  );
  mask-image: linear-gradient(
    180deg,
    transparent 0%,
    black 24%,
    black 76%,
    transparent 100%
  );
  animation: cx-paper-sweep 28s ease-in-out infinite alternate;
  will-change: transform;
}

/* 光池：跟着指针缓慢拖动的暖光 */
.cx-paper__lamp {
  position: absolute;
  left: 0;
  top: 0;
  display: block;
  width: 92vmax;
  height: 66vmax;
  margin-left: -46vmax;
  margin-top: -33vmax;
  background: radial-gradient(
    closest-side,
    var(--cx-paper-lamp-core) 0%,
    var(--cx-paper-lamp-mid) 46%,
    transparent 100%
  );
  transform: translate3d(
    var(--cx-paper-lamp-x, 50vw),
    var(--cx-paper-lamp-y, 34vh),
    0
  );
  will-change: transform;
}

@keyframes cx-paper-sweep {
  from {
    transform: translate3d(-54vmax, 22vmax, 0) rotate(-22deg);
  }
  to {
    transform: translate3d(54vmax, -22vmax, 0) rotate(-22deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-paper__sweep {
    animation: none;
    transform: translate3d(-16vmax, 8vmax, 0) rotate(-22deg);
  }
  .cx-paper__sweep-wrap {
    translate: none;
  }
  .cx-paper__lamp {
    transform: translate3d(50vw, 34vh, 0);
  }
}
</style>
