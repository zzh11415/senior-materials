<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";

/**
 * 考试周倒计时：显示具体日期 + 天 / 小时 / 分钟（不跳秒，避免焦虑与干扰）。
 * 没给 to 就按学期估算一个最近的考试周（1 月 8 日 / 7 月 6 日）。
 * 每 30 秒校准一次即可，分钟位足够。
 */
const props = withDefaults(defineProps<{ to?: string; label?: string }>(), {
  to: "",
  label: "",
});

function nextExamIso(): string {
  const now = new Date();
  const y = now.getFullYear();
  const jan = new Date(y, 0, 8, 0, 0, 0);
  const jul = new Date(y, 6, 6, 0, 0, 0);
  const janNext = new Date(y + 1, 0, 8, 0, 0, 0);
  if (now < jan) return jan.toISOString();
  if (now < jul) return jul.toISOString();
  return janNext.toISOString();
}

const WD = ["周日", "周一", "周二", "周三", "周四", "周五", "周六"];
const target = computed(() => new Date(props.to || nextExamIso()).getTime());
const now = ref(Date.now());
let timer: ReturnType<typeof setInterval> | null = null;

const dateLabel = computed(() => {
  const d = new Date(target.value);
  return `${d.getMonth() + 1} 月 ${d.getDate()} 日（${WD[d.getDay()]}）`;
});
const over = computed(() => target.value - now.value <= 0);
const parts = computed(() => {
  const ms = Math.max(0, target.value - now.value);
  const m = Math.floor(ms / 60000);
  return [
    { k: "天", v: Math.floor(m / 1440) },
    { k: "小时", v: Math.floor((m % 1440) / 60) },
    { k: "分钟", v: m % 60 },
  ];
});

onMounted(() => {
  now.value = Date.now();
  timer = setInterval(() => {
    now.value = Date.now();
  }, 30000);
});
onBeforeUnmount(() => {
  if (timer) clearInterval(timer);
});
</script>

<template>
  <div class="cx-cdown" :class="{ 'is-over': over }">
    <p class="cx-cdown__when">
      <template v-if="over">{{ dateLabel }} 考试周进行中</template>
      <template v-else-if="label">{{ label }}</template>
      <template v-else
        >距离 <strong class="cx-nums">{{ dateLabel }}</strong> 考试周</template
      >
    </p>
    <div v-if="!over" class="cx-cdown__grid">
      <div v-for="p in parts" :key="p.k" class="cx-cdown__u">
        <strong class="cx-nums">{{ String(p.v).padStart(2, "0") }}</strong>
        <span>{{ p.k }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cx-cdown {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-cdown__when {
  margin: 0;
  font-size: var(--cx-fs-small);
  line-height: 1.5;
  color: var(--cx-ink-2);
}
.cx-cdown__when strong {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
}
.cx-cdown__grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}
.cx-cdown__u {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 3px;
  padding: var(--cx-s-3) 4px;
  border-radius: var(--cx-r-md);
  background: var(--cx-surface-2);
  border: 0.5px solid var(--cx-line);
}
.cx-cdown__u strong {
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-strong);
  font-variant-numeric: tabular-nums;
  line-height: 1;
  color: var(--cx-ink);
}
.cx-cdown__u span {
  font-size: 11px;
  color: var(--cx-ink-2);
}
.cx-cdown.is-over .cx-cdown__u {
  background: var(--cx-tint-exam);
}
</style>
