<script setup lang="ts">
import { computed } from "vue";
import { RouterLink } from "vue-router";
import CxIcon from "./ui/CxIcon.vue";
import type { MaterialVO } from "@/types/api";
import {
  formatBytes,
  formatRelative,
  typeIcon,
  typeLabel,
  typeStyle,
} from "@/utils/format";

const props = withDefaults(
  defineProps<{
    m: MaterialVO;
    /** 详情页侧栏等窄位用法：隐藏数据条，退回到紧凑排版 */
    compact?: boolean;
  }>(),
  { compact: false },
);

const ext = computed(
  () => (props.m.extendName || "").replace(/^\./, "").toUpperCase() || "FILE",
);
const typeName = computed(() => props.m.typeName || typeLabel(props.m.type));
const uploader = computed(() => props.m.uploaderName || "匿名学长");
const initial = computed(() => uploader.value.trim().slice(0, 1) || "学");

/**
 * 摘要：隐藏「围绕某课整理，可直接用于期末复习」这种和课程标签重复的模板套话；
 * 真实数据里写得具体的内容（知识点、范围、方法）照常展示。
 */
const summary = computed(() => {
  const d = (props.m.description || "").trim();
  if (!d) return "";
  if (/^围绕「.+」整理，可直接用于期末复习。?$/.test(d)) return "";
  return d;
});

/**
 * 角标只由真实字段推导，且只保留最强的一枚：
 * 下载 ≥ 1000 → 「热门」；新鲜度交给页脚时间表达，不再另贴「新上架」。
 */
const isHot = computed(() => props.m.downloadCount >= 1000);
</script>

<template>
  <RouterLink
    class="cx-mat cx-card cx-lift"
    :class="{ 'cx-mat--compact': props.compact }"
    :style="typeStyle(props.m.type)"
    :to="{ name: 'material-detail', params: { id: props.m.id } }"
  >
    <div class="cx-mat__head">
      <!-- 规则③：分类标识用类型固定识别色 + 反相线性图标；不再铺 3px 顶条 -->
      <span class="cx-mat__type">
        <span class="cx-mat__ico">
          <CxIcon :name="typeIcon(props.m.type)" :size="13" :stroke="1.9" />
        </span>
        {{ typeName }}
      </span>

      <span class="cx-mat__marks">
        <span v-if="!props.compact && isHot" class="cx-mat__badge">
          <i class="cx-mat__badge-dot" aria-hidden="true" />热门
        </span>
        <!-- 扩展名与体积合并成一枚胶囊，省掉数据行右侧重复的体积 -->
        <span class="cx-mat__ext cx-mono" :title="`文件格式：${ext}`">
          {{ ext
          }}<template v-if="!props.compact">
            · {{ formatBytes(props.m.fileSize) }}</template
          >
        </span>
      </span>
    </div>

    <h3 class="cx-mat__title">{{ props.m.title }}</h3>

    <p v-if="summary" class="cx-mat__desc">{{ summary }}</p>

    <!-- 归属信息降为一行轻文字：课程 · 年级，不再用两个带边框的胶囊 -->
    <p v-if="!props.compact" class="cx-mat__meta">
      <CxIcon name="book" :size="11" />
      <span class="cx-mat__course">{{
        props.m.courseName || "未归属课程"
      }}</span>
      <template v-if="props.m.grade">
        <i class="cx-mat__sep" aria-hidden="true">·</i>
        <span>{{ props.m.grade }}</span>
      </template>
    </p>

    <!-- 指标只保留下载数这一个主数字；感谢数、专业留给详情页 -->
    <div v-if="!props.compact" class="cx-mat__stats cx-nums">
      <span class="cx-mat__stat cx-mat__stat--dl">
        <CxIcon name="download" :size="14" />
        <b>{{ props.m.downloadCount }}</b>
        <span>次下载</span>
      </span>
    </div>

    <p v-if="props.compact" class="cx-mat__cmeta cx-nums">
      {{ formatBytes(props.m.fileSize) }} · {{ props.m.downloadCount }} 次下载
    </p>

    <!-- 底部：首字头像 + 上传者名称，右侧时间（单行，不再叠专业身份） -->
    <div class="cx-mat__foot">
      <span class="cx-mat__author">
        <span v-if="!props.compact" class="cx-mat__avatar" aria-hidden="true">{{
          initial
        }}</span>
        <span class="cx-mat__who">{{ uploader }}</span>
      </span>
      <time class="cx-mat__when" :datetime="props.m.createdAt">{{
        formatRelative(props.m.createdAt)
      }}</time>
    </div>
  </RouterLink>
</template>

<style scoped>
.cx-mat {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 9px;
  height: 100%;
  padding: 16px 20px 14px;
  /* 统一纸面卡片底：暖白纸面 + 轻描边 + 静态纸片阴影；不再整张铺类型 tint */
  background: var(--cx-surface);
  border: 0.5px solid var(--cx-line-2);
  border-radius: var(--cx-r-lg);
  box-shadow: var(--cx-card-shadow);
}

/* 规则④：选中 / 悬停一律统一强调色（森林绿）。描边变化用预铺伪元素 + opacity */
.cx-mat::before {
  content: "";
  position: absolute;
  inset: -1px;
  border-radius: inherit;
  border: 1.5px solid var(--cx-accent);
  opacity: 0;
  transition: opacity var(--cx-d-fast) var(--cx-ease);
  pointer-events: none;
  z-index: 2;
}

