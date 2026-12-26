<script setup lang="ts">
import { computed, onBeforeUnmount, ref } from "vue";
import { RouterLink, type RouteLocationRaw } from "vue-router";
import CxIcon from "@/components/ui/CxIcon.vue";

/**
 * 编辑感故事区（参考稿 4：巨幅雾蓝窄体标题 + 倾斜的白边相纸照片 + 底部元信息）。
 * 五张相纸与底部缩略图一一对应，点任意一张就会换成它背后的故事与去往的页面；
 * 文案讲的是站里真实存在的五件事：资料库、讨论区、笔记与真题、毕业传承、经验长文。
 */
interface Slide {
  src: string;
  alt: string;
  kicker: string;
  title: string;
  copy: string;
  linkLabel: string;
  to: RouteLocationRaw;
  rot: number;
  ar: string;
}

const slides: Slide[] = [
  {
    src: "/images/library.webp",
    alt: "层层叠叠的书架，从近处一直延伸到远处",
    kicker: "资料库",
    title: "按课程找资料，打开就能用",
    copy: "课程笔记、历年真题、课件和经验长文都在这里。可以按课程、类型筛选，也能直接搜关键词；PDF 和图片支持在线预览，确认是你要的再下载。",
    linkLabel: "打开资料库",
    to: { name: "materials" },
    rot: -7,
    ar: "4 / 5",
  },
  {
    src: "/images/study-group.webp",
    alt: "几位同学围着笔记本电脑讨论",
    kicker: "讨论区",
    title: "题目没答案、课件对不上，直接发帖问",
    copy: "说清课程、章节或年份，知道的同学会在帖子下回复；问过的帖子和回复都留着，后面的人也能搜到。",
    linkLabel: "进讨论区看看",
    to: { name: "discussions" },
    rot: 4,
    ar: "4 / 3",
  },
  {
    src: "/images/notes.webp",
    alt: "摊开的横线笔记本与一支钢笔",
    kicker: "笔记与真题",
    title: "整理好的笔记和真题，省下重新整理的时间",
    copy: "红黑树推导、滑动窗口例题、高数易错题——把章节和考点梳理清楚，复习时直接对照着看。",
    linkLabel: "先看笔记类资料",
    to: { name: "materials", query: { type: 1 } },
    rot: -2,
    ar: "4 / 5",
  },
  {
    src: "/images/graduates.webp",
    alt: "毕业典礼上，学士帽被抛向天空",
    kicker: "毕业之前",
    title: "毕业清资料，别让笔记跟着 U 盘一起丢",
    copy: "把课程笔记、课件和真题传上来，填好课程和学期；毕业之后，学弟学妹仍然搜得到、下得到。",
    linkLabel: "上传一份资料",
    to: { name: "upload" },
    rot: 6,
    ar: "4 / 3",
  },
  {
    src: "/images/writing.webp",
    alt: "桌面上摊开的笔记本、笔与一杯咖啡",
    kicker: "经验长文",
    title: "选课、保研、实习，把过程和踩过的坑写清楚",
    copy: "时间线、准备步骤、哪些弯路不用走——写成一篇长文，下一个人照着准备，能少查很多帖子。",
    linkLabel: "看经验长文",
    to: { name: "materials", query: { type: 4 } },
    rot: -5,
    ar: "4 / 5",
  },
];

const active = ref(2);
const activeSlide = computed(() => slides[active.value] ?? slides[0]);

/* ---------- 相纸 3D 倾斜（React Bits TiltedCard 思路，零依赖 CSS 变量版） ----------
   指针悬停在哪张相纸上，哪张就朝指针轻微倾过去（±6°），照片反向微移 9px 做视差，
   同时一道柔光跟着指针扫过照片。只在精细指针 + 未开启「减少动态效果」时生效。 */
interface TiltState {
  id: number;
  rx: number;
  ry: number;
  px: number;
  py: number;
  gx: number;
  gy: number;
}
const tilt = ref<TiltState | null>(null);
let tiltRaf = 0;

