<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { fetchMaterials } from "@/api/materials";
import { fetchCourses, groupBySemester } from "@/api/courses";
import type { CourseVO, MaterialType, MaterialVO } from "@/types/api";
import MaterialCard from "@/components/MaterialCard.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxTabs from "@/components/ui/CxTabs.vue";
import CxField from "@/components/ui/CxField.vue";
import CxButton from "@/components/ui/CxButton.vue";
import CxPager from "@/components/ui/CxPager.vue";
import CxEmpty from "@/components/ui/CxEmpty.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import { TYPE_META, typeStyle } from "@/utils/format";
import { useToastStore } from "@/stores/toast";
import type { ApiError } from "@/api/http";

const route = useRoute();
const router = useRouter();
const toast = useToastStore();

const SIZE = 12;
const list = ref<MaterialVO[]>([]);
const total = ref(0);
const courses = ref<CourseVO[]>([]);
const loading = ref(true);

const keyword = ref("");
const type = ref<MaterialType | 0>(0);
const courseId = ref<number | 0>(0);
const page = ref(1);

const grouped = computed(() => groupBySemester(courses.value));
const typeItems = computed(() => [
  { value: 0 as const, label: "全部" },
  ...([1, 2, 3, 4, 5] as MaterialType[]).map((t) => ({
    value: t,
    label: TYPE_META[t].label,
  })),
]);

function numFrom(v: unknown, d: number): number {
  const n = Number(v);
  return Number.isFinite(n) && n > 0 ? n : d;
}

function syncFromUrl() {
  keyword.value =
    typeof route.query.keyword === "string" ? route.query.keyword : "";
  type.value = (numFrom(route.query.type, 0) || 0) as MaterialType | 0;
  courseId.value = numFrom(route.query.courseId, 0) || 0;
  page.value = numFrom(route.query.page, 1);
}