/* ---------- 顶行：类型标签 / 角标 / 扩展名 · 体积 ---------- */
.cx-mat__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  min-width: 0;
}
.cx-mat__type {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--cx-type);
  white-space: nowrap;
}
/* 规则③：图标用固定识别色本身 */
.cx-mat__ico {
  width: 22px;
  height: 22px;
  flex: 0 0 auto;
  border-radius: 7px;
  display: grid;
  place-items: center;
  background: var(--cx-type);
  color: var(--cx-on-solid);
}
.cx-mat__marks {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  flex: none;
}
.cx-mat__badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 20px;
  padding: 0 7px;
  border-radius: var(--cx-r-full);
  background: var(--cx-amber-soft);
  border: 0.5px solid var(--cx-amber-line);
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.04em;
  line-height: 1;
  color: var(--cx-amber);
  white-space: nowrap;
}
.cx-mat__badge-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--cx-amber);
}
/* 扩展名小角标：代替原来占一大块的文件占位框 */
.cx-mat__ext {
  display: inline-grid;
  place-items: center;
  height: 20px;
  padding: 0 7px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-2);
  border: 0.5px solid var(--cx-line);
  font-size: 10.5px;
  font-weight: 700;
  line-height: 1;
  letter-spacing: 0.06em;
  color: var(--cx-ink-2);
  white-space: nowrap;
}

/* ---------- 标题 / 摘要 ---------- */
.cx-mat__title {
  font-family: var(--cx-font-serif);
  font-size: 16.5px;
  font-weight: 700;
  letter-spacing: 0.01em;
  line-height: 1.4;
  color: var(--cx-ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.cx-mat__desc {
  margin: 0;
  font-size: 13px;
  line-height: 1.55;
  color: var(--cx-ink-2);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ---------- 归属行：课程 · 年级（一行轻文字，不用带框胶囊） ---------- */
.cx-mat__meta {
  display: flex;
  align-items: center;
  gap: 5px;
  min-width: 0;
  margin-top: -1px;
  font-size: 12px;
  line-height: 1.4;
  color: var(--cx-ink-3);
}
.cx-mat__meta > svg {
  flex: none;
  color: var(--cx-accent);
}
.cx-mat__course {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--cx-ink-2);
}
.cx-mat__sep {
  flex: none;
  font-style: normal;
}

/* ---------- 数据行：细分割线 + 只保留下载主数字 ---------- */
.cx-mat__stats {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: auto;
  padding-top: 10px;
  border-top: 0.5px solid var(--cx-line);
  color: var(--cx-ink-2);
}
.cx-mat__stat {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  line-height: 1;
  white-space: nowrap;
  color: var(--cx-ink-2);
}
.cx-mat__stat > svg {
  flex: none;
  color: var(--cx-ink-2);
}
.cx-mat__stat b {
  font-size: 13px;
  font-weight: 700;
  color: var(--cx-ink-2);
}
.cx-mat__stat > span {
  font-size: 11.5px;
  color: var(--cx-ink-2);
}
.cx-mat__stat--dl > svg {
  color: var(--cx-type);
}
.cx-mat__stat--dl b {
  font-size: 18px;
  letter-spacing: -0.01em;
  color: var(--cx-ink);
}

/* ---------- 底部：首字头像 / 上传者 / 时间（单行） ---------- */
.cx-mat__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  min-width: 0;
  font-size: 12px;
  line-height: 1.35;
  color: var(--cx-ink-2);
}
.cx-mat__author {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}
.cx-mat__avatar {
  display: inline-grid;
  place-items: center;
  width: 26px;
  height: 26px;
  flex: none;
  border-radius: 50%;
  background: var(--cx-accent-soft);
  border: 0.5px solid var(--cx-accent-soft);
  font-size: 11.5px;
  font-weight: 700;
  line-height: 1;
  color: var(--cx-accent);
}
.cx-mat__who {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 600;
  color: var(--cx-ink);
}
.cx-mat__when {
  flex: none;
  font-size: 11.5px;
  color: var(--cx-ink-3);
  white-space: nowrap;
}

/* ---------- 紧凑用法（详情页侧栏） ---------- */
.cx-mat--compact {
  gap: 8px;
  padding: var(--cx-s-4);
  background: var(--cx-surface-2);
  box-shadow: none;
}
.cx-mat--compact .cx-mat__title {
  font-size: 15px;
}
.cx-mat--compact .cx-mat__desc {
  font-size: 12.5px;
}
.cx-mat__cmeta {
  margin: 0;
  font-size: 11.5px;
  color: var(--cx-ink-2);
}
.cx-mat--compact .cx-mat__foot {
  margin-top: auto;
  padding-top: 8px;
  border-top: 0.5px solid var(--cx-line);
}

@media (hover: hover) and (pointer: fine) {
  .cx-mat:hover::before {
    opacity: 1;
  }
}

.cx-mat:focus-visible::before {
  opacity: 1;
}

@media (prefers-reduced-motion: reduce) {
  .cx-mat::before {
    transition-duration: 1ms;
  }
}
</style>
