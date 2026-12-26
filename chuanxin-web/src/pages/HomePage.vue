<script setup lang="ts">
import { onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import { fetchMaterials, fetchHotMaterials } from "@/api/materials";
import { fetchCourses } from "@/api/courses";
import { fetchDiscussions } from "@/api/discussions";
import type { CourseVO, MaterialVO, MaterialType, PostVO } from "@/types/api";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxIndexRail from "@/components/motion/CxIndexRail.vue";
import CxPaperBackdrop from "@/components/motion/CxPaperBackdrop.vue";
import { vMagnet } from "@/directives/cursorFx";
import CxEditorialCase from "@/components/home/CxEditorialCase.vue";
import CxCommunityHub from "@/components/home/CxCommunityHub.vue";
import CxHotBoard from "@/components/home/CxHotBoard.vue";
import CxUploadSection from "@/components/home/CxUploadSection.vue";

/* ============================================================
   首页：一整块深色「夜航」画布
   - 主文案保持不变：「把学长手里的资料，传到下一个人手上。」
   - 五段：编辑感故事（开篇）→ 首屏主标语 → 资料中心 → 上传区 → 结尾 CTA
   - 所有数字、卡片、列表都来自接口；不放装饰卡 / 假投票 / 假时间线
   ============================================================ */

const docs = ref<MaterialVO[]>([]);
const courses = ref<CourseVO[]>([]);
const posts = ref<PostVO[]>([]);
const total = ref(0);
const postTotal = ref(0);
const counts = ref<Record<number, number>>({});
const hotList = ref<MaterialVO[]>([]);
const hotLoading = ref(true);

const TYPES: MaterialType[] = [1, 2, 3, 4, 5];

const rail = [
  { id: "story", num: "01", label: "故事" },
  { id: "hub", num: "02", label: "资料中心" },
  { id: "upload", num: "03", label: "上传" },
];

onMounted(async () => {
  const [m, c, d] = await Promise.allSettled([
    fetchMaterials({ page: 1, size: 50 }),
    fetchCourses(),
    fetchDiscussions({ page: 1, size: 3 }),
  ]);
  if (m.status === "fulfilled") {
    docs.value = m.value.list;
    total.value = m.value.total;
  }
  if (c.status === "fulfilled") courses.value = c.value;
  if (d.status === "fulfilled") {
    posts.value = d.value.list;
    postTotal.value = d.value.total;
  }

  // 创新功能 C02：热门榜（失败静默，榜单空态即可，不打断首屏）
  try {
    hotList.value = await fetchHotMaterials(10);
  } catch {
    hotList.value = [];
  } finally {
    hotLoading.value = false;
  }

  // 每类各取一次，只为拿准确 total —— 分类行、投票与占比卡上的数字都是真的
  const cs = await Promise.allSettled(
    TYPES.map((t) => fetchMaterials({ page: 1, size: 1, type: t })),
  );
  const next: Record<number, number> = {};
  TYPES.forEach((t, i) => {
    const r = cs[i];
    next[t] =
      r.status === "fulfilled"
        ? r.value.total
        : docs.value.filter((x) => x.type === t).length;
  });
  counts.value = next;
});
</script>

<template>
  <div class="cx-home">
    <!-- 纸纹掠光：固定底层，铺在夜航底与各段之间 -->
    <CxPaperBackdrop />
    <CxIndexRail :items="rail" />

    <!-- ============ 01 开篇：编辑感故事（参考稿 4，置顶） ============ -->
    <CxEditorialCase />

    <!-- ============ 02 首屏（主标语 + 两个入口，只留真实数字） ============ -->
    <section id="top" class="cx-hero" aria-labelledby="cx-hero-title">
      <div class="cx-hero__glow" aria-hidden="true" />

      <div class="cx-hero__center">
        <h1 id="cx-hero-title" class="cx-hero__title">
          <span>把学长手里的资料，</span>
          <span>传到下一个人手上。</span>
        </h1>
        <p class="cx-hero__lead">
          课程笔记、历年真题、课件与经验，按课程归档。
        </p>
        <div class="cx-hero__cta">
          <RouterLink
            v-magnet
            class="cx-pill cx-pill--lg cx-pill--light"
            :to="{ name: 'materials' }"
          >
            浏览资料库
            <CxIcon name="arrow-right" :size="18" :stroke="2" />
          </RouterLink>
          <RouterLink
            v-magnet="0.24"
            class="cx-pill cx-pill--lg cx-pill--ghost"
            :to="{ name: 'upload' }"
          >
            <CxIcon name="upload" :size="17" :stroke="1.9" />
            上传一份资料
          </RouterLink>
        </div>
        <p class="cx-hero__facts">
          <span
            ><b class="cx-nums">{{ total }}</b> 份资料</span
          >
          <i aria-hidden="true" />
          <span
            ><b class="cx-nums">{{ courses.length }}</b> 门课程</span
          >
          <i aria-hidden="true" />
          <span
            ><b class="cx-nums">{{ postTotal }}</b> 条讨论</span
          >
        </p>
      </div>
    </section>

    <!-- ============ 03 资料中心仪表盘 ============ -->
    <CxCommunityHub
      :docs="docs"
      :total="total"
      :counts="counts"
      :posts="posts"
      :post-total="postTotal"
      :courses="courses.length"
    />

    <!-- ============ 03.5 热门榜（创新功能 C02） ============ -->
    <CxHotBoard :items="hotList" :loading="hotLoading" />

    <!-- ============ 04 上传区 ============ -->
    <CxUploadSection />

    <!-- ============ 结尾 CTA ============ -->
    <section class="cx-end" aria-labelledby="cx-end-title">
      <div class="cx-end__glow" aria-hidden="true" />
      <div class="cx-end__in">
        <h2 id="cx-end-title" class="cx-end__title">
          手上有多余的课件、笔记和真题？<br />传上来，下一届还用得上。
        </h2>
        <p class="cx-end__sub">
          资料库已有 {{ total }} 份资料、{{ courses.length }}
          门课程。上传后立即上架，管理员事后核对。
        </p>
        <div class="cx-end__cta">
          <RouterLink
            v-magnet
            class="cx-pill cx-pill--lg cx-pill--light"
            :to="{ name: 'register' }"
          >
            注册并开始上传
            <CxIcon name="arrow-right" :size="18" :stroke="2" />
          </RouterLink>
          <RouterLink
            v-magnet="0.24"
            class="cx-pill cx-pill--lg cx-pill--ghost"
            :to="{ name: 'materials' }"
          >
            先浏览资料库
          </RouterLink>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
/* ============================================================
   首页恒定的「夜航」画布：不跟随主题开关。
   在 .cx-home 上把全站语义令牌改写成深色值，
   子组件一律继续用 --cx-ink / --cx-surface / --cx-type 等，
   所以这里没有任何组件需要知道「现在是深色」。
   ============================================================ */
.cx-home {
  --cx-page: var(--cx-night-0);
  --cx-surface: var(--cx-night-2);
  --cx-surface-2: var(--cx-night-3);
  --cx-surface-3: var(--cx-night-4);
  --cx-ink: var(--cx-night-ink);
  --cx-ink-2: var(--cx-night-ink-2);
  --cx-ink-3: var(--cx-night-ink-3);
  --cx-line: var(--cx-night-line);
  --cx-line-2: var(--cx-night-line-2);
  --cx-line-3: var(--cx-night-line-3);
  --cx-glass: var(--cx-night-glass);
  --cx-accent: var(--cx-dark-accent);
  --cx-accent-2: var(--cx-dark-accent-2);
  --cx-accent-soft: var(--cx-dark-accent-soft);
  --cx-accent-ink: var(--cx-dark-accent-ink);
  --cx-accent-hover: var(--cx-dark-accent-hover);
  --cx-accent-pressed: var(--cx-dark-accent-pressed);
  --cx-mint: var(--cx-dark-mint);
  --cx-warn: var(--cx-dark-warn);
  --cx-danger: var(--cx-dark-danger);
  --cx-mint-ink: var(--cx-dark-mint-ink);
  --cx-mint-bg: var(--cx-dark-mint-bg);
  --cx-mint-line: var(--cx-dark-mint-line);
  --cx-danger-ink: var(--cx-dark-danger-ink);
  --cx-danger-bg: var(--cx-dark-danger-bg);
  --cx-danger-line: var(--cx-dark-danger-line);
  --cx-h-note: var(--cx-dark-h-note);
  --cx-h-exam: var(--cx-dark-h-exam);
  --cx-h-slide: var(--cx-dark-h-slide);
  --cx-h-exp: var(--cx-dark-h-exp);
  --cx-h-other: var(--cx-dark-h-other);
  --cx-on-solid: var(--cx-dark-on-solid);
  --cx-tint-note: var(--cx-dark-tint-note);
  --cx-tint-exam: var(--cx-dark-tint-exam);
  --cx-tint-slide: var(--cx-dark-tint-slide);
  --cx-tint-exp: var(--cx-dark-tint-exp);
  --cx-tint-other: var(--cx-dark-tint-other);
  --cx-tint-cool: var(--cx-dark-tint-cool);
  --cx-tint-warm: var(--cx-dark-tint-warm);
  --cx-tint-ink: var(--cx-dark-tint-ink);
  --cx-tint-ink-2: var(--cx-dark-tint-ink-2);
  --cx-hue-note: var(--cx-dark-hue-note);
  --cx-hue-exam: var(--cx-dark-hue-exam);
  --cx-hue-slide: var(--cx-dark-hue-slide);
  --cx-hue-exp: var(--cx-dark-hue-exp);
  --cx-hue-other: var(--cx-dark-hue-other);
  --cx-gutter: 20px;
  /* 首页恒为夜航深色：纸纹掠光切到深色一组（冷白纤维 + 月白掠光 + 暖光池），不随主题开关 */
  --cx-paper-sweep-soft: var(--cx-paper-sweep-soft-dark);
  --cx-paper-sweep-mid: var(--cx-paper-sweep-mid-dark);
  --cx-paper-sweep-cool: var(--cx-paper-sweep-cool-dark);
  --cx-paper-lamp-core: var(--cx-paper-lamp-core-dark);
  --cx-paper-lamp-mid: var(--cx-paper-lamp-mid-dark);
  /* 首页专属字体（见 src/styles/fonts.css + tokens.css）：
     正文 = 思源黑体 Noto Sans SC；标题 = 思源宋体 Noto Serif SC（各标题类单独声明）。
     首页的页头、页脚由 DefaultLayout 的 cx-header--home / cx-foot--home 同步；其他页面仍用系统字体栈。 */
  --cx-font: var(--cx-font-home);

  position: relative;
  /* 独立层叠上下文：纸纹掠光（z-index: 0）压在夜航底上、各段内容（z-index: 1）之下 */
  isolation: isolate;
  font-family: var(--cx-font);
  background: var(--cx-night-0);
  color: var(--cx-night-ink);
}
/* 各段不再各涂一层不透明夜底：夜底由 .cx-home 统一提供，让底下的纸纹与掠光透到每一段 */
.cx-home > .cx-case,
.cx-home > .cx-hero,
.cx-home > .cx-hub-sec,
.cx-home > .cx-up,
.cx-home > .cx-end {
  z-index: 1;
}

@media (min-width: 1680px) {
  .cx-home {
    --cx-gutter: 56px;
  }
}

/* 索引轨：只在 ≥1400px 的宽屏出现，避免压到 1240px 正文 */
@media (max-width: 1399px) {
  .cx-home .cx-rail {
    display: none;
  }
}

/* ---------- 通用胶囊按钮（首屏 / 结尾） ---------- */
.cx-pill {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: var(--cx-r-full);
  font-size: 18.9px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.2;
  white-space: nowrap;
  /* 磁吸位移（v-magnet 写入 --cx-mag-x / -y）；移出后按 --cx-spring 慢慢弹回 */
  transform: translate3d(var(--cx-mag-x, 0px), var(--cx-mag-y, 0px), 0);
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    border-color var(--cx-d-fast) var(--cx-ease),
    color var(--cx-d-fast) var(--cx-ease),
    transform 0.55s var(--cx-spring);
}
/* 指针在按钮上时跟随要跟手，过渡收短 */
.cx-pill.is-magnet {
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    border-color var(--cx-d-fast) var(--cx-ease),
    color var(--cx-d-fast) var(--cx-ease),
    transform 0.14s ease-out;
}
.cx-pill svg {
  transition: transform var(--cx-d-fast) var(--cx-spring);
}
.cx-pill:active {
  transform: translate3d(var(--cx-mag-x, 0px), var(--cx-mag-y, 0px), 0)
    scale(0.98);
}
.cx-pill--lg {
  padding: 15px 26px;
  font-size: 20.3px;
}
.cx-pill--light {
  background: var(--cx-night-ink);
  color: var(--cx-night-0);
  box-shadow: 0 14px 40px -18px var(--cx-home-violet-line);
}
/* 磁吸时按钮可能微微离开指针，:hover 与 .is-magnet 共用悬停态，避免边缘闪烁 */
.cx-pill--light:hover,
.cx-pill--light.is-magnet {
  background: var(--cx-home-paper);
}
.cx-pill--light:hover svg,
.cx-pill--light.is-magnet svg {
  transform: translateX(3px);
}
.cx-pill--ghost {
  border: 1px solid var(--cx-night-line-2);
  background: var(--cx-night-glass);
  -webkit-backdrop-filter: blur(10px);
  backdrop-filter: blur(10px);
  color: var(--cx-night-ink-2);
}
.cx-pill--ghost:hover,
.cx-pill--ghost.is-magnet {
  border-color: var(--cx-night-line-3);
  background: var(--cx-night-3);
  color: var(--cx-night-ink);
}

/* ---------- 01 首屏 ---------- */
.cx-hero {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: 72px 0 96px;
}
.cx-hero__glow {
  position: absolute;
  inset: 0;
  z-index: -1;
  background:
    radial-gradient(
      38% 42% at 50% 32%,
      var(--cx-home-violet-soft) 0%,
      transparent 72%
    ),
    radial-gradient(
      28% 28% at 78% 24%,
      var(--cx-home-blue-soft) 0%,
      transparent 72%
    ),
    radial-gradient(
      24% 28% at 20% 60%,
      var(--cx-home-teal-soft) 0%,
      transparent 74%
    );
  pointer-events: none;
}

.cx-hero__center {
  position: relative;
  z-index: 1;
  max-width: 660px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
  text-align: center;
}
.cx-hero__title {
  margin: 0;
  /* 首页标题：思源宋体；宋体笔画有粗细对比，字距不再收紧，行高略放开 */
  font-family: var(--cx-font-serif);
  font-size: clamp(50.4px, 5.95vw, 84px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.2;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-hero__title span {
  display: block;
}
.cx-hero__lead {
  margin: 20px auto 0;
  max-width: 34em;
  font-size: 21.7px;
  line-height: 1.75;
  color: var(--cx-night-ink-2);
}
.cx-hero__cta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 28px;
}
.cx-hero__facts {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin: 22px 0 0;
  font-size: 16.8px;
  line-height: 1.5;
  color: var(--cx-night-ink-3);
}
.cx-hero__facts b {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-night-ink-2);
}
.cx-hero__facts > i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--cx-night-line-3);
}