const prefersReduced = () =>
  typeof window.matchMedia === "function" &&
  window.matchMedia("(prefers-reduced-motion: reduce)").matches;

function onTilt(e: PointerEvent, i: number) {
  if (e.pointerType === "touch" || prefersReduced()) return;
  const el = e.currentTarget;
  if (!(el instanceof HTMLElement)) return;
  const r = el.getBoundingClientRect();
  if (!r.width || !r.height) return;
  const nx = Math.max(
    -1,
    Math.min(1, (e.clientX - r.left - r.width / 2) / (r.width / 2)),
  );
  const ny = Math.max(
    -1,
    Math.min(1, (e.clientY - r.top - r.height / 2) / (r.height / 2)),
  );
  const next: TiltState = {
    id: i,
    rx: -ny * 6,
    ry: nx * 6,
    px: nx * 9,
    py: ny * 9,
    gx: nx * 50 + 50,
    gy: ny * 50 + 50,
  };
  if (!tiltRaf) {
    tiltRaf = requestAnimationFrame(() => {
      tiltRaf = 0;
      tilt.value = next;
    });
  }
}
function resetTilt() {
  tilt.value = null;
}
function frameStyle(i: number, rot: number) {
  const s: Record<string, string> = { "--rot": `${rot}deg` };
  if (tilt.value && tilt.value.id === i) {
    s["--tilt-x"] = `${tilt.value.rx.toFixed(2)}deg`;
    s["--tilt-y"] = `${tilt.value.ry.toFixed(2)}deg`;
    s["--pic-x"] = `${tilt.value.px.toFixed(1)}px`;
    s["--pic-y"] = `${tilt.value.py.toFixed(1)}px`;
    s["--glare-x"] = `${tilt.value.gx.toFixed(1)}%`;
    s["--glare-y"] = `${tilt.value.gy.toFixed(1)}%`;
  }
  return s;
}
onBeforeUnmount(() => cancelAnimationFrame(tiltRaf));
</script>

<template>
  <section id="story" class="cx-case" aria-labelledby="cx-case-title">
    <div class="cx-case__aura" aria-hidden="true" />

    <div class="cx-case__in">
      <header class="cx-case__bar">
        <span class="cx-case__meta">传薪 · 学长资料库</span>
        <RouterLink class="cx-case__link" :to="{ name: 'materials' }">
          资料库
          <CxIcon name="arrow-up-right" :size="13" :stroke="1.9" />
        </RouterLink>
      </header>

      <div class="cx-case__stage">
        <h2 id="cx-case-title" class="cx-case__title">
          <span>365</span>
          <span>DAYS OF PASSION</span>
        </h2>

        <ul class="cx-case__cards" aria-label="五个内容板块">
          <li
            v-for="(s, i) in slides"
            :key="s.src"
            class="cx-case__slot"
            :class="[`is-${i}`, { 'is-active': active === i }]"
            :style="{ '--ar': s.ar }"
          >
            <button
              type="button"
              class="cx-case__frame"
              :class="{
                'is-active': active === i,
                'is-tilting': tilt?.id === i,
              }"
              :style="frameStyle(i, s.rot)"
              :aria-pressed="active === i"
              :aria-label="`${s.kicker}：${s.title}`"
              @click="active = i"
              @pointermove="onTilt($event, i)"
              @pointerleave="resetTilt"
              @pointercancel="resetTilt"
            >
              <span class="cx-case__pic">
                <img
                  :src="s.src"
                  :alt="s.alt"
                  :loading="i === 2 ? 'eager' : 'lazy'"
                  decoding="async"
                />
              </span>
              <span class="cx-case__cap">
                <i class="cx-nums">{{ String(i + 1).padStart(2, "0") }}</i>
                <em>{{ s.kicker }}</em>
              </span>
            </button>
          </li>
        </ul>
      </div>

      <div class="cx-case__caption" aria-live="polite">
        <p class="cx-case__kicker">{{ activeSlide.kicker }}</p>
        <h3 class="cx-case__h">{{ activeSlide.title }}</h3>
        <p class="cx-case__copy">{{ activeSlide.copy }}</p>
        <RouterLink class="cx-case__go" :to="activeSlide.to">
          {{ activeSlide.linkLabel }}
          <CxIcon name="arrow-right" :size="15" :stroke="1.9" />
        </RouterLink>
      </div>

      <footer class="cx-case__foot">
        <div class="cx-case__thumbs" role="tablist" aria-label="切换内容板块">
          <button
            v-for="(s, i) in slides"
            :key="s.src"
            type="button"
            role="tab"
            class="cx-case__thumb"
            :class="{ 'is-active': active === i }"
            :aria-selected="active === i"
            :aria-label="`第 ${i + 1} 个板块：${s.kicker}`"
            @click="active = i"
          >
            <img :src="s.src" alt="" loading="lazy" decoding="async" />
          </button>
        </div>
      </footer>
    </div>
  </section>
