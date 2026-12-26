<script setup lang="ts">
import { RouterLink } from "vue-router";
import type { MaterialVO } from "@/types/api";
import { TYPE_META, typeIcon, typeStyle } from "@/utils/format";
import CxIcon from "@/components/ui/CxIcon.vue";

/**
 * 创新功能 C02：热门资料榜。
 * 排序口径来自后端 GET /api/materials/hot：「下载数 + 2×感谢数」加权，
 * 只统计上架资料；感谢权重更高，鼓励真实互助而非单纯刷下载。
 * 独立组件，不改 MaterialCard / CxField / CxButton / CxIcon 的既有 API。
 */
withDefaults(
  defineProps<{
    items?: MaterialVO[];
    loading?: boolean;
  }>(),
  {
    items: () => [],
    loading: false,
  },
);

/** 榜内热度分与展示（与后端口径一致，仅用于展示徽标） */
function heatOf(m: MaterialVO): number {
  return m.downloadCount + 2 * m.thanksCount;
}
</script>

<template>
  <section id="hot" class="cx-hot-sec" aria-labelledby="cx-hot-title">
    <div class="cx-hot-wrap">
      <header class="cx-hot-head">
        <div>
          <p class="cx-hot-eyebrow">03 · 热门榜</p>
          <h2 id="cx-hot-title" class="cx-hot-title">
            大家都在传的资料，先看这一榜。
          </h2>
        </div>
        <p class="cx-hot-note">
          热度 = 下载数 + 2 × 感谢数。感谢比下载更重：下载可能只是顺手，
          一句「谢谢」说明这份资料真的帮到了人。榜上只有上架资料，实时更新。
        </p>
      </header>

      <p v-if="loading" class="cx-hot-empty">榜单加载中…</p>
      <p v-else-if="!items.length" class="cx-hot-empty">
        还没有上榜资料——上传并被人下载、感谢后，这里就会出现它。
      </p>

      <ol v-else class="cx-hot-list">
        <li
          v-for="(m, i) in items"
          :key="m.id"
          class="cx-hot-row"
          :class="{ 'cx-hot-row--top': i < 3 }"
        >
          <RouterLink
            class="cx-hot-link"
            :to="{ name: 'material-detail', params: { id: m.id } }"
          >
            <span class="cx-hot-rank" aria-hidden="true">
              <b>{{ i + 1 }}</b>
              <i v-if="i < 3" class="cx-hot-flame">
                <CxIcon name="flame" :size="12" :stroke="2" />
              </i>
            </span>

            <span class="cx-hot-main">
              <b class="cx-hot-title-row">{{ m.title }}</b>
              <em class="cx-hot-sub">
                {{ m.courseName || "未分类" }} ·
                {{ TYPE_META[m.type]?.label || m.typeName }} ·
                {{ m.uploaderName || "热心学长" }}
              </em>
            </span>

            <span class="cx-hot-meta">
              <span class="cx-hot-heat" :style="typeStyle(m.type)">
                <CxIcon :name="typeIcon(m.type)" :size="13" :stroke="2" />
                {{ heatOf(m) }}
              </span>
              <em class="cx-hot-nums">
                {{ m.downloadCount }} 下载 · {{ m.thanksCount }} 感谢
              </em>
            </span>
          </RouterLink>
        </li>
      </ol>
    </div>
  </section>
</template>

<style scoped>
.cx-hot-sec {
  position: relative;
  padding: var(--cx-s-9) 0;
  background: radial-gradient(
    38% 22% at 12% 10%,
    var(--cx-home-blue-soft) 0%,
    transparent 72%
  );
  color: var(--cx-night-ink);
}

.cx-hot-wrap {
  width: 100%;
  max-width: 1240px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
}

/* ---------- 区块抬头（与资料中心同一编辑感排版） ---------- */
.cx-hot-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--cx-s-7);
  margin-bottom: var(--cx-s-6);
}
.cx-hot-eyebrow {
  margin: 0;
  font-size: 15.4px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--cx-home-blue);
}
.cx-hot-title {
  margin: 12px 0 0;
  font-family: var(--cx-font-serif);
  font-size: clamp(37.8px, 4.34vw, 58.8px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.22;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-hot-note {
  flex: 0 1 340px;
  margin: 0 0 4px;
  font-size: 18.2px;
  line-height: 1.7;
  color: var(--cx-night-ink-3);
}

.cx-hot-empty {
  margin: 0;
  padding: var(--cx-s-5) 2px;
  font-size: 16.8px;
  line-height: 1.6;
  color: var(--cx-night-ink-3);
}

/* ---------- 榜单 ---------- */
.cx-hot-list {
  margin: 0;
  padding: 0;
  list-style: none;
  counter-reset: hot;
}

.cx-hot-row {
  border-bottom: 1px solid var(--cx-hub-line);
}
.cx-hot-row:last-child {
  border-bottom: 0;
}

.cx-hot-link {
  display: grid;
  grid-template-columns: 52px minmax(0, 1fr) auto;
  align-items: center;
  gap: 14px;
  padding: 13px 6px;
  color: inherit;
  transition: opacity var(--cx-d-fast) var(--cx-ease);
}
.cx-hot-link:hover {
  opacity: 0.85;
}

/* 名次：Top3 用实心印章感，其余朴素 */
.cx-hot-rank {
  position: relative;
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  border: 1px solid var(--cx-hub-line);
  color: var(--cx-night-ink-3);
}
.cx-hot-row--top .cx-hot-rank {
  border: 0;
  background: var(--cx-type);
  color: var(--cx-type-bg);
}
.cx-hot-rank b {
  font-size: 21px;
  font-weight: var(--cx-fw-strong);
  line-height: 1;
}
.cx-hot-flame {
  position: absolute;
  top: -6px;
  right: -6px;
  display: grid;
  place-items: center;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: var(--cx-type);
  color: var(--cx-type-bg);
}

.cx-hot-main {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.cx-hot-title-row {
  font-size: 18.2px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.4;
  color: var(--cx-night-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-hot-sub {
  font-style: normal;
  font-size: 16.1px;
  line-height: 1.45;
  color: var(--cx-night-ink-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cx-hot-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
  white-space: nowrap;
}
.cx-hot-heat {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 3px 9px;
  border-radius: 999px;
  font-size: 14.7px;
  font-weight: var(--cx-fw-strong);
}
.cx-hot-nums {
  font-style: normal;
  font-size: 14.7px;
  color: var(--cx-night-ink-3);
}

/* ---------- 响应式 ---------- */
@media (max-width: 960px) {
  .cx-hot-head {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--cx-s-3);
  }
  .cx-hot-note {
    flex: none;
    max-width: 520px;
  }
}

@media (max-width: 760px) {
  .cx-hot-sec {
    padding: var(--cx-s-8) 0;
  }
  .cx-hot-wrap {
    padding-inline: var(--cx-s-4);
  }
  .cx-hot-link {
    grid-template-columns: 40px minmax(0, 1fr) auto;
    gap: 10px;
    padding: 11px 4px;
  }
  .cx-hot-rank {
    width: 36px;
    height: 36px;
    border-radius: 10px;
  }
  .cx-hot-title-row {
    font-size: 17.5px;
  }
}

@media (max-width: 420px) {
  .cx-hot-nums {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-hot-link {
    transition: none;
  }
}
</style>