/* ---------- 结尾 CTA ---------- */
.cx-end {
  position: relative;
  overflow: hidden;
  padding: 124px 0 136px;
  text-align: center;
}
.cx-end::before {
  content: "";
  position: absolute;
  top: 0;
  left: 50%;
  width: min(1160px, calc(100% - 48px));
  height: 1px;
  transform: translateX(-50%);
  background: var(--cx-night-line);
}
.cx-end__glow {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(
      50% 26% at 50% 80%,
      var(--cx-home-violet-soft) 0%,
      transparent 72%
    ),
    radial-gradient(
      30% 20% at 50% 82%,
      var(--cx-home-blue-soft) 0%,
      transparent 72%
    );
  pointer-events: none;
}
.cx-end__in {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 1240px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
}
.cx-end__title {
  margin: 0;
  font-family: var(--cx-font-serif);
  font-size: clamp(44.8px, 6.44vw, 86.8px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.2;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-end__sub {
  margin: 18px auto 0;
  max-width: 34em;
  font-size: 20.3px;
  line-height: 1.7;
  color: var(--cx-night-ink-2);
}
.cx-end__cta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 30px;
}

/* ---------- 响应式 ---------- */
@media (max-width: 1119px) {
  .cx-hero {
    padding-bottom: 72px;
  }
}

@media (max-width: 760px) {
  .cx-hero__title {
    font-size: clamp(44.8px, 11.76vw, 67.2px);
  }
  .cx-end {
    padding: 92px 0 100px;
  }
  .cx-end__in {
    padding-inline: var(--cx-s-4);
  }
}

@media (max-width: 560px) {
  .cx-hero {
    padding: 40px 0 60px;
  }
  .cx-hero__center {
    padding-inline: var(--cx-s-4);
  }
  .cx-hero__lead {
    font-size: 20.3px;
    line-height: 1.7;
  }
  .cx-hero__cta {
    gap: 8px;
    margin-top: 24px;
  }
  .cx-pill--lg {
    padding: 13px 22px;
    font-size: 19.6px;
  }
  .cx-hero__facts {
    gap: 8px;
    font-size: 16.1px;
  }
  .cx-end__sub {
    font-size: 18.9px;
  }
}

@media (max-width: 380px) {
  .cx-pill--lg {
    padding: 12px 18px;
    font-size: 18.9px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-pill,
  .cx-pill.is-magnet,
  .cx-pill svg {
    transition: none;
  }
}
</style>
