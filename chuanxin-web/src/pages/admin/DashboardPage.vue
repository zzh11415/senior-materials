<script setup lang="ts">
import { onMounted, ref } from "vue";
import { fetchAdminStats } from "@/api/admin";
import type { AdminStatsVO } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import CxCountUp from "@/components/motion/CxCountUp.vue";
import { typeColorVar } from "@/utils/format";

const toast = useToastStore();
const stats = ref<AdminStatsVO | null>(null);
const loading = ref(true);
const failed = ref(false);

onMounted(async () => {
  try {
    stats.value = await fetchAdminStats();
  } catch (e) {
    failed.value = true;
    toast.error((e as { message?: string }).message || "统计数据加载失败");
  } finally {
    loading.value = false;
  }
});

const CARDS = [
  { key: "userCount", label: "注册用户", icon: "users" },
  { key: "materialCount", label: "资料总数", icon: "file" },
  { key: "downloadTotal", label: "累计下载", icon: "download" },
  { key: "thanksTotal", label: "累计感谢", icon: "heart" },
] as const;
</script>

<template>
  <div class="cx-dash">
    <CxReveal>
      <p class="cx-eyebrow">Dashboard</p>
      <h1 class="cx-dash__title">数据看板</h1>
      <p class="cx-lead">库里现在有多少东西、被用得多不多。</p>
    </CxReveal>

    <div v-if="loading" class="cx-dash__grid">
      <div
        v-for="i in 4"
        :key="i"
        class="cx-card"
        style="padding: var(--cx-s-6); min-height: 130px"
      >
        <CxSkeleton w="40%" h="14px" />
        <CxSkeleton w="60%" h="34px" />
      </div>
    </div>

    <div v-else-if="failed || !stats" class="cx-card cx-dash__none">
      <CxIcon name="alert" :size="22" />
      <p class="cx-body-2">看板数据没取到，可能是后端未启动或权限不足。</p>
    </div>

    <template v-else>
      <div class="cx-dash__grid">
        <CxReveal v-for="(c, i) in CARDS" :key="c.key" :delay="i * 60">
          <div class="cx-dash__card cx-card">
            <div class="cx-dash__card-head">
              <span class="cx-dash__ico"
                ><CxIcon :name="c.icon" :size="16"
              /></span>
              <span class="cx-dash__label">{{ c.label }}</span>
            </div>
            <p class="cx-dash__num">
              <CxCountUp :value="stats[c.key]" />
            </p>
          </div>
        </CxReveal>
      </div>

      <div class="cx-dash__cols">
        <!-- 类型分布 -->
        <CxReveal class="cx-card cx-dash__panel">
          <h2 class="cx-dash__panel-t">资料类型分布</h2>
          <ul class="cx-bars">
            <li
              v-for="t in stats.typeDistribution"
              :key="t.type"
              class="cx-bar-row"
            >
              <div class="cx-bar-row__head">
                <span class="cx-bar-row__name">{{ t.typeName }}</span>
                <span class="cx-bar-row__val cx-nums">{{ t.count }}</span>
              </div>
              <div class="cx-bar">
                <i
                  class="cx-bar__fill"
                  :style="{
                    width: `${Math.min(100, (t.count / Math.max(1, stats.materialCount)) * 100)}%`,
                    background: typeColorVar(t.type as 1),
                  }"
                />
              </div>
            </li>
          </ul>
        </CxReveal>

        <!-- 课程 Top3 -->
        <CxReveal class="cx-card cx-dash__panel" :delay="120">
          <h2 class="cx-dash__panel-t">资料最多的课程</h2>
          <ol v-if="stats.courseTop3.length" class="cx-top3">
            <li
              v-for="(c, i) in stats.courseTop3"
              :key="c.courseId"
              class="cx-top3__row"
            >
              <span class="cx-top3__rank cx-mono">{{ i + 1 }}</span>
              <span class="cx-top3__name">{{ c.courseName }}</span>
              <span class="cx-top3__val cx-nums">{{ c.count }} 份</span>
            </li>
          </ol>
          <p v-else class="cx-muted" style="font-size: var(--cx-fs-small)">
            还没有课程有资料。
          </p>
        </CxReveal>
      </div>
    </template>
  </div>
</template>

<style scoped>
.cx-dash {
  padding-bottom: var(--cx-s-8);
}
.cx-dash__title {
  font-size: clamp(30px, 3.6vw, 44px);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}
.cx-dash__grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--cx-s-4);
  margin-top: var(--cx-s-6);
}
.cx-dash__card {
  padding: var(--cx-s-5);
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-dash__card-head {
  display: flex;
  align-items: center;
  gap: 8px;
}
.cx-dash__ico {
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  border-radius: var(--cx-r-sm);
  background: var(--cx-accent-soft);
  color: var(--cx-accent-hover);
}
.cx-dash__label {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
  font-weight: var(--cx-fw-strong);
}
.cx-dash__num {
  font-size: clamp(34px, 4vw, 52px);
  font-weight: var(--cx-fw-hero);
  letter-spacing: -0.03em;
  line-height: 1;
}
.cx-dash__cols {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: var(--cx-s-4);
  margin-top: var(--cx-s-4);
}
.cx-dash__panel {
  padding: var(--cx-s-6);
}
.cx-dash__panel-t {
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
  margin-bottom: var(--cx-s-5);
}
.cx-bars {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-bar-row__head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 6px;
}
.cx-bar-row__name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
}
.cx-bar-row__val {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}
.cx-bar__fill {
  display: block;
  height: 100%;
  border-radius: var(--cx-r-full);
  transition: width var(--cx-d-slow) var(--cx-ease);
}
.cx-top3 {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-top3__row {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  padding: var(--cx-s-3) 0;
  border-bottom: 0.5px solid var(--cx-line);
}
.cx-top3__row:last-child {
  border-bottom: 0;
}
.cx-top3__rank {
  display: grid;
  place-items: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--cx-surface-3);
  font-size: var(--cx-fs-micro);
  font-weight: var(--cx-fw-hero);
}
.cx-top3__name {
  flex: 1 1 auto;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-top3__val {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}
.cx-dash__none {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--cx-s-3);
  padding: var(--cx-s-8);
  margin-top: var(--cx-s-6);
  text-align: center;
  color: var(--cx-ink-3);
}

@media (max-width: 900px) {
  .cx-dash__cols {
    grid-template-columns: 1fr;
  }
}
</style>
