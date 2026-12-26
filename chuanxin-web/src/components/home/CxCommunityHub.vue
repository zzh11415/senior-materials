<script setup lang="ts">
import { computed } from "vue";
import { RouterLink } from "vue-router";
import type { MaterialType, MaterialVO, PostVO } from "@/types/api";
import { TYPE_META, formatRelative, typeIcon, typeStyle } from "@/utils/format";
import CxIcon from "@/components/ui/CxIcon.vue";

/**
 * 「资料中心」精简版：五个分类行 + 右栏最新讨论/最新资料。
 * 数据全部来自真实接口；分类行直接跳资料库。
 */
const props = withDefaults(
  defineProps<{
    docs: MaterialVO[];
    total: number;
    counts: Record<number, number>;
    posts: PostVO[];
    postTotal: number;
    courses: number;
  }>(),
  {
    docs: () => [],
    posts: () => [],
    counts: () => ({}),
    total: 0,
    postTotal: 0,
    courses: 0,
  },
);

const TYPES: MaterialType[] = [1, 2, 3, 4, 5];
const TYPE_BLURB: Record<MaterialType, string> = {
  1: "课堂笔记、复习提纲、考前整理的考点",
  2: "历年真题，带答案与解析",
  3: "老师发的课件与讲义",
  4: "备考、选课、保研与实习的经验长文",
  5: "以上四类之外的资料（模板、工具、书单等）",
};

function countOf(t: MaterialType): number {
  return props.counts[t] ?? props.docs.filter((d) => d.type === t).length;
}

const latestPosts = computed(() => props.posts.slice(0, 3));
const latestDocs = computed(() => props.docs.slice(0, 3));
</script>

<template>
  <section id="hub" class="cx-hub-sec" aria-labelledby="cx-hub-title">
    <div class="cx-hub-wrap">
      <header class="cx-hub-head">
        <div>
          <p class="cx-hub-eyebrow">02 · 资料中心</p>
          <h2 id="cx-hub-title" class="cx-hub-title">
            按分类查资料，最新上传和讨论都在这。
          </h2>
        </div>
        <p class="cx-hub-note">
          分类数量来自资料库实时统计；点任意一行可直接进入资料库查看。
        </p>
      </header>

      <div class="cx-hub">
        <div class="cx-hub__main">
          <!-- 主体：分类列表 + 右栏 -->
          <div class="cx-hub__content">
            <div class="cx-hub__forums">
              <div class="cx-hub__panel-hd">
                <h3>资料分类</h3>
                <span>共 {{ total }} 份</span>
              </div>

              <ul class="cx-hub__forums-list">
                <li v-for="t in TYPES" :key="t" class="cx-hub__forum">
                  <RouterLink
                    class="cx-hub__forum-head"
                    :to="{ name: 'materials', query: { type: t } }"
                  >
                    <span class="cx-hub__forum-ico" :style="typeStyle(t)">
                      <CxIcon :name="typeIcon(t)" :size="17" :stroke="1.9" />
                    </span>
                    <span class="cx-hub__forum-main">
                      <b>{{ TYPE_META[t].label }}</b>
                      <em>{{ TYPE_BLURB[t] }}</em>
                    </span>
                    <span class="cx-hub__forum-meta">
                      <b class="cx-nums">{{ countOf(t) }}</b>
                    </span>
                  </RouterLink>
                </li>
              </ul>
            </div>

            <aside class="cx-hub__side">
              <section class="cx-hub__box">
                <header class="cx-hub__box-hd">
                  <h3>最新讨论</h3>
                  <RouterLink :to="{ name: 'discussions' }">
                    全部 {{ postTotal }} →
                  </RouterLink>
                </header>
                <ul class="cx-hub__threads">
                  <li v-for="p in latestPosts" :key="p.id">
                    <RouterLink
                      class="cx-hub__thread"
                      :to="{ name: 'post-detail', params: { id: p.id } }"
                    >
                      <b>{{ p.title }}</b>
                      <em>
                        {{ p.username }} · {{ p.commentCount }} 条回复 ·
                        {{ formatRelative(p.createdAt) }}
                      </em>
                    </RouterLink>
                  </li>
                </ul>
                <p v-if="!latestPosts.length" class="cx-hub__empty">
                  讨论区还空着，去发第一帖。
                </p>
              </section>

              <section class="cx-hub__box">
                <header class="cx-hub__box-hd">
                  <h3>最新资料</h3>
                  <RouterLink :to="{ name: 'materials' }">
                    全部 {{ total }} →
                  </RouterLink>
                </header>
                <ul class="cx-hub__fresh">
                  <li v-for="m in latestDocs" :key="m.id">
                    <RouterLink
                      class="cx-hub__fresh-item"
                      :to="{ name: 'material-detail', params: { id: m.id } }"
                    >
                      <span
                        class="cx-hub__fresh-ico"
                        :style="typeStyle(m.type)"
                      >
                        <CxIcon
                          :name="typeIcon(m.type)"
                          :size="13"
                          :stroke="2"
                        />
                      </span>
                      <span class="cx-hub__fresh-body">
                        <b>{{ m.title }}</b>
                        <em>
                          {{ m.uploaderName || "热心学长" }} ·
                          {{ m.downloadCount }} 次下载
                        </em>
                      </span>
                    </RouterLink>
                  </li>
                </ul>
                <p v-if="!latestDocs.length" class="cx-hub__empty">
                  还没有资料。
                </p>
              </section>
            </aside>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.cx-hub-sec {
  position: relative;
  padding: var(--cx-s-9) 0;
  background: radial-gradient(
    40% 20% at 88% 15%,
    var(--cx-home-blue-soft) 0%,
    transparent 72%
  );
  color: var(--cx-night-ink);
}

