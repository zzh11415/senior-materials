<script setup lang="ts">
import { computed } from "vue";
import CxIcon from "./CxIcon.vue";

type Variant = "primary" | "secondary" | "ghost" | "danger" | "link";
type Size = "sm" | "md" | "lg";

const props = withDefaults(
  defineProps<{
    variant?: Variant;
    size?: Size;
    to?: string | Record<string, unknown>;
    href?: string;
    external?: boolean;
    type?: "button" | "submit" | "reset";
    loading?: boolean;
    disabled?: boolean;
    icon?: string;
    iconRight?: string;
    block?: boolean;
  }>(),
  {
    variant: "secondary",
    size: "md",
    type: "button",
    loading: false,
    disabled: false,
    block: false,
  },
);

const off = computed(() => props.disabled || props.loading);

const tag = computed(() =>
  props.to ? "router-link" : props.href ? "a" : "button",
);

const binding = computed(() => {
  if (props.to) return { to: props.to };
  if (props.href) {
    return {
      href: props.href,
      target: props.external ? "_blank" : undefined,
      rel: props.external ? "noreferrer noopener" : undefined,
    };
  }
  return { type: props.type, disabled: off.value || undefined };
});

const icoSize = computed(() =>
  props.size === "lg" ? 19 : props.size === "sm" ? 15 : 17,
);

/**
 * 图标在悬停时的动作类型。文字按钮按下去只是变色，但带图标的按钮
 * 应该先动一下图标——“看这份 →”就是这套手感，这里把它推广到全站按钮。
 * 未列入的图标不随悬停位移（避免「眼睛」「锁」这类图标被推歪）。
 */
const ICON_MOTION: Record<string, string> = {
  "arrow-right": "nudge",
  "chevron-right": "nudge",
  "arrow-up-right": "nudge",
  send: "nudge",
  external: "nudge",
  upload: "lift",
  download: "sink",
  plus: "twist",
  sort: "twist",
  check: "pop",
  shield: "pop",
  star: "pop",
  heart: "pop",
  sparkles: "pop",
  award: "pop",
};
function motionOf(name?: string) {
  return (name && ICON_MOTION[name]) || "";
}
</script>

<template>
  <component
    :is="tag"
    v-bind="binding"
    :class="[
      'cx-btn',
      `cx-btn--${variant}`,
      `cx-btn--${size}`,
      { 'cx-btn--block': block, 'cx-btn--off': off },
    ]"
    :aria-disabled="off && tag !== 'button' ? true : undefined"
  >
    <span class="cx-btn__in">
      <CxIcon
        v-if="loading"
        name="refresh"
        :size="icoSize"
        class="cx-btn__spin"
      />
      <CxIcon
        v-else-if="icon"
        :name="icon"
        :size="icoSize"
        :class="['cx-btn__ico', motionOf(icon) && `is-${motionOf(icon)}`]"
      />
      <slot />
      <CxIcon
        v-if="iconRight && !loading"
        :name="iconRight"
        :size="icoSize"
        :class="[
          'cx-btn__ico',
          motionOf(iconRight) && `is-${motionOf(iconRight)}`,
        ]"
      />
    </span>
  </component>
</template>