async function load() {
  loading.value = true;
  try {
    const res = await fetchMaterials({
      keyword: keyword.value || undefined,
      type: type.value || undefined,
      courseId: courseId.value || undefined,
      page: page.value,
      size: SIZE,
    });
    list.value = res.list;
    total.value = res.total;
  } catch (e) {
    toast.error((e as ApiError).message || "资料加载失败");
    list.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
}

function push(partial: Record<string, string | number | undefined>) {
  const q: Record<string, string> = {};
  const next = {
    keyword: keyword.value,
    type: type.value,
    courseId: courseId.value,
    page: page.value,
    ...partial,
  };
  if (next.keyword) q.keyword = String(next.keyword);
  if (next.type) q.type = String(next.type);
  if (next.courseId) q.courseId = String(next.courseId);
  if (next.page > 1) q.page = String(next.page);
  router.replace({ name: "materials", query: q });
}

watch([type, courseId], () => {
  page.value = 1;
  push({ page: 1 });
});
watch(page, (p) => push({ page: p }));
watch(
  () => route.query,
  (q, prev) => {
    if (JSON.stringify(q) === JSON.stringify(prev)) return;
    syncFromUrl();
  },
);

let searchTimer: ReturnType<typeof setTimeout> | null = null;
watch(keyword, () => {
  if (searchTimer) clearTimeout(searchTimer);
  searchTimer = setTimeout(() => {
    page.value = 1;
    push({ page: 1 });
  }, 350);
});

watch([() => route.fullPath], load);

/* ---------- 工具条：吸顶态 + 当前筛选 chips ---------- */
const barStuck = ref(false);
const sentinelEl = ref<HTMLElement | null>(null);
let stuckIO: IntersectionObserver | null = null;

const activeTypeLabel = computed(
  () => typeItems.value.find((i) => i.value === type.value)?.label ?? "",
);
const activeTypeStyle = computed(() =>
  type.value ? typeStyle(type.value as MaterialType) : undefined,
);
const selectedCourseName = computed(() => {
  if (!courseId.value) return "";
  return (
    courses.value.find((c) => c.id === courseId.value)?.courseName || "已选课程"
  );
});
const trimmedKeyword = computed(() => keyword.value.trim());
const hasFilter = computed(
  () => !!(type.value || courseId.value || trimmedKeyword.value),
);

function clearAll() {
  if (searchTimer) {
    clearTimeout(searchTimer);
    searchTimer = null;
  }
  type.value = 0;
  courseId.value = 0;
  keyword.value = "";
  page.value = 1;
  push({ page: 1 });
}

onMounted(() => {
  syncFromUrl();
  fetchCourses()
    .then((c) => (courses.value = c))
    .catch(() => undefined);
  load();
  loadCounts();

  // 吸顶状态：顶部哨兵滚出页头下方（64px / 窄屏 60px）后，工具条换实底 + 投影
  if (sentinelEl.value && typeof IntersectionObserver !== "undefined") {
    const top = window.matchMedia("(max-width: 640px)").matches ? 60 : 64;
    stuckIO = new IntersectionObserver(
      ([entry]) => {
        barStuck.value = !entry.isIntersecting;
      },
      { rootMargin: `-${top}px 0px 0px 0px`, threshold: 0 },
    );
    stuckIO.observe(sentinelEl.value);
  }
});

onBeforeUnmount(() => {
  stuckIO?.disconnect();
  stuckIO = null;
  if (searchTimer) {
    clearTimeout(searchTimer);
    searchTimer = null;
  }
});

/* ---------- 左侧「课程目录」：像书的目录一样按学期列课程 ----------
   契约没有按课程聚合的接口，这里拉一次全量池（size 上限 50，最多 8 页 = 400 份）
   只用于目录里的课程份数；筛选列表仍由 load() 正常分页请求。 */
const pool = ref<MaterialVO[]>([]);
const POOL_PAGE = 50;
const POOL_MAX_PAGES = 8;

async function loadCounts() {
  try {
    const first = await fetchMaterials({ page: 1, size: POOL_PAGE });
    const all = [...first.list];
    const pages = Math.min(Math.ceil(first.total / POOL_PAGE), POOL_MAX_PAGES);
    if (pages > 1) {
      const rest = await Promise.all(
        Array.from({ length: pages - 1 }, (_, i) =>
          fetchMaterials({ page: i + 2, size: POOL_PAGE }).catch(() => null),
        ),
      );
      for (const r of rest) if (r) all.push(...r.list);
    }
    pool.value = all;
  } catch {
    pool.value = [];
  }
}

const courseCounts = computed(() => {
  const map: Record<number, number> = {};
  for (const m of pool.value) {
    if (!m.courseId) continue;
    map[m.courseId] = (map[m.courseId] ?? 0) + 1;
  }
  return map;
});
const allCount = computed(() => pool.value.length || total.value);
</script>

<template>
  <div class="cx-lib">
    <div class="cx-container cx-container--max cx-lib__head">
      <CxReveal>
        <h1 class="cx-lib__title">资料库</h1>
      </CxReveal>
    </div>

    <div class="cx-container cx-container--max cx-lib__body">
      <aside class="cx-lib__toc" aria-label="课程目录">
        <p class="cx-lib__toc-label">课程目录</p>
        <nav class="cx-lib__toc-nav">
          <button
            type="button"
            class="cx-lib__toc-item cx-lib__toc-item--all"
            :class="{ 'is-active': !courseId }"
            :aria-current="!courseId ? 'true' : undefined"
            @click="courseId = 0"
          >
            <span class="cx-lib__toc-name">全部资料</span>
            <i class="cx-lib__toc-n cx-nums">{{ allCount }}</i>
          </button>
          <div v-for="g in grouped" :key="g.semester" class="cx-lib__toc-group">
            <p class="cx-lib__toc-sem">{{ g.semester }}</p>
            <button
              v-for="c in g.courses"
              :key="c.id"
              type="button"
              class="cx-lib__toc-item"
              :class="{ 'is-active': courseId === c.id }"
              :aria-current="courseId === c.id ? 'true' : undefined"
              @click="courseId = c.id"
            >
              <span class="cx-lib__toc-name">{{ c.courseName }}</span>
              <i class="cx-lib__toc-n cx-nums">{{ courseCounts[c.id] ?? 0 }}</i>
            </button>
          </div>
        </nav>
      </aside>

      <div class="cx-lib__main">
        <span ref="sentinelEl" class="cx-lib__sentinel" aria-hidden="true" />
        <CxReveal
          class="cx-lib__bar"
          :class="{ 'is-stuck': barStuck }"
          :subtle="true"
        >
          <CxTabs
            v-model="type"
            class="cx-lib__tabs"
            :items="typeItems"
            aria-label="按资料类型筛选"
          />

          <div class="cx-lib__search">
            <CxField
              v-model="keyword"
              type="search"
              placeholder="搜索资料"
              icon="search"
            />
          </div>

          <div class="cx-lib__select">
            <CxIcon name="book" :size="15" />
            <select
              class="cx-select"
              v-model.number="courseId"
              aria-label="按课程筛选"
            >
              <option :value="0">全部课程</option>
              <optgroup
                v-for="g in grouped"
                :key="g.semester"
                :label="g.semester"
              >
                <option v-for="c in g.courses" :key="c.id" :value="c.id">
                  {{ c.courseName }}
                </option>
              </optgroup>
            </select>
            <CxIcon name="chevron-down" :size="14" class="cx-lib__arrow" />
          </div>
        </CxReveal>

        <div class="cx-lib__summary">
          <p class="cx-lib__count cx-nums" aria-live="polite">
            <template v-if="loading">正在加载…</template>
            <template v-else-if="hasFilter">
              筛出 <b>{{ total }}</b> 份
            </template>
            <template v-else
              ><b>{{ total }}</b> 份资料</template
            >
          </p>

          <div v-if="hasFilter" class="cx-lib__chips">
            <button
              v-if="type"
              type="button"
              class="cx-lib__chip"
              :style="activeTypeStyle"
              :aria-label="`移除类型筛选：${activeTypeLabel}`"
              @click="type = 0"
            >
              <i class="cx-lib__chip-dot" aria-hidden="true" />
              {{ activeTypeLabel }}
              <CxIcon name="close" :size="12" />
            </button>
            <button
              v-if="courseId"
              type="button"
              class="cx-lib__chip"
              :aria-label="`移除课程筛选：${selectedCourseName}`"
              @click="courseId = 0"
            >
              <CxIcon name="book" :size="12" />
              <span class="cx-lib__chip-txt">{{ selectedCourseName }}</span>
              <CxIcon name="close" :size="12" />
            </button>
            <button
              v-if="trimmedKeyword"
              type="button"
              class="cx-lib__chip"
              :aria-label="`移除关键词：${trimmedKeyword}`"
              @click="keyword = ''"
            >
              <CxIcon name="search" :size="12" />
              <span class="cx-lib__chip-txt">“{{ trimmedKeyword }}”</span>
              <CxIcon name="close" :size="12" />
            </button>
          </div>

          <button
            v-if="hasFilter"
            type="button"
            class="cx-lib__clearall"
            @click="clearAll"
          >
            <CxIcon name="close" :size="12" />
            清除筛选
          </button>
        </div>

        <div v-if="loading" class="cx-grid cx-grid--mat">
          <div
            v-for="i in 8"
            :key="i"
            class="cx-card"
            style="padding: var(--cx-s-5); min-height: 180px"
          >
            <CxSkeleton w="38%" h="12px" />
            <CxSkeleton w="76%" h="18px" />
            <CxSkeleton w="30%" h="12px" />
            <CxSkeleton w="60%" h="12px" />
          </div>
        </div>

        <div v-else-if="list.length" class="cx-grid cx-grid--mat">
          <CxReveal
            v-for="(m, i) in list"
            :key="m.id"
            :delay="Math.min(i, 6) * 50"
            :subtle="true"
          >
            <MaterialCard :m="m" />
          </CxReveal>
        </div>

        <CxEmpty v-else mascot icon="search" title="没有匹配的资料">
          <CxButton variant="secondary" size="sm" icon="close" @click="clearAll"
            >清空筛选</CxButton
          >
        </CxEmpty>

        <CxPager
          :page="page"
          :total="total"
          :size="SIZE"
          @update:page="(p) => (page = p)"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.cx-lib {
  padding-top: var(--cx-s-8);
}
.cx-lib__head {
  padding-bottom: var(--cx-s-6);
}
.cx-lib__title {
  font-family: var(--cx-font-serif);
  font-size: clamp(40px, 5.4vw, 68px);
  font-weight: 700;
  letter-spacing: 0.01em;
}

/* ---------- 左侧课程目录（Yuque 式书目录）：课程 → 资料类型 → 资料 ---------- */
.cx-lib__body {
  display: grid;
  grid-template-columns: 196px minmax(0, 1fr);
  gap: 28px;
  align-items: start;
  padding-bottom: var(--cx-s-8);
}
.cx-lib__toc {
  position: sticky;
  top: 84px;
  max-height: calc(100vh - 108px);
  overflow-y: auto;
  padding-right: 4px;
  scrollbar-width: thin;
}
.cx-lib__toc-label {
  margin: 0 0 10px;
  padding-inline: 10px;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: var(--cx-ink-3);
}
.cx-lib__toc-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.cx-lib__toc-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  width: 100%;
  padding: 7px 10px;
  border-radius: var(--cx-r-sm);
  font-size: 13.5px;
  line-height: 1.3;
  text-align: left;
  color: var(--cx-ink-2);
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-lib__toc-item:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}
.cx-lib__toc-item.is-active {
  background: var(--cx-accent-soft);
  color: var(--cx-accent);
  font-weight: 600;
}
.cx-lib__toc-item--all {
  margin-bottom: 6px;
  font-weight: 600;
  color: var(--cx-ink);
}
.cx-lib__toc-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-lib__toc-n {
  flex: none;
  font-style: normal;
  font-size: 11.5px;
  font-weight: 600;
  color: var(--cx-ink-3);
}
.cx-lib__toc-item.is-active .cx-lib__toc-n {
  color: var(--cx-accent);
}
.cx-lib__toc-group {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding-top: 8px;
  margin-top: 8px;
  border-top: 0.5px solid var(--cx-line);
}
.cx-lib__toc-sem {
  margin: 0 0 2px;
  padding-inline: 10px;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.06em;
  color: var(--cx-ink-3);
}

