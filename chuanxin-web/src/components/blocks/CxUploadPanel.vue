<script setup lang="ts">
import { computed } from "vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import { MAX_MATERIAL_SIZE, formatBytes } from "@/utils/format";

/**
 * 上传面板：右侧常驻，把「选了什么、有多大、传到哪了」三件事说清。
 * - 体积条接近 200MB 上限时由绿转红（不用等报错才知道超了）
 * - 上传中：一条从 0 推到 100 的进度条（真实 onUploadProgress，不是假动画）
 * - 完成后整块转成功态，勾描出来
 */
const props = withDefaults(
  defineProps<{
    file: File | null;
    uploading: boolean;
    pct: number;
    done?: boolean;
    cap?: number;
  }>(),
  { done: false, cap: MAX_MATERIAL_SIZE },
);

const sizeRatio = computed(() =>
  props.file ? Math.min(1, props.file.size / props.cap) : 0,
);
const nearCap = computed(() => sizeRatio.value > 0.85);
const overCap = computed(() => !!props.file && props.file.size > props.cap);
const ext = computed(() => {
  const n = props.file?.name ?? "";
  const i = n.lastIndexOf(".");
  return i > 0
    ? n
        .slice(i + 1)
        .toUpperCase()
        .slice(0, 4)
    : "FILE";
});
const barPct = computed(() =>
  props.done ? 100 : Math.max(0, Math.min(100, props.pct)),
);
</script>

<template>
  <div
    class="cx-upanel"
    :class="{
      'is-file': !!file,
      'is-busy': uploading,
      'is-done': done,
      'is-over': overCap,
    }"
  >
    <p class="cx-upanel__k">
      <CxIcon v-if="done" name="check" :size="14" />
      <CxIcon v-else name="file" :size="14" />
      {{ done ? "已提交" : file ? "待上传" : "还没选文件" }}
    </p>

    <div v-if="file" class="cx-upanel__f">
      <i class="cx-upanel__ext cx-mono">{{ ext }}</i>
      <div class="cx-upanel__info">
        <p class="cx-upanel__name">{{ file.name }}</p>
        <p class="cx-upanel__size cx-nums">{{ formatBytes(file.size) }}</p>
      </div>
    </div>
    <p v-else class="cx-upanel__empty">
      把文件拖到左边那个框里，这里会显示它的体积和上传进度。
    </p>

    <!-- 体积 vs 上限 -->
    <div v-if="file" class="cx-upanel__meter">
      <div class="cx-upanel__track">
        <span
          class="cx-upanel__fill is-cap"
          :style="{ width: `${sizeRatio * 100}%` }"
        />
      </div>
      <p class="cx-upanel__cap cx-nums" :class="{ 'is-warn': nearCap }">
        {{
          overCap
            ? "超过 200MB 上限"
            : `占 200MB 上限的 ${Math.round(sizeRatio * 100)}%`
        }}
      </p>
    </div>

    <!-- 上传进度 -->
    <div v-if="file && (uploading || done)" class="cx-upanel__prog">
      <div class="cx-upanel__track">
        <span
          class="cx-upanel__fill is-prog"
          :style="{ width: `${barPct}%` }"
        />
      </div>
      <p class="cx-upanel__pct cx-nums">
        {{ done ? "100% 已完成" : `${barPct}%` }}
      </p>
    </div>
  </div>
</template>

<style scoped>
.cx-upanel {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
  padding: var(--cx-s-4);
  border-radius: var(--cx-r-lg);
  border: 0.5px dashed var(--cx-line-2);
  background: var(--cx-surface-2);
  transition:
    border-color var(--cx-d-micro) var(--cx-ease),
    background var(--cx-d-micro) var(--cx-ease);
}
.cx-upanel.is-file {
  border-style: solid;
  background: var(--cx-surface);
}
.cx-upanel.is-done {
  border-color: var(--cx-mint);
  background: var(--cx-surface);
}
.cx-upanel__k {
  display: flex;
  align-items: center;
  gap: 5px;
  margin: 0;
  font-size: var(--cx-fs-micro);
  letter-spacing: 0.06em;
  color: var(--cx-ink-3);
}
.cx-upanel.is-done .cx-upanel__k {
  color: var(--cx-mint);
}
.cx-upanel__empty {
  margin: 0;
  font-size: var(--cx-fs-small);
  line-height: 1.6;
  color: var(--cx-ink-3);
}
.cx-upanel__f {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  min-width: 0;
}
.cx-upanel__ext {
  flex: none;
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: var(--cx-r-md);
  background: var(--cx-ink);
  color: var(--cx-surface);
  font-size: 11px;
  letter-spacing: 0.04em;
}
.cx-upanel__info {
  min-width: 0;
}
.cx-upanel__name {
  margin: 0;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-upanel__size {
  margin: 2px 0 0;
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}
.cx-upanel__meter,
.cx-upanel__prog {
  display: flex;
  flex-direction: column;
  gap: 5px;
}
.cx-upanel__track {
  height: 6px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-3);
  overflow: hidden;
}
.cx-upanel__fill {
  display: block;
  height: 100%;
  border-radius: inherit;
  transition:
    width var(--cx-d-slow) var(--cx-ease-out),
    background var(--cx-d-micro) var(--cx-ease);
}
.cx-upanel__fill.is-cap {
  background: var(--cx-mint);
}
.cx-upanel.is-over .cx-upanel__fill.is-cap {
  background: var(--cx-danger);
}
.cx-upanel__fill.is-prog {
  background: var(--cx-accent);
}
.cx-upanel.is-done .cx-upanel__fill.is-prog {
  background: var(--cx-mint);
}
.cx-upanel__cap,
.cx-upanel__pct {
  margin: 0;
  font-size: 10.5px;
  color: var(--cx-ink-3);
  font-variant-numeric: tabular-nums;
}
.cx-upanel__cap.is-warn {
  color: var(--cx-danger);
}
.cx-upanel__pct {
  color: var(--cx-accent);
  font-weight: var(--cx-fw-strong);
}
.cx-upanel.is-done .cx-upanel__pct {
  color: var(--cx-mint);
}
/* 上传中：条上一道扫光，表示“正在动”而不是卡住 */
.cx-upanel.is-busy .cx-upanel__fill.is-prog {
  position: relative;
  overflow: hidden;
}
.cx-upanel.is-busy .cx-upanel__fill.is-prog::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 255, 255, 0.55),
    transparent
  );
  animation: cx-sheen 1.1s linear infinite;
}
@keyframes cx-sheen {
  from {
    transform: translateX(-100%);
  }
  to {
    transform: translateX(100%);
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-upanel.is-busy .cx-upanel__fill.is-prog::after {
    animation: none;
  }
}
</style>
