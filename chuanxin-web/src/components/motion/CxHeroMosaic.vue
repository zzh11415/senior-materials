<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import type { CourseVO, MaterialVO, PostVO } from "@/types/api";
import { TYPE_META, typeStyle } from "@/utils/format";
import CxIcon from "@/components/ui/CxIcon.vue";

/**
 * 首屏「产品即视觉」拼贴：主视觉不是插画，而是把站内真实组件拆成卡片铺成画面。
 * 参考 5 张设计稿的共同范式 —— 近黑画布、明度分层、1px 描边、彩色只给数据与状态、
 * 卡片垂直错落而非整齐网格、唯一高对比亮块是转化入口。
 */
const props = defineProps<{
  docs: MaterialVO[];
  posts: PostVO[];
  courses: CourseVO[];
  total: number;
}>();

/* ---------- ① 下载榜 ---------- */
const rank = computed(() =>
  [...props.docs]
    .sort((a, b) => b.downloadCount - a.downloadCount)
    .slice(0, 3)
    .map((m, i) => ({
      ord: ["1st", "2nd", "3rd"][i],
      title: m.title,
      n: m.downloadCount,
    })),
);

/* ---------- ② 类型分布 ---------- */
const dist = computed(() => {
  const types = [1, 2, 3, 4, 5] as const;
  const rows = types.map((t) => ({
    type: t,
    label: TYPE_META[t].label,
    varName: TYPE_META[t].varName,
    count: props.docs.filter((d) => d.type === t).length,
  }));
  const sum = rows.reduce((s, r) => s + r.count, 0) || 1;
  return { rows: rows.filter((r) => r.count > 0), sum };
});

/* ---------- ③ 最近上传 ---------- */
const recent = computed(() =>
  props.docs.slice(0, 3).map((m) => ({
    title: m.title,
    course: m.courseName || "未归属课程",
    ext: (m.extendName || "").replace(/^\./, "").toUpperCase() || "FILE",
    varName: typeStyle(m.type).varName,
  })),
);

/* ---------- ④ 讨论区最热投票 ---------- */
const poll = computed(() => {
  const hot = [...props.posts]
    .sort((a, b) => b.commentCount - a.commentCount)
    .slice(0, 3)
    .map((p) => ({ label: p.title, n: p.commentCount }));
  const sum = hot.reduce((s, h) => s + h.n, 0) || 1;
  const max = Math.max(...hot.map((h) => h.n), 1);
  return {
    question: hot.length ? "最近在争什么？" : "讨论区还没开张",
    options: hot.map((h) => ({
      ...h,
      pct: Math.round((h.n / sum) * 100),
      picked: h.n === max,
    })),
  };
});

/* ---------- ⑤ 课程墙 ---------- */
const wall = computed(() => {
  // 不预先 slice 名字：长名交给 CSS 省略号，避免「数据结构与…」这种断在语义中间的字串
  const cells = props.courses
    .slice(0, 4)
    .map((c) => ({ name: c.courseName, full: c.courseName }));
  return { cells, more: Math.max(0, props.courses.length - cells.length) };
});

/* ---------- ⑥ 学长档案 ---------- */
const person = computed(() => {
  const byUser = new Map<
    string,
    { uploads: number; downloads: number; thanks: number }
  >();
  for (const m of props.docs) {
    const k = m.uploaderName || "匿名学长";
    const cur = byUser.get(k) ?? { uploads: 0, downloads: 0, thanks: 0 };
    cur.uploads += 1;
    cur.downloads += m.downloadCount;
    cur.thanks += m.thanksCount;
    byUser.set(k, cur);
  }
  const best = [...byUser.entries()].sort(
    (a, b) => b[1].downloads - a[1].downloads,
  )[0];
  const name = best?.[0] ?? "学长";
  return {
    name,
    initial: name.slice(0, 1),
    major: "计算机科学与技术",
    uploads: best?.[1].uploads ?? 0,
    downloads: best?.[1].downloads ?? 0,
    thanks: best?.[1].thanks ?? 0,
  };
});

/* ---------- ⑦ 传薪旅程 ---------- */
const journey = [
  { label: "上传", note: "毕设前把它丢进来" },
  { label: "归档", note: "按课程与学期落位" },
  { label: "被下载", note: "学弟学妹找到它" },
  { label: "被感谢", note: '一句"救了我"' },
];
const journeyAt = ref(1);
let jTimer = 0;