</template>

<style scoped>
/* 开篇第一屏：紧跟 56px 页头，压缩上留白，让标题、相纸与字幕尽量落进首屏 */
.cx-case {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: 44px 0 var(--cx-s-9);
  color: var(--cx-night-ink);
}

.cx-case__aura {
  position: absolute;
  inset: 0;
  z-index: -1;
  background: radial-gradient(
    56% 46% at 50% 44%,
    var(--cx-home-pale-blue-soft) 0%,
    transparent 72%
  );
  pointer-events: none;
}

.cx-case__in {
  width: 100%;
  max-width: 1240px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
}

/* ---------- 顶部信息条 ---------- */
.cx-case__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-4);
  font-family: var(--cx-font-mono);
  font-size: 10.5px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--cx-night-ink-3);
}
.cx-case__link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--cx-night-ink-2);
  letter-spacing: 0.12em;
  transition: color var(--cx-d-fast) var(--cx-ease);
}
.cx-case__link:hover {
  color: var(--cx-night-ink);
}

/* ---------- 舞台：巨幅标题 + 五张相纸 ---------- */
.cx-case__stage {
  position: relative;
  display: grid;
  place-items: center;
  /* 随视口高度收缩：1080 屏仍是 610px，900 / 768 笔记本屏自动压到 520 / 460，字幕能留在首屏 */
  min-height: clamp(460px, 58vh, 610px);
  margin-top: var(--cx-s-2);
}

/* 巨幅展示标题：思源宋体，两行「把资料 / 传下去」收在 1240 版心内 */
.cx-case__title {
  position: relative;
  z-index: 1;
  margin: 0;
  text-align: center;
  font-family: var(--cx-font-serif);
  font-size: clamp(38px, 7vw, 104px);
  font-weight: 700;
  line-height: 0.96;
  letter-spacing: -0.01em;
  text-transform: uppercase;
  color: var(--cx-home-pale-blue);
  user-select: none;
}
.cx-case__title span {
  display: block;
  white-space: nowrap;
}

.cx-case__cards {
  position: absolute;
  inset: 0;
  pointer-events: none;
}
.cx-case__slot {
  position: absolute;
  z-index: 2;
  pointer-events: auto;
}
.cx-case__slot.is-active {
  z-index: 6;
}
.cx-case__slot.is-0 {
  left: 1.5%;
  top: 28%;
  width: 172px;
}
.cx-case__slot.is-1 {
  left: 18%;
  top: 55%;
  width: 208px;
}
.cx-case__slot.is-2 {
  left: 50%;
  top: 50%;
  width: 264px;
  margin-left: -132px;
  margin-top: -152px;
}
.cx-case__slot.is-3 {
  right: 17%;
  top: 52%;
  width: 204px;
}
.cx-case__slot.is-4 {
  right: 1.5%;
  top: 24%;
  width: 174px;
}

