<script setup lang="ts">
import { computed } from "vue";
import { ICONS } from "./icons";

/**
 * 图标渲染：把内部静态图标串解析成子节点后以 <component :is> 渲染。
 * 不使用 v-html（避免 XSS 审计告警，图标为可信常量但保持零内联 HTML）。
 */
interface Node {
  tag: string;
  attrs: Record<string, string>;
}

const cache = new Map<string, Node[]>();
const TAG_RE = /<([\w-]+)((?:[^>"]|"[^"]*")*?)\/>/g;
const ATTR_RE = /([\w-]+)="([^"]*)"/g;

function parse(svg: string): Node[] {
  const hit = cache.get(svg);
  if (hit) return hit;
  const out: Node[] = [];
  let m: RegExpExecArray | null;
  TAG_RE.lastIndex = 0;
  while ((m = TAG_RE.exec(svg))) {
    const attrs: Record<string, string> = {};
    let a: RegExpExecArray | null;
    ATTR_RE.lastIndex = 0;
    while ((a = ATTR_RE.exec(m[2]))) attrs[a[1]] = a[2];
    out.push({ tag: m[1], attrs });
  }
  cache.set(svg, out);
  return out;
}

const props = withDefaults(
  defineProps<{ name: string; size?: number; stroke?: number }>(),
  {
    size: 20,
    stroke: 1.6,
  },
);

const nodes = computed(() => parse(ICONS[props.name] ?? ICONS.dot));
const px = computed(() => `${props.size}px`);
</script>

<template>
  <svg
    :width="px"
    :height="px"
    viewBox="0 0 24 24"
    fill="none"
    :stroke-width="stroke"
    stroke="currentColor"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
    focusable="false"
  >
    <component :is="n.tag" v-for="(n, i) in nodes" :key="i" v-bind="n.attrs" />
  </svg>
</template>
