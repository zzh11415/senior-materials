import { onBeforeUnmount, ref, type Ref } from "vue";

/**
 * 进入视口一次性触发（替代裸 onscroll / setInterval 轮询）
 * 支持 ref、getter、或选择器字符串
 */
export function useInView(
  target: Ref<HTMLElement | null> | (() => HTMLElement | null) | string,
  options: { rootMargin?: string; threshold?: number } = {},
): { inView: Ref<boolean>; el: Ref<HTMLElement | null> } {
  const el = ref<HTMLElement | null>(null);
  const inView = ref(false);
  const { rootMargin = "0px 0px -12% 0px", threshold = 0.12 } = options;

  let observer: IntersectionObserver | null = null;

  function attach() {
    const node = resolve();
    if (!node || observer) return;
    el.value = node;
    observer = new IntersectionObserver(
      (entries) => {
        for (const entry of entries) {
          if (entry.isIntersecting) {
            inView.value = true;
            observer?.unobserve(entry.target);
          }
        }
      },
      { rootMargin, threshold },
    );
    observer.observe(node);
  }

  function resolve(): HTMLElement | null {
    if (typeof target === "string")
      return document.querySelector<HTMLElement>(target);
    if (typeof target === "function") return target();
    return target.value;
  }

  requestAnimationFrame(attach);

  onBeforeUnmount(() => {
    observer?.disconnect();
    observer = null;
  });

  return { inView, el };
}