.cx-hub-wrap {
  width: 100%;
  max-width: 1240px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
}

/* ---------- 区块抬头 ---------- */
.cx-hub-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--cx-s-7);
  margin-bottom: var(--cx-s-6);
}
.cx-hub-eyebrow {
  margin: 0;
  font-size: 15.4px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--cx-home-blue);
}
.cx-hub-title {
  margin: 12px 0 0;
  font-family: var(--cx-font-serif);
  font-size: clamp(37.8px, 4.34vw, 58.8px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.22;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-hub-note {
  flex: 0 1 340px;
  margin: 0 0 4px;
  font-size: 18.2px;
  line-height: 1.7;
  color: var(--cx-night-ink-3);
}

/* ---------- 外框：无边框、透明底 ---------- */
.cx-hub {
  display: block;
}

/* 顶栏 */
/* ---------- 横幅 ---------- */
/* ---------- 主体两栏 ---------- */
.cx-hub__content {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 284px;
  gap: 14px;
  align-items: start;
}

.cx-hub__forums {
  min-width: 0;
  padding: 4px 0 8px;
}
.cx-hub__panel-hd {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 10px;
}
.cx-hub__panel-hd h3 {
  font-size: 18.9px;
  font-weight: var(--cx-fw-strong);
  letter-spacing: 0;
  color: var(--cx-night-ink);
}
.cx-hub__panel-hd span {
  font-size: 15.4px;
  color: var(--cx-night-ink-3);
  white-space: nowrap;
}

.cx-hub__forum {
  border-bottom: 1px solid var(--cx-hub-line);
}
.cx-hub__forum:last-child {
  border-bottom: 0;
}
.cx-hub__forum-head {
  display: grid;
  grid-template-columns: 38px minmax(0, 1fr) auto;
  align-items: center;
  gap: 12px;
  padding: 12px 6px;
  text-align: left;
  color: inherit;
  transition: opacity var(--cx-d-fast) var(--cx-ease);
}
.cx-hub__forum-head:hover {
  opacity: 0.85;
}
.cx-hub__forum-ico {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: var(--cx-type-bg);
  color: var(--cx-type);
}
.cx-hub__forum-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.cx-hub__forum-main b {
  font-size: 18.2px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.4;
  color: var(--cx-night-ink);
}
.cx-hub__forum-main em {
  font-style: normal;
  font-size: 16.1px;
  line-height: 1.45;
  color: var(--cx-night-ink-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-hub__forum-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 1px;
  white-space: nowrap;
}
.cx-hub__forum-meta b {
  font-size: 21px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.2;
  color: var(--cx-night-ink);
}
.cx-hub__forum-meta em {
  font-style: normal;
  font-size: 14.7px;
  color: var(--cx-night-ink-3);
}
.cx-hub__forum-latest {
  min-width: 74px;
  text-align: right;
  font-size: 15.4px;
  color: var(--cx-night-ink-3);
  white-space: nowrap;
}
.cx-hub__forum-chev {
  color: var(--cx-night-ink-3);
  transition: transform var(--cx-d-base) var(--cx-spring);
}
.cx-hub__forum.is-open .cx-hub__forum-chev {
  transform: rotate(180deg);
}

.cx-hub__empty {
  margin: 0;
  padding: 8px 2px;
  font-size: 16.8px;
  line-height: 1.6;
  color: var(--cx-night-ink-3);
}

/* ---------- 右栏 ---------- */
.cx-hub__side {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}
.cx-hub__box {
  padding: 4px 0 10px;
}
.cx-hub__box-hd {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}
.cx-hub__box-hd h3 {
  font-size: 18.2px;
  font-weight: var(--cx-fw-strong);
  letter-spacing: 0;
  color: var(--cx-night-ink);
}
.cx-hub__box-hd a {
  font-size: 15.4px;
  color: var(--cx-home-blue);
  white-space: nowrap;
  transition: color var(--cx-d-fast) var(--cx-ease);
}
.cx-hub__box-hd a:hover {
  color: var(--cx-night-ink);
}

.cx-hub__threads li + li,
.cx-hub__fresh li + li {
  border-top: 1px solid var(--cx-hub-line);
}
.cx-hub__thread {
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 8px 2px;
}
.cx-hub__thread b {
  font-size: 17.5px;
  font-weight: 500;
  line-height: 1.45;
  color: var(--cx-night-ink-2);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  transition: color var(--cx-d-fast) var(--cx-ease);
}
.cx-hub__thread:hover b {
  color: var(--cx-night-ink);
}
.cx-hub__thread em {
  font-style: normal;
  font-size: 14.7px;
  line-height: 1.4;
  color: var(--cx-night-ink-3);
}

.cx-hub__fresh-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 2px;
}
.cx-hub__fresh-ico {
  flex: none;
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  border-radius: 8px;
  background: var(--cx-type-bg);
  border: 1px solid var(--cx-type-line);
  color: var(--cx-type);
}
.cx-hub__fresh-body {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}
.cx-hub__fresh-body b {
  font-size: 16.8px;
  font-weight: 500;
  line-height: 1.45;
  color: var(--cx-night-ink-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--cx-d-fast) var(--cx-ease);
}
.cx-hub__fresh-item:hover .cx-hub__fresh-body b {
  color: var(--cx-night-ink);
}
.cx-hub__fresh-body em {
  font-style: normal;
  font-size: 14.7px;
  line-height: 1.4;
  color: var(--cx-night-ink-3);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1100px) {
  .cx-hub__content {
    grid-template-columns: minmax(0, 1fr);
  }
  .cx-hub__side {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    align-items: start;
  }
}

@media (max-width: 960px) {
  .cx-hub-head {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--cx-s-3);
  }
  .cx-hub-note {
    flex: none;
    max-width: 520px;
  }
  .cx-hub__side {
    grid-template-columns: minmax(0, 1fr);
  }
}

@media (max-width: 760px) {
  .cx-hub-sec {
    padding: var(--cx-s-8) 0;
  }
  .cx-hub-wrap {
    padding-inline: var(--cx-s-4);
  }
  .cx-hub__panel-hd span {
    display: none;
  }
  .cx-hub__forum-head {
    grid-template-columns: 34px minmax(0, 1fr) auto;
    gap: 10px;
    padding: 10px 4px;
  }
  .cx-hub__forum-ico {
    width: 34px;
    height: 34px;
    border-radius: 10px;
  }
}

@media (max-width: 420px) {
  .cx-hub__forum-main em {
    white-space: normal;
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-hub__forum-head,
  .cx-hub__thread b,
  .cx-hub__fresh-body b {
    transition: none;
  }
}
</style>