/* ---------- 吸顶工具条：一行装下 类型 / 搜索 / 课程 ---------- */
.cx-lib__sentinel {
  display: block;
  height: 1px;
  margin-bottom: -1px;
}
.cx-lib__bar {
  position: sticky;
  top: 64px;
  z-index: var(--cx-z-sticky);
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 10px;
  padding: 10px;
  margin-bottom: 0;
  background: var(--cx-glass);
  -webkit-backdrop-filter: var(--cx-glass-blur);
  backdrop-filter: var(--cx-glass-blur);
  border: 0.5px solid var(--cx-line);
  border-radius: var(--cx-r-xl);
}
/* 吸顶后换实底 + 投影：卡片从条下干净地滑过去，不再像浮层压着内容 */
.cx-lib__bar.is-stuck {
  background: var(--cx-surface);
  border-color: var(--cx-line-2);
  box-shadow: var(--cx-shadow);
}
.cx-lib__tabs {
  flex: 0 1 auto;
}
.cx-lib__tabs :deep(.cx-tabs__item) {
  padding: 7px 13px;
  font-size: 13.5px;
}
.cx-lib__search {
  flex: 1 1 150px;
  min-width: 140px;
}
.cx-lib__search :deep(.cx-input-wrap > svg) {
  left: 12px;
  color: var(--cx-ink-2);
}
.cx-lib__search :deep(.cx-input) {
  padding: 9px 12px 9px 36px;
  border-radius: var(--cx-r-full);
  border-color: var(--cx-line-3);
  font-size: 13.5px;
}
.cx-lib__search :deep(.cx-input::placeholder) {
  color: var(--cx-ink-3);
  opacity: 1;
}
.cx-lib__select {
  position: relative;
  display: flex;
  align-items: center;
  flex: 0 1 auto;
  min-width: 0;
}
.cx-lib__select > svg {
  position: absolute;
  color: var(--cx-ink-3);
  pointer-events: none;
}
.cx-lib__select > svg:first-child {
  left: 12px;
  color: var(--cx-ink-2);
}
.cx-lib__select .cx-lib__arrow {
  right: 11px;
}
.cx-lib__select .cx-select {
  width: auto;
  max-width: 190px;
  padding: 9px 32px 9px 34px;
  border-radius: var(--cx-r-full);
  border-color: var(--cx-line-3);
  background: var(--cx-surface);
  font-size: 13.5px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
  text-overflow: ellipsis;
}
/* 桌面端由左侧课程目录承担课程筛选，下拉只在窄屏出现 */
@media (min-width: 1081px) {
  .cx-lib__select {
    display: none;
  }
}

