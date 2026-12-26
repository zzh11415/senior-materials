<script setup lang="ts">
import { onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import type { MaterialVO } from "@/types/api";
import { formatBytes, typeColorVar, typeLabel } from "@/utils/format";

/**
 * 首屏主视觉：一叠被"递出来"的资料卡，故意越出容器压到视口右缘。
 * - 进场：三张从完全叠合的状态扇形展开（旋转 + 位移），240ms 间隔
 * - 视差：三层用 view() 滚动时间线以 0.05/0.09/0.14 的差速上移（只 transform）
 * - 前卡是真实资料，整卡可点进详情
 * - 降级：不支持 scroll timeline 时只是没有视差；reduced-motion 直接终态
 */
const props = defineProps<{ docs: MaterialVO[]; featuredId?: string }>();

const open = ref(false);
onMounted(() => {
  const t = window.setTimeout(() => (open.value = true), 120);
  return () => window.clearTimeout(t);
});

const layers = ["--back", "--mid", "--front"] as const;
function docAt(i: number) {
  return props.docs[i] as MaterialVO | undefined;
}
</script>

<template>
  <div class="cx-visual" :class="{ 'is-open': open }" aria-hidden="false">
    <span class="cx-visual__blob cx-visual__blob--a" />
    <span class="cx-visual__blob cx-visual__blob--b" />

    <div class="cx-visual__stack">
      <template v-for="(l, i) in layers" :key="l">
        <article v-if="docAt(i)" class="cx-doc" :class="['cx-doc' + l]">
          <header class="cx-doc__bar">
            <i
              class="cx-doc__dot"
              :style="{ background: typeColorVar(docAt(i)!.type) }"
            />
            <span class="cx-doc__type">{{
              docAt(i)!.typeName || typeLabel(docAt(i)!.type)
            }}</span>
            <span class="cx-doc__ext cx-mono">{{
              (docAt(i)!.extendName || "").replace(/^\./, "")
            }}</span>
          </header>
          <h3 class="cx-doc__title">{{ docAt(i)!.title }}</h3>
          <p class="cx-doc__course">
            {{ docAt(i)!.courseName || "未归属课程" }}
          </p>
          <span class="cx-doc__rule" />
          <p class="cx-doc__lines"><span /><span /><span /><span /></p>
          <footer class="cx-doc__foot cx-nums">
            <span>{{ formatBytes(docAt(i)!.fileSize) }}</span>
            <span>{{ docAt(i)!.downloadCount }} 次下载</span>
            <span>{{ docAt(i)!.thanksCount }} 感谢</span>
          </footer>
        </article>
      </template>
    </div>

    <RouterLink
      v-if="docAt(2)"
      class="cx-visual__hit"
      :to="{ name: 'material-detail', params: { id: docAt(2)!.id } }"
    >
      看这份<em aria-hidden="true">→</em>
    </RouterLink>

    <div class="cx-visual__chip">
      <span class="cx-visual__chipK">已归档</span>
      <strong class="cx-visual__chipV cx-nums">{{
        docs.length ? "✓" : ""
      }}</strong>
    </div>
  </div>
</template>

<style scoped>
.cx-visual {
  position: relative;
  width: 100%;
  max-width: 460px;
  min-height: 420px;
}

/* 两团慢速漂移的 tint：--a 填住标题与卡叠之间的真空，--b 在出血侧托底 */
.cx-visual__blob {
  position: absolute;
  border-radius: var(--cx-r-full);
  filter: blur(46px);
  opacity: 0.85;
  pointer-events: none;
  will-change: transform;
}
.cx-visual__blob--a {
  width: 320px;
  height: 320px;
  left: -70px;
  top: -40px;
  background: var(--cx-tint-note);
  animation: cx-drift 22s var(--cx-ambient) infinite alternate;
}
.cx-visual__blob--b {
  width: 220px;
  height: 220px;
  right: -50px;
  bottom: -20px;
  background: var(--cx-tint-slide);
  animation: cx-drift 28s var(--cx-ambient) infinite alternate-reverse;
}
@keyframes cx-drift {
  from {
    transform: translate3d(0, 0, 0) scale(1);
  }
  to {
    transform: translate3d(-26px, 22px, 0) scale(1.08);
  }
}

.cx-visual__stack {
  position: relative;
  height: 400px;
  perspective: 1400px;
}

/* 三张卡：从完全叠合 → 向右扇形展开。**只有次要的后两张越出视口右缘**，
   前卡（真正可点的那张）完整留在画面内 —— 主卡的标题被截成半句话会被读成 bug。
   一律用 left: 0 + translateX 定位，叠合→展开只动 transform，不触发回流。 */
.cx-doc {
  position: absolute;
  left: 0;
  top: 0;
  width: 380px;
  padding: 18px 20px 16px;
  border-radius: var(--cx-r-xl);
  background: var(--cx-surface);
  border: 1px solid var(--cx-line);
  box-shadow: var(--cx-shadow-lg);
  transform-origin: 20% 90%;
  transition:
    transform var(--cx-d-enter) var(--cx-spring),
    opacity var(--cx-d-slow) var(--cx-ease);
  backface-visibility: hidden;
}
.cx-doc--back {
  opacity: 0.5;
  transform: translate3d(224px, -6px, 0) rotate(6deg) scale(0.94);
}
.cx-doc--mid {
  opacity: 0.76;
  transform: translate3d(112px, 12px, 0) rotate(2.5deg) scale(0.97);
}
.cx-doc--front {
  z-index: 3;
  transform: translate3d(0, 24px, 0) rotate(-1deg);
}
.cx-visual:not(.is-open) .cx-doc--back {
  opacity: 0.15;
  transform: translate3d(40px, 20px, 0) rotate(0.5deg) scale(0.97);
}
.cx-visual:not(.is-open) .cx-doc--mid {
  opacity: 0.4;
  transform: translate3d(24px, 10px, 0) rotate(0deg) scale(0.98);
}
.cx-visual:not(.is-open) .cx-doc--front {
  transform: translate3d(0, 0, 0) rotate(0deg);
}

/* ---------- 卡叠的手感 ----------
   整块可点（前卡就是链接），所以它得先“接住”指针：
   hover 时前卡从叠里抬起来一点、后两张让开位置；按住时前卡压回去、
   后两张往里收。松手才导航，所以这两段就是“按下去”的唯一反馈。
   用 :has() 选，因为命中区在卡片之后。 */
@media (hover: hover) and (pointer: fine) {
  .cx-visual:has(.cx-visual__hit:hover) .cx-doc--front {
    transform: translate3d(0, 12px, 0) rotate(-1.6deg) scale(1.016);
  }
  .cx-visual:has(.cx-visual__hit:hover) .cx-doc--mid {
    transform: translate3d(128px, 14px, 0) rotate(3.2deg) scale(0.975);
  }
  .cx-visual:has(.cx-visual__hit:hover) .cx-doc--back {
    transform: translate3d(244px, -10px, 0) rotate(7.5deg) scale(0.93);
  }
  .cx-visual:has(.cx-visual__hit:hover) .cx-visual__chip {
    transform: translateY(-3px);
    border-color: var(--cx-accent-soft);
  }
}
/* 按住：比 hover 快，否则“压下去”会跟在手后面 */
.cx-visual:has(.cx-visual__hit:active) .cx-doc {
  transition-duration: var(--cx-d-fast);
}
.cx-visual:has(.cx-visual__hit:active) .cx-doc--front {
  transform: translate3d(0, 30px, 0) rotate(-0.6deg) scale(0.982);
}
.cx-visual:has(.cx-visual__hit:active) .cx-doc--mid {
  transform: translate3d(92px, 18px, 0) rotate(1.6deg) scale(0.955);
  opacity: 0.62;
}
.cx-visual:has(.cx-visual__hit:active) .cx-doc--back {
  transform: translate3d(176px, 2px, 0) rotate(4.4deg) scale(0.915);
  opacity: 0.4;
}

/* 视差：三层不同速度（支持时启用） */
@supports (animation-timeline: view(block)) {
  .cx-doc--back {
    animation: cx-par-back linear both;
    animation-timeline: view(block);
    animation-range: cover 0% cover 100%;
  }
  .cx-doc--mid {
    animation: cx-par-mid linear both;
    animation-timeline: view(block);
    animation-range: cover 0% cover 100%;
  }
  .cx-doc--front {
    animation: cx-par-front linear both;
    animation-timeline: view(block);
    animation-range: cover 0% cover 100%;
  }
}
@keyframes cx-par-back {
  from {
    translate: 0 26px;
  }
  to {
    translate: 0 -26px;
  }
}
@keyframes cx-par-mid {
  from {
    translate: 0 16px;
  }
  to {
    translate: 0 -34px;
  }
}
@keyframes cx-par-front {
  from {
    translate: 0 6px;
  }
  to {
    translate: 0 -56px;
  }
}

.cx-doc__bar {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-bottom: 12px;
}
.cx-doc__dot {
  width: 7px;
  height: 7px;
  border-radius: var(--cx-r-full);
}
.cx-doc__type {
  font-size: 12px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
}
.cx-doc__ext {
  margin-left: auto;
  font-size: 10.5px;
  letter-spacing: 0.06em;
  color: var(--cx-ink-3);
  padding: 2px 6px;
  border-radius: var(--cx-r-sm);
  background: var(--cx-surface-3);
}
.cx-doc__title {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.32;
  letter-spacing: var(--cx-ls-body);
  color: var(--cx-ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.cx-doc__course {
  margin: 0;
  font-size: 12.5px;
  color: var(--cx-ink-3);
}
.cx-doc__rule {
  display: block;
  height: 1px;
  margin: 14px 0 12px;
  background: var(--cx-line);
}
.cx-doc__lines {
  margin: 0 0 14px;
  display: flex;
  flex-direction: column;
  gap: 7px;
}
.cx-doc__lines span {
  height: 7px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-3);
}
.cx-doc__lines span:nth-child(1) {
  width: 58%;
}
.cx-doc__lines span:nth-child(2) {
  width: 44%;
}
.cx-doc__lines span:nth-child(3) {
  width: 52%;
}
.cx-doc__lines span:nth-child(4) {
  width: 28%;
}
.cx-doc__foot {
  display: flex;
  gap: 10px;
  font-size: 11.5px;
  color: var(--cx-ink-3);
}

/* 前卡的点击区（跟随前卡的 left:0 / top:24px） */
.cx-visual__hit {
  position: absolute;
  left: 0;
  top: 24px;
  width: 380px;
  height: 300px;
  z-index: 4;
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  padding: 0 22px 18px 0;
  font-size: 13px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-3);
  text-decoration: none;
  opacity: 0;
  transform: translateY(8px);
  transition:
    opacity var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-spring);
}
@media (hover: hover) and (pointer: fine) {
  .cx-visual__hit:hover {
    opacity: 1;
    transform: translateY(0);
    color: var(--cx-accent);
  }
  .cx-visual__hit:hover em {
    transform: translateX(3px);
  }
}
.cx-visual__hit em {
  font-style: normal;
  margin-left: 5px;
  display: inline-block;
  transition: transform var(--cx-d-fast) var(--cx-spring);
}

