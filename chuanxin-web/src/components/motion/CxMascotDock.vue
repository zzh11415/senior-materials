<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import CxIcon from "../ui/CxIcon.vue";
import CxEyeMascot from "./CxEyeMascot.vue";

/**
 * 左下角的小薪工位。
 *
 * 上一版给"墙"上了所在分区的颜色，结果深色主题下它变成一块深绿板浮在中性灰底上，
 * 而且永远有一角被视口切断——用户两次都判它"不协调"。
 * 这版把颜色收回中性面（永远同一套 surface / line-2 / shadow-lg），只保留两件事：
 * - 小薪从**视口下沿**探出半张脸（屏幕底边就是它靠的那道墙，不需要再画一块）
 * - 头顶一枚常驻说明条，写当前压在这个角上的分区给的 data-tip（换分区＝换文案，不换配色）
 * 滚动 700px 后说明条右边多一枚 ↑，整块可点回顶——上一版把 tip 整句换成
 * “点我回到顶部”，结果除了首屏以外永远只看到这一句，分区的语境全丢了。
 */
const props = withDefaults(
  defineProps<{ visible?: boolean; far?: boolean }>(),
  { visible: true, far: false },
);

const tip = ref("");
const hovered = ref(false);

let io: IntersectionObserver | null = null;
let active: Element | null = null;

function sync() {
  tip.value = active ? ((active as HTMLElement).dataset.tip ?? "") : "";
}

onMounted(() => {
  const sections = Array.from(
    document.querySelectorAll<HTMLElement>("[data-tip]"),
  );
  if (!sections.length) return;
  io = new IntersectionObserver(
    (entries) => {
      // 取"底边最靠下"的那个交叉分区——它才是真正压住左下角的那块
      let best: Element | null = null;
      let bestBottom = -Infinity;
      for (const e of entries) {
        if (!e.isIntersecting) continue;
        const b = e.boundingClientRect.bottom;
        if (b >= bestBottom) {
          bestBottom = b;
          best = e.target;
        }
      }
      if (best && best !== active) {
        active = best;
        sync();
      }
    },
    // 只关心视口底部 12% 这一条带
    { rootMargin: "-88% 0px 0px 0px", threshold: 0 },
  );
  for (const s of sections) io.observe(s);
  // 初始态：直接问第一个分区
  active = sections[0]!;
  sync();
});

onBeforeUnmount(() => io?.disconnect());

const showTip = computed(() => tip.value);
/** 没得说就别占地方 */
const mounted = computed(() => props.visible && showTip.value !== "");

function onDockClick() {
  if (!props.far) return;
  window.scrollTo({ top: 0, behavior: "smooth" });
}
</script>

<template>
  <Transition name="cx-dock">
    <div
      v-if="mounted"
      class="cx-dock"
      :class="{ 'is-hover': hovered, 'is-topper': far }"
      :role="far ? 'button' : undefined"
      :aria-label="far ? '回到顶部' : undefined"
      :tabindex="far ? 0 : undefined"
      @pointerenter="hovered = true"
      @pointerleave="hovered = false"
      @click="onDockClick"
      @keydown.enter.prevent="onDockClick"
    >
      <!-- 说明条：配色永远中性，只有字在换；够远时右侧多一枚 ↑ -->
      <div class="cx-dock__say">
        <span class="cx-dock__nub" aria-hidden="true" />
        <p>{{ showTip }}</p>
        <span v-if="far" class="cx-dock__up" aria-hidden="true">
          <CxIcon name="chevron-up" :size="13" />
        </span>
      </div>

      <!-- 半张脸：屏幕下沿就是它靠着的那道墙 -->
      <div class="cx-dock__head">
        <CxEyeMascot
          :size="92"
          mood="curious"
          label="小薪从屏幕下沿探出半个头"
        />
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.cx-dock {
  position: fixed;
  left: var(--cx-s-5);
  bottom: 0;
  z-index: var(--cx-z-rail);
  width: 244px;
  height: 140px;
  pointer-events: auto;
}

/* ---------- 说明条 ---------- */
.cx-dock__say {
  position: absolute;
  left: 0;
  bottom: 84px;
  display: flex;
  align-items: center;
  gap: 8px;
  max-width: 244px;
  padding: 7px 12px;
  border: 1px solid var(--cx-line-2);
  border-radius: var(--cx-r-md);
  background: var(--cx-surface);
  box-shadow: var(--cx-shadow-lg);
  transition:
    border-color var(--cx-d-micro) var(--cx-ease),
    transform var(--cx-d-base) var(--cx-ease-spring);
}
.cx-dock__say p {
  margin: 0;
  font-size: 12.5px;
  line-height: 1.45;
  color: var(--cx-ink-2);
}
.cx-dock.is-hover .cx-dock__say {
  border-color: var(--cx-accent-soft);
  transform: translateY(-4px);
}
/* 指向小薪的那个小方块：得真的碰到头，否则“谁在说话”就断了 */
.cx-dock__nub {
  position: absolute;
  left: 38px;
  bottom: -6px;
  width: 10px;
  height: 10px;
  transform: rotate(45deg);
  background: var(--cx-surface);
  border-right: 1px solid var(--cx-line-2);
  border-bottom: 1px solid var(--cx-line-2);
}
/* 回顶徽标：只占 20px，不抢说明条的位置 */
.cx-dock__up {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 20px;
  height: 20px;
  border-radius: var(--cx-r-full);
  background: var(--cx-surface-3);
  color: var(--cx-ink-2);
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-spring);
}
.cx-dock.is-topper.is-hover .cx-dock__up {
  background: var(--cx-accent);
  color: #fff;
  transform: translateY(-2px);
}

/* ---------- 小薪：沉进视口下沿 22px，被屏幕沿切掉半张脸 ---------- */
.cx-dock__head {
  position: absolute;
  left: 0;
  bottom: -22px;
  z-index: 1;
  transition: transform var(--cx-d-base) var(--cx-ease-spring);
  will-change: transform;
}
.cx-dock.is-hover .cx-dock__head {
  transform: translateY(-8px);
}
.cx-dock.is-topper {
  cursor: pointer;
}
.cx-dock.is-topper:focus-visible {
  outline: 2px solid var(--cx-accent);
  outline-offset: 4px;
  border-radius: var(--cx-r-lg);
}

/* 进离场：整块从角上滑出来 */
.cx-dock-enter-active,
.cx-dock-leave-active {
  transition:
    opacity var(--cx-d-base) var(--cx-ease),
    transform var(--cx-d-base) var(--cx-ease-spring);
}
.cx-dock-enter-from,
.cx-dock-leave-to {
  opacity: 0;
  transform: translate3d(-24px, 40%, 0);
}

@media (max-width: 700px) {
  .cx-dock {
    transform: scale(0.82);
    transform-origin: 0 100%;
    left: var(--cx-s-3);
  }
  .cx-dock__say {
    max-width: 200px;
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-dock__head,
  .cx-dock__say {
    transition-duration: 1ms;
  }
  .cx-dock-enter-active,
  .cx-dock-leave-active {
    transition-duration: 1ms;
  }
}
</style>