.cx-case__frame {
  display: flex;
  flex-direction: column;
  width: 100%;
  padding: 9px 9px 8px;
  border-radius: 6px;
  background: var(--cx-home-paper);
  color: var(--cx-home-paper-ink);
  text-align: left;
  cursor: pointer;
  box-shadow:
    var(--cx-night-shadow),
    0 2px 6px var(--cx-night-line-2);
  opacity: 0.8;
  /* --tilt-x / --tilt-y 由指针写入（默认 0deg）：静止时透视 + 零旋转等于原样 */
  transform: perspective(900px) rotate(var(--rot, 0deg))
    rotateX(var(--tilt-x, 0deg)) rotateY(var(--tilt-y, 0deg));
  transform-origin: 50% 60%;
  transition:
    transform var(--cx-d-slow) var(--cx-spring),
    opacity var(--cx-d-base) var(--cx-ease),
    box-shadow var(--cx-d-base) var(--cx-ease);
  will-change: transform;
}
.cx-case__frame.is-active {
  opacity: 1;
  transform: perspective(900px) rotate(0deg) rotateX(var(--tilt-x, 0deg))
    rotateY(var(--tilt-y, 0deg)) scale(1.07) translateY(-4px);
}
/* 指针在相纸上时倾斜要跟手：过渡收短；移开后恢复上面的长弹簧慢慢归位 */
.cx-case__frame.is-tilting {
  transition:
    transform 0.16s ease-out,
    opacity var(--cx-d-base) var(--cx-ease),
    box-shadow var(--cx-d-base) var(--cx-ease);
}

@media (hover: hover) and (pointer: fine) {
  .cx-case__frame:hover {
    opacity: 1;
  }
  .cx-case__slot:not(.is-active) .cx-case__frame:hover {
    transform: perspective(900px) rotate(calc(var(--rot, 0deg) * 0.45))
      rotateX(var(--tilt-x, 0deg)) rotateY(var(--tilt-y, 0deg)) translateY(-7px)
      scale(1.02);
  }
}

.cx-case__pic {
  position: relative;
  display: block;
  overflow: hidden;
  width: 100%;
  aspect-ratio: var(--ar, 4 / 5);
  border-radius: 3px;
  background: var(--cx-night-4);
}
/* 照片上的反光：圆心跟着指针（--glare-x / -y），只在相纸被倾斜时淡入 */
.cx-case__pic::after {
  content: "";
  position: absolute;
  inset: 0;
  background: radial-gradient(
    220px circle at var(--glare-x, 50%) var(--glare-y, 50%),
    var(--cx-home-glare),
    transparent 68%
  );
  mix-blend-mode: screen;
  opacity: 0;
  transition: opacity var(--cx-d-base) var(--cx-ease);
  pointer-events: none;
}
.cx-case__frame.is-tilting .cx-case__pic::after {
  opacity: 1;
}
/* 触屏 / 无悬停设备：不创建反光层（倾斜只在精细指针上生效） */
@media (hover: none), (pointer: coarse) {
  .cx-case__pic::after {
    display: none;
  }
}
.cx-case__pic img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--cx-d-slow) var(--cx-ease);
}
@media (hover: hover) and (pointer: fine) {
  .cx-case__frame:hover .cx-case__pic img {
    /* --pic-x / -y：照片相对相纸反向微移，做出层次 */
    transform: scale(1.05) translate3d(var(--pic-x, 0px), var(--pic-y, 0px), 0);
  }
}
.cx-case__cap {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 7px 2px 1px;
  font-family: var(--cx-font-mono);
  font-size: 9px;
  line-height: 1.2;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}