/* ---------- ⑧ 考试周倒计时 ---------- */
function nextExamIso() {
  const now = new Date();
  const y = now.getFullYear();
  for (const m of [0, 6]) {
    const t = new Date(y, m, m === 0 ? 8 : 6);
    if (t.getTime() > now.getTime()) return t;
  }
  return new Date(y + 1, 0, 8);
}
const examTarget = nextExamIso();
const exam = ref({ d: 0, h: 0, m: 0, s: 0 });
function tickExam() {
  const ms = Math.max(0, examTarget.getTime() - Date.now());
  exam.value = {
    d: Math.floor(ms / 86400000),
    h: Math.floor(ms / 3600000) % 24,
    m: Math.floor(ms / 60000) % 60,
    s: Math.floor(ms / 1000) % 60,
  };
}
let eTimer = 0;

onMounted(() => {
  tickExam();
  eTimer = window.setInterval(tickExam, 1000);
  jTimer = window.setInterval(
    () => (journeyAt.value = (journeyAt.value + 1) % journey.length),
    2400,
  );
});
onBeforeUnmount(() => {
  window.clearInterval(eTimer);
  window.clearInterval(jTimer);
});
</script>

<template>
  <div class="cx-mos" aria-hidden="true">
    <!-- 第 1 列 -->
    <div class="cx-mos__col">
      <article class="cx-mc cx-mc--rank">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Ranking</span>
          <span class="cx-mc__pill">全库</span>
        </header>
        <ol class="cx-mc__list">
          <li v-for="r in rank" :key="r.ord" class="cx-mc__rk">
            <b class="cx-mc__ord cx-nums">{{ r.ord }}</b>
            <span class="cx-mc__rt">{{ r.title }}</span>
            <span class="cx-mc__rv cx-nums">{{ r.n }}</span>
          </li>
        </ol>
      </article>

      <article class="cx-mc cx-mc--link">
        <span class="cx-mc__fav"><CxIcon name="upload" :size="15" /></span>
        <span class="cx-mc__ltext">
          <b>上传一份</b>
          <em>单文件 200MB 以内</em>
        </span>
        <span class="cx-mc__arrow">→</span>
      </article>
    </div>

    <!-- 第 2 列（下移） -->
    <div class="cx-mos__col is-drop1">
      <article class="cx-mc cx-mc--stats">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Stats</span>
          <span class="cx-mc__pill">Last 28 days</span>
        </header>
        <h3 class="cx-mc__h">类型分布</h3>
        <div class="cx-mc__seg">
          <i
            v-for="r in dist.rows"
            :key="r.type"
            :style="{ flex: r.count, background: `var(${r.varName})` }"
          />
        </div>
        <ul class="cx-mc__legend">
          <li v-for="r in dist.rows" :key="r.type">
            <span
              class="cx-mc__sw"
              :style="{ background: `var(${r.varName})` }"
            />
            <span class="cx-mc__ln">{{ r.label }}</span>
            <span class="cx-mc__lv cx-nums">{{ r.count }}</span>
          </li>
        </ul>
      </article>

      <article class="cx-mc cx-mc--recent">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Recent</span>
        </header>
        <ul class="cx-mc__files">
          <li v-for="f in recent" :key="f.title" class="cx-mc__file">
            <span
              class="cx-mc__ext cx-mono"
              :style="{
                color: `var(${f.varName})`,
                borderColor: `var(${f.varName})`,
              }"
              >{{ f.ext }}</span
            >
            <span class="cx-mc__fbody">
              <b>{{ f.title }}</b>
              <em>{{ f.course }}</em>
            </span>
          </li>
        </ul>
      </article>
    </div>

    <!-- 第 3 列（下移两档） -->
    <div class="cx-mos__col is-drop2">
      <article class="cx-mc cx-mc--poll">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Poll</span>
          <span class="cx-mc__pill">讨论区</span>
        </header>
        <h3 class="cx-mc__h">{{ poll.question }}</h3>
        <ul class="cx-mc__opts">
          <li
            v-for="o in poll.options"
            :key="o.label"
            class="cx-mc__opt"
            :class="{ 'is-picked': o.picked }"
          >
            <span class="cx-mc__ot">{{ o.label }}</span>
            <span class="cx-mc__op cx-nums">{{ o.pct }}%</span>
            <span v-if="o.picked" class="cx-mc__check">✓</span>
          </li>
        </ul>
      </article>

      <article class="cx-mc cx-mc--time">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Roll</span>
        </header>
        <h3 class="cx-mc__h">距离考试周</h3>
        <div class="cx-mc__cd cx-nums">
          <span>{{ String(exam.d).padStart(2, "0") }}<i>天</i></span>
          <span>{{ String(exam.h).padStart(2, "0") }}<i>时</i></span>
          <span>{{ String(exam.m).padStart(2, "0") }}<i>分</i></span>
          <span>{{ String(exam.s).padStart(2, "0") }}<i>秒</i></span>
        </div>
      </article>
    </div>

    <!-- 第 4 列 -->
    <div class="cx-mos__col">
      <article class="cx-mc cx-mc--stack">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Stack</span>
        </header>
        <h3 class="cx-mc__h">课程</h3>
        <div class="cx-mc__grid">
          <span
            v-for="c in wall.cells"
            :key="c.full"
            class="cx-mc__cell"
            :title="c.full"
            >{{ c.name }}</span
          >
          <span v-if="wall.more" class="cx-mc__cell is-more"
            >+{{ wall.more }}</span
          >
        </div>
      </article>

      <article class="cx-mc cx-mc--person">
        <div class="cx-mc__avatar">{{ person.initial }}</div>
        <b class="cx-mc__pname">{{ person.name }}</b>
        <em class="cx-mc__pmeta">{{ person.major }}</em>
        <div class="cx-mc__cols">
          <div>
            <i>上传</i><b class="cx-nums">{{ person.uploads }}</b>
          </div>
          <div>
            <i>被下载</i><b class="cx-nums">{{ person.downloads }}</b>
          </div>
          <div>
            <i>被感谢</i><b class="cx-nums">{{ person.thanks }}</b>
          </div>
        </div>
      </article>
    </div>

    <!-- 第 5 列（下移一档） -->
    <div class="cx-mos__col is-drop1">
      <article class="cx-mc cx-mc--timeline">
        <header class="cx-mc__hd">
          <span class="cx-mc__tag"><i class="cx-mc__star">✦</i>Timeline</span>
        </header>
        <h3 class="cx-mc__h">一份资料的旅程</h3>
        <ol class="cx-mc__tl">
          <li
            v-for="(j, i) in journey"
            :key="j.label"
            :class="{ 'is-now': i === journeyAt }"
          >
            <span class="cx-mc__dot" />
            <span class="cx-mc__tlabel">{{ j.label }}</span>
            <span class="cx-mc__tnote">{{ j.note }}</span>
          </li>
        </ol>
      </article>
    </div>
  </div>
