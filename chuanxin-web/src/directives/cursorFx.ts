import type { Directive } from "vue";

/**
 * 「跟着鼠标走」的两个轻量指令（参考 GitHub 上的 Vue Bits / React Bits：
 * Magnet 磁吸按钮、SpotlightCard 聚光卡片；这里用零依赖的 CSS 变量 + rAF 实现）：
 *
 * - v-magnet（可传强度，默认 0.28）：指针在元素内时，元素朝指针轻移（最多 10px），
 *   位移写进 --cx-mag-x / --cx-mag-y；移出后变量归零，由组件 CSS 的 --cx-spring 弹回。
 * - v-spotlight：把指针在元素内的坐标写进 --cx-spot-x / --cx-spot-y 并切 .is-lit，
 *   由组件 CSS 画一条贴着面板边缘、跟着指针走的亮光。
 *
 * 只在有鼠标的精细指针设备上绑定；触屏与 prefers-reduced-motion: reduce 保持静止。
 * 触屏设备直接从 mounted 返回，不挂任何监听。
 */

const finePointer = () =>
  typeof window !== "undefined" &&
  typeof window.matchMedia === "function" &&
  window.matchMedia("(hover: hover) and (pointer: fine)").matches;

const reducedMotion = () =>
  typeof window.matchMedia === "function" &&
  window.matchMedia("(prefers-reduced-motion: reduce)").matches;

const magnetCleanups = new WeakMap<HTMLElement, () => void>();
const spotCleanups = new WeakMap<HTMLElement, () => void>();

export const vMagnet: Directive<HTMLElement, number | undefined> = {
  mounted(el, binding) {
    if (!finePointer()) return;

    const strength =
      typeof binding.value === "number" && binding.value > 0
        ? binding.value
        : 0.28;
    const LIMIT = 10; // 最大位移 px，避免按钮跑得太远、点不准
    const SLACK = 2; // 判定指针是否还在原按钮上时的容差
    let tx = 0;
    let ty = 0;
    let raf = 0;
    let active = false;

    const apply = () => {
      raf = 0;
      el.style.setProperty("--cx-mag-x", `${tx.toFixed(1)}px`);
      el.style.setProperty("--cx-mag-y", `${ty.toFixed(1)}px`);
    };
    const schedule = () => {
      if (!raf) raf = requestAnimationFrame(apply);
    };
    const unbind = () => {
      window.removeEventListener("pointermove", onMove);
      window.removeEventListener("pointerdown", onMove);
      window.removeEventListener("blur", stop);
      document.removeEventListener("pointerleave", stop);
    };
    const stop = () => {
      if (!active) return;
      active = false;
      unbind();
      el.classList.remove("is-magnet");
      tx = 0;
      ty = 0;
      schedule();
    };
    const onMove = (e: PointerEvent) => {
      if (e.pointerType === "touch" || reducedMotion()) {
        stop();
        return;
      }
      // 位移中的元素：用当前矩阵平移量把外框还原成「没位移时」的位置。
      // 指针是否还算在按钮上以还原后的外框判定——否则按钮一挪，边缘处的
      // 指针就掉出元素，磁吸会在「吸过去 / 弹回来」之间来回抖。
      const r = el.getBoundingClientRect();
      let ox = 0;
      let oy = 0;
      const t = getComputedStyle(el).transform;
      if (t && t !== "none") {
        try {
          const m = new DOMMatrixReadOnly(t);
          ox = m.m41;
          oy = m.m42;
        } catch {
          /* 没有 DOMMatrix 的环境：误差最多一个最大位移（10px） */
        }
      }
      const left = r.left - ox;
      const top = r.top - oy;
      const px = e.clientX;
      const py = e.clientY;
      if (
        px < left - SLACK ||
        px > left + r.width + SLACK ||
        py < top - SLACK ||
        py > top + r.height + SLACK
      ) {
        stop();
        return;
      }
      const dx = px - (left + r.width / 2);
      const dy = py - (top + r.height / 2);
      tx = Math.max(-LIMIT, Math.min(LIMIT, dx * strength));
      ty = Math.max(-LIMIT, Math.min(LIMIT, dy * strength));
      schedule();
    };
    const onEnter = (e: PointerEvent) => {
      if (e.pointerType === "touch" || reducedMotion() || active) return;
      active = true;
      el.classList.add("is-magnet");
      // 指针进来后改在 window 上追踪：按钮被磁吸挪开时事件仍然连续；
      // 指针离开原外框、移出文档或窗口失焦时再归零弹回。
      window.addEventListener("pointermove", onMove, { passive: true });
      window.addEventListener("pointerdown", onMove, { passive: true });
      window.addEventListener("blur", stop);
      document.addEventListener("pointerleave", stop);
      onMove(e);
    };

    el.addEventListener("pointerenter", onEnter);
    const cleanup = () => {
      if (active) {
        active = false;
        unbind();
      }
      cancelAnimationFrame(raf);
      raf = 0;
      el.classList.remove("is-magnet");
      el.style.removeProperty("--cx-mag-x");
      el.style.removeProperty("--cx-mag-y");
    };
    magnetCleanups.set(el, cleanup);
  },
  beforeUnmount(el) {
    magnetCleanups.get(el)?.();
    magnetCleanups.delete(el);
  },
};

export const vSpotlight: Directive<HTMLElement> = {
  mounted(el) {
    if (!finePointer()) return;

    let mx = 0;
    let my = 0;
    let raf = 0;

    const apply = () => {
      raf = 0;
      el.style.setProperty("--cx-spot-x", `${mx.toFixed(0)}px`);
      el.style.setProperty("--cx-spot-y", `${my.toFixed(0)}px`);
    };
    const onMove = (e: PointerEvent) => {
      if (e.pointerType === "touch" || reducedMotion()) return;
      const r = el.getBoundingClientRect();
      mx = e.clientX - r.left;
      my = e.clientY - r.top;
      if (!el.classList.contains("is-lit")) el.classList.add("is-lit");
      if (!raf) raf = requestAnimationFrame(apply);
    };
    const onLeave = () => {
      el.classList.remove("is-lit");
    };

    el.addEventListener("pointermove", onMove, { passive: true });
    el.addEventListener("pointerleave", onLeave);
    el.addEventListener("pointercancel", onLeave);
    spotCleanups.set(el, () => {
      el.removeEventListener("pointermove", onMove);
      el.removeEventListener("pointerleave", onLeave);
      el.removeEventListener("pointercancel", onLeave);
      cancelAnimationFrame(raf);
      el.classList.remove("is-lit");
      el.style.removeProperty("--cx-spot-x");
      el.style.removeProperty("--cx-spot-y");
    });
  },
  beforeUnmount(el) {
    spotCleanups.get(el)?.();
    spotCleanups.delete(el);
  },
};