.cx-case__cap i {
  font-style: normal;
  opacity: 0.55;
}
.cx-case__cap em {
  font-style: normal;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 当前故事字幕 ---------- */
.cx-case__caption {
  max-width: 600px;
  min-height: 176px;
  margin: var(--cx-s-5) auto 0;
  text-align: center;
}
.cx-case__kicker {
  margin: 0;
  font-family: var(--cx-font-mono);
  font-size: 10.5px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--cx-home-pale-blue);
}
.cx-case__h {
  margin: 10px 0 0;
  font-family: var(--cx-font-serif);
  font-size: clamp(21px, 2.2vw, 30px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.35;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-case__copy {
  margin: 10px auto 0;
  max-width: 46ch;
  font-size: var(--cx-fs-small);
  line-height: 1.7;
  color: var(--cx-night-ink-2);
}
.cx-case__go {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 14px;
  padding-bottom: 2px;
  border-bottom: 1px solid var(--cx-night-line-3);
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-night-ink);
  transition:
    color var(--cx-d-fast) var(--cx-ease),
    border-color var(--cx-d-fast) var(--cx-ease);
}
.cx-case__go:hover {
  color: var(--cx-home-pale-blue);
  border-color: var(--cx-home-pale-blue);
}

/* ---------- 底部：缩略图切换 ---------- */
.cx-case__foot {
  display: flex;
  justify-content: center;
  margin-top: var(--cx-s-6);
  padding-top: var(--cx-s-5);
  border-top: 1px solid var(--cx-night-line);
}

.cx-case__thumbs {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cx-case__thumb {
  width: 58px;
  height: 40px;
  padding: 0;
  overflow: hidden;
  border-radius: 7px;
  border: 1px solid transparent;
  background: var(--cx-night-4);
  opacity: 0.42;
  cursor: pointer;
  transition:
    opacity var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-spring),
    border-color var(--cx-d-fast) var(--cx-ease);
}
.cx-case__thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cx-case__thumb:hover {
  opacity: 0.82;
}
.cx-case__thumb.is-active {
  opacity: 1;
  border-color: var(--cx-home-pale-blue);
  transform: translateY(-2px);
}

/* ---------- 中屏 ---------- */
@media (max-width: 1080px) {
  .cx-case__stage {
    min-height: clamp(440px, 56vh, 540px);
  }
  .cx-case__slot.is-0 {
    left: 0;
    top: 26%;
    width: 142px;
  }
  .cx-case__slot.is-1 {
    left: 11%;
    top: 58%;
    width: 172px;
  }
  .cx-case__slot.is-2 {
    width: 224px;
    margin-left: -112px;
    margin-top: -130px;
  }
  .cx-case__slot.is-3 {
    right: 10%;
    top: 56%;
    width: 170px;
  }
  .cx-case__slot.is-4 {
    right: 0;
    top: 22%;
    width: 144px;
  }
}

@media (max-width: 760px) {
  .cx-case__stage {
    display: block;
    min-height: 0;
    padding-top: var(--cx-s-5);
  }
  .cx-case__title {
    font-size: clamp(26px, 8.5vw, 60px);
    line-height: 1;
  }
  .cx-case__cards {
    position: static;
  }
  .cx-case__slot {
    display: none;
  }
  .cx-case__slot.is-active {
    display: block;
    position: relative;
    inset: auto;
    width: min(68vw, 280px);
    margin: var(--cx-s-6) auto 0;
    transform: none;
  }
  .cx-case__frame {
    opacity: 1;
    transform: rotate(var(--rot, 0deg));
  }
  .cx-case__frame.is-active {
    transform: rotate(calc(var(--rot, 0deg) * -0.3));
  }
  .cx-case__caption {
    min-height: 0;
    margin-top: var(--cx-s-6);
  }
  .cx-case__foot {
    margin-top: var(--cx-s-6);
    padding-top: var(--cx-s-4);
  }
  .cx-case__thumbs {
    flex-wrap: wrap;
    justify-content: center;
  }
}

/* 矮屏笔记本（1366×768 等）：再收一点上下留白，保证标题 + 五张相纸 + 字幕完整落在首屏 */
@media (min-width: 761px) and (max-height: 840px) {
  .cx-case {
    padding-top: 26px;
  }
  .cx-case__caption {
    margin-top: var(--cx-s-4);
  }
  .cx-case__foot {
    margin-top: var(--cx-s-5);
  }
}

@media (max-width: 380px) {
  .cx-case__title {
    font-size: 26px;
  }
  .cx-case__thumb {
    width: 50px;
    height: 36px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-case__frame,
  .cx-case__pic img,
  .cx-case__thumb,
  .cx-case__link,
  .cx-case__go {
    transition: none;
  }
  /* 静止态：不倾斜、不反光 */
  .cx-case__pic::after {
    display: none;
  }
}
</style>