</template>

<style scoped>
/* ====== 画布 ====== */
.cx-mos {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 18px 16px;
  align-items: start;
}
.cx-mos__col {
  display: flex;
  flex-direction: column;
  gap: 18px;
  min-width: 0;
}
/* 错落：第 2/4 列下移一档，第 3 列下移两档 —— 打破整齐网格的记忆点 */
.is-drop1 {
  transform: translateY(38px);
}
.is-drop2 {
  transform: translateY(76px);
}

/* ====== 卡片通用 ====== */
.cx-mc {
  position: relative;
  padding: 16px 16px 14px;
  border-radius: 14px;
  border: 1px solid rgba(255, 255, 255, 0.07);
  background: #161616;
  color: #f5f5f5;
  box-shadow: none;
  animation: cx-mos-in 0.62s cubic-bezier(0.22, 1, 0.36, 1) both;
  transition:
    border-color var(--cx-d-fast) var(--cx-ease-out),
    background var(--cx-d-fast) var(--cx-ease-out);
}
.cx-mos__col:nth-child(1) .cx-mc:nth-child(1) {
  animation-delay: 0.06s;
}
.cx-mos__col:nth-child(1) .cx-mc:nth-child(2) {
  animation-delay: 0.14s;
}
.cx-mos__col:nth-child(2) .cx-mc:nth-child(1) {
  animation-delay: 0.1s;
}
.cx-mos__col:nth-child(2) .cx-mc:nth-child(2) {
  animation-delay: 0.2s;
}
.cx-mos__col:nth-child(3) .cx-mc:nth-child(1) {
  animation-delay: 0.16s;
}
.cx-mos__col:nth-child(3) .cx-mc:nth-child(2) {
  animation-delay: 0.26s;
}
.cx-mos__col:nth-child(4) .cx-mc:nth-child(1) {
  animation-delay: 0.08s;
}
.cx-mos__col:nth-child(4) .cx-mc:nth-child(2) {
  animation-delay: 0.18s;
}
.cx-mos__col:nth-child(5) .cx-mc:nth-child(1) {
  animation-delay: 0.12s;
}
@keyframes cx-mos-in {
  from {
    opacity: 0;
    transform: translateY(16px) scale(0.985);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
@media (hover: hover) and (pointer: fine) {
  .cx-mc:hover {
    border-color: rgba(255, 255, 255, 0.16);
    background: #1c1c1c;
  }
}

/* 头部：左上分类标签 + 右上胶囊 */
.cx-mc__hd {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 10px;
}
.cx-mc__tag {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #a78bfa;
}
.cx-mc__star {
  font-style: normal;
  font-size: 9px;
}
.cx-mc__pill {
  padding: 3px 8px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.09);
  background: rgba(255, 255, 255, 0.04);
  font-size: 10px;
  color: #8a8a8a;
  white-space: nowrap;
}
.cx-mc__h {
  margin: 0 0 10px;
  font-size: 17px;
  font-weight: 600;
  letter-spacing: -0.01em;
  color: #fff;
}

/* ====== ① 下载榜 ====== */
.cx-mc__list {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
}
.cx-mc__rk {
  display: grid;
  grid-template-columns: 30px 1fr auto;
  align-items: center;
  gap: 8px;
  padding: 7px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.cx-mc__rk:last-child {
  border-bottom: 0;
}
.cx-mc__ord {
  font-size: 15px;
  font-weight: 700;
  color: #fff;
}
.cx-mc__rt {
  font-size: 11px;
  color: #b4b4b8;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-mc__rv {
  font-size: 11px;
  font-weight: 600;
  font-variant-numeric: tabular-nums;
  color: #f5f5f5;
}

/* ====== ② 类型分布 ====== */
.cx-mc__seg {
  display: flex;
  gap: 2px;
  height: 5px;
  margin-bottom: 10px;
  border-radius: 999px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.05);
}
.cx-mc__seg i {
  display: block;
  height: 100%;
  animation: cx-seg 0.9s var(--cx-ease-out) both;
}
.cx-mc__seg i:nth-child(1) {
  animation-delay: 0.5s;
}
.cx-mc__seg i:nth-child(2) {
  animation-delay: 0.6s;
}
.cx-mc__seg i:nth-child(3) {
  animation-delay: 0.7s;
}
.cx-mc__seg i:nth-child(4) {
  animation-delay: 0.8s;
}
.cx-mc__seg i:nth-child(5) {
  animation-delay: 0.9s;
}
@keyframes cx-seg {
  from {
    transform: scaleX(0);
    transform-origin: left;
  }
  to {
    transform: scaleX(1);
    transform-origin: left;
  }
}
.cx-mc__legend {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.cx-mc__legend li {
  display: grid;
  grid-template-columns: 8px 1fr auto;
  align-items: center;
  gap: 7px;
  font-size: 11px;
}
.cx-mc__sw {
  width: 8px;
  height: 8px;
  border-radius: 2px;
}
.cx-mc__ln {
  color: #8a8a8a;
}
.cx-mc__lv {
  font-variant-numeric: tabular-nums;
  color: #f5f5f5;
  font-weight: 600;
}

/* ====== ③ 最近上传 ====== */
.cx-mc__files {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 9px;
}
.cx-mc__file {
  display: grid;
  grid-template-columns: 34px 1fr;
  align-items: center;
  gap: 9px;
}
.cx-mc__ext {
  display: grid;
  place-items: center;
  height: 30px;
  border-radius: 7px;
  border: 1px solid;
  background: rgba(255, 255, 255, 0.04);
  font-size: 9px;
  font-weight: 700;
  letter-spacing: 0.02em;
}
.cx-mc__fbody {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.cx-mc__fbody b {
  font-size: 11px;
  font-weight: 600;
  color: #f5f5f5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-mc__fbody em {
  font-style: normal;
  font-size: 10px;
  color: #8a8a90;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ====== ④ 投票 ====== */
.cx-mc__opts {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.cx-mc__opt {
  position: relative;
  display: grid;
  grid-template-columns: 1fr auto auto;
  align-items: center;
  gap: 8px;
  padding: 7px 9px;
  border-radius: 8px;
  border: 1px solid transparent;
  font-size: 11px;
  color: #b4b4b8;
  overflow: hidden;
}
.cx-mc__opt.is-picked {
  background: rgba(167, 139, 250, 0.12);
  border-color: rgba(167, 139, 250, 0.3);
  color: #fff;
}
.cx-mc__ot {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-mc__op {
  font-variant-numeric: tabular-nums;
  font-weight: 600;
  color: #f5f5f5;
}
.cx-mc__check {
  font-size: 12px;
  color: #fff;
  animation: cx-pop 0.4s var(--cx-spring) both;
  animation-delay: 0.9s;
}
@keyframes cx-pop {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

/* ====== ⑤ 课程墙 ====== */
.cx-mc__grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 6px;
}
.cx-mc__cell {
  display: grid;
  place-items: center;
  height: 44px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.05);
  font-size: 11px;
  color: #b4b4b8;
  /* 长课程名横向裁切，不撑开格子 */
  max-width: 100%;
  padding-inline: 6px;
  box-sizing: border-box;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: background var(--cx-d-fast) var(--cx-ease-out);
}
.cx-mc__cell.is-more {
  background: rgba(0, 0, 0, 0.5);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #fff;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

/* ====== ⑥ 学长档案 ====== */
.cx-mc--person {
  display: flex;
  flex-direction: column;
  gap: 3px;
}
.cx-mc__avatar {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  margin-bottom: 6px;
  background: linear-gradient(145deg, #a78bfa, #6d5bd0);
  color: #fff;
  font-size: 16px;
  font-weight: 700;
}
.cx-mc__pname {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}
.cx-mc__pmeta {
  font-style: normal;
  font-size: 10px;
  color: #8a8a90;
}
.cx-mc__cols {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}
.cx-mc__cols div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.cx-mc__cols i {
  font-style: normal;
  font-size: 9px;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: #7a7a7f;
}
.cx-mc__cols b {
  font-size: 14px;
  font-weight: 400;
  font-variant-numeric: tabular-nums;
  color: #fff;
}

/* ====== ⑦ 时间线 ====== */
.cx-mc__tl {
  margin: 0;
  padding: 0 0 0 3px;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cx-mc__tl li {
  position: relative;
  display: grid;
  grid-template-columns: auto 1fr;
  align-items: baseline;
  gap: 8px;
  padding-left: 16px;
}
.cx-mc__tl li::before {
  content: "";
  position: absolute;
  left: 3px;
  top: 14px;
  bottom: -14px;
  width: 1px;
  background: rgba(255, 255, 255, 0.12);
}
.cx-mc__tl li:last-child::before {
  display: none;
}
.cx-mc__dot {
  position: absolute;
  left: 0;
  top: 5px;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #5e5e5e;
  transition: all var(--cx-d-settle) var(--cx-ease-out);
}
.is-now .cx-mc__dot {
  background: #fff;
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.14);
}
.is-now .cx-mc__tlabel {
  color: #fff;
}
.cx-mc__tlabel {
  font-size: 12px;
  font-weight: 600;
  color: #b4b4b8;
  transition: color var(--cx-d-settle) var(--cx-ease-out);
}
.cx-mc__tnote {
  grid-column: 2;
  font-size: 10px;
  color: #7a7a7f;
}

/* ====== ⑧ 倒计时 ====== */
.cx-mc__cd {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 5px;
}
.cx-mc__cd span {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  padding: 6px 2px;
  border-radius: 7px;
  background: rgba(255, 255, 255, 0.05);
  font-size: 16px;
  font-weight: 400;
  line-height: 1.1;
  color: #fff;
}
.cx-mc__cd i {
  font-style: normal;
  font-size: 9px;
  color: #7a7a7f;
}

/* ====== 链接条 ====== */
.cx-mc--link {
  display: grid;
  grid-template-columns: 26px 1fr auto;
  align-items: center;
  gap: 9px;
  padding: 11px 13px;
}
.cx-mc__fav {
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  border-radius: 7px;
  background: rgba(255, 255, 255, 0.07);
  color: #f5f5f5;
}
.cx-mc__ltext {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}
.cx-mc__ltext b {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}
.cx-mc__ltext em {
  font-style: normal;
  font-size: 10px;
  color: #8a8a90;
}
.cx-mc__arrow {
  font-size: 13px;
  color: #8a8a8a;
}

/* ====== 降级 ====== */
@media (prefers-reduced-motion: reduce) {
  .cx-mc,
  .cx-mc__seg i,
  .cx-mc__check {
    animation: none;
  }
  .is-drop1,
  .is-drop2 {
    transform: none;
  }
}

/* ====== 窄屏：收成 2 列，错落归零 ====== */
@media (max-width: 900px) {
  .cx-mos {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .is-drop1,
  .is-drop2 {
    transform: none;
  }
}
@media (max-width: 560px) {
  .cx-mos {
    grid-template-columns: 1fr;
  }
}
</style>
