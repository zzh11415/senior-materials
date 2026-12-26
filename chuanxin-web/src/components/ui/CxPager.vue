<script setup lang="ts">
import { computed } from "vue";
import CxIcon from "./CxIcon.vue";
import { totalPages } from "@/utils/format";

const props = withDefaults(
  defineProps<{
    page: number;
    total: number;
    size: number;
    /** 在分页器右侧补上「第 x / y 页 · 每页 z 份」说明（窄屏落到按钮下方） */
    showInfo?: boolean;
  }>(),
  { showInfo: false },
);
const emit = defineEmits<{ "update:page": [number] }>();

const pages = computed(() => totalPages(props.total, props.size));

/** 首尾 + 当前页 ±1，中间省略号 */
const shown = computed<Array<number | "…">>(() => {
  const n = pages.value;
  const cur = props.page;
  if (n <= 7) return Array.from({ length: n }, (_, i) => i + 1);
  const set = new Set<number>(
    [1, n, cur, cur - 1, cur + 1].filter((i) => i >= 1 && i <= n),
  );
  const list = [...set].sort((a, b) => a - b);
  const out: Array<number | "…"> = [];
  list.forEach((v, i) => {
    if (i > 0 && v - list[i - 1] > 1) out.push("…");
    out.push(v);
  });
  return out;
});

function go(p: number) {
  if (p < 1 || p > pages.value || p === props.page) return;
  emit("update:page", p);
}
</script>

<template>
  <nav
    v-if="pages > 1"
    class="cx-pager"
    :class="{ 'cx-pager--info': showInfo }"
    aria-label="分页"
  >
    <button
      class="cx-pager__btn is-prev"
      :disabled="page <= 1"
      aria-label="上一页"
      @click="go(page - 1)"
    >
      <CxIcon name="chevron-left" :size="16" />
    </button>
    <template v-for="(p, i) in shown" :key="`${p}-${i}`">
      <span v-if="p === '…'" class="cx-pager__gap">…</span>
      <button
        v-else
        :class="['cx-pager__btn', { 'is-active': p === page }]"
        @click="go(p)"
      >
        {{ p }}
      </button>
    </template>
    <button
      class="cx-pager__btn is-next"
      :disabled="page >= pages"
      aria-label="下一页"
      @click="go(page + 1)"
    >
      <CxIcon name="chevron-right" :size="16" />
    </button>
    <span v-if="showInfo" class="cx-pager__info cx-nums"
      >第 {{ page }} / {{ pages }} 页 · 每页 {{ size }} 份</span
    >
  </nav>
</template>