/* 角标：钉在前卡左上角，压出 10px 形成“贴上去”的层次 */
.cx-visual__chip {
  position: absolute;
  left: 18px;
  top: 2px;
  z-index: 5;
  display: flex;
  align-items: baseline;
  gap: 6px;
  padding: 7px 12px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface);
  border: 1px solid var(--cx-line);
  box-shadow: var(--cx-shadow);
  font-size: 11.5px;
  color: var(--cx-ink-3);
  transition:
    transform var(--cx-d-fast) var(--cx-spring),
    border-color var(--cx-d-micro) var(--cx-ease);
}
.cx-visual__chipV {
  font-size: 13px;
  color: var(--cx-mint);
}

@media (max-width: 1100px) {
  .cx-visual {
    max-width: 520px;
    min-height: 400px;
  }
  .cx-visual__stack {
    height: 380px;
  }
  .cx-doc {
    width: 280px;
  }
  .cx-visual__hit {
    width: 280px;
  }
}
@media (max-width: 700px) {
  .cx-visual {
    display: none;
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-visual__blob,
  .cx-doc {
    animation: none;
    transition-duration: 1ms;
  }
  .cx-doc {
    opacity: 1;
  }
  .cx-visual:has(.cx-visual__hit:hover) .cx-doc--front,
  .cx-visual:has(.cx-visual__hit:active) .cx-doc--front {
    transform: translate3d(0, 24px, 0) rotate(-1deg);
  }
  .cx-visual__hit {
    opacity: 1;
    transform: none;
  }
}
</style>