/* 结果行：份数 + 当前筛选 chips + 一键清除 */
.cx-lib__summary {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 10px;
  min-height: 28px;
  margin: 12px 2px var(--cx-s-5);
}
.cx-lib__count {
  margin: 0;
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}
.cx-lib__count b {
  font-size: 14px;
  font-weight: 700;
  color: var(--cx-ink);
}
.cx-lib__chips {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
}
.cx-lib__chip {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 26px;
  padding: 0 8px 0 9px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface);
  border: 0.5px solid var(--cx-line-2);
  font-size: 12px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
  cursor: pointer;
  transition:
    border-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-lib__chip:hover {
  border-color: var(--cx-accent);
  color: var(--cx-ink);
}
.cx-lib__chip > svg {
  color: var(--cx-ink-3);
}
.cx-lib__chip:hover > svg:last-child {
  color: var(--cx-ink);
}
.cx-lib__chip-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--cx-type);
  flex: none;
}
.cx-lib__chip-txt {
  max-width: 160px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-lib__clearall {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  margin-left: auto;
  padding: 4px 2px;
  font-size: 12px;
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-3);
  cursor: pointer;
  transition: color var(--cx-d-micro) var(--cx-ease);
}
.cx-lib__clearall:hover {
  color: var(--cx-accent);
}

.cx-lib__main {
  min-width: 0;
}
.cx-grid--mat {
  grid-template-columns: repeat(auto-fill, minmax(316px, 1fr));
  gap: 20px;
}

@media (max-width: 1080px) {
  .cx-lib__body {
    grid-template-columns: minmax(0, 1fr);
  }
  .cx-lib__toc {
    display: none;
  }
}

@media (max-width: 640px) {
  .cx-lib__bar {
    top: 60px;
  }
  .cx-lib__tabs {
    flex: 1 1 100%;
  }
  .cx-lib__select .cx-select {
    max-width: 130px;
  }
  .cx-grid--mat {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 380px) {
  .cx-lib__select .cx-select {
    max-width: 108px;
    padding-left: 30px;
  }
  .cx-lib__select > svg:first-child {
    left: 10px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-lib__chip,
  .cx-lib__clearall {
    transition-duration: 1ms;
  }
}
</style>
