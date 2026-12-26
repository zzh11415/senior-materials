import { onBeforeUnmount, onMounted, ref, type Ref } from "vue";

/** 媒体查询响应式状态（用于触屏/悬停能力判定） */
export function useMediaQuery(query: string): Ref<boolean> {
  const matches = ref(false);
  let mql: MediaQueryList | null = null;
  let onChange: ((e: MediaQueryListEvent) => void) | null = null;

  onMounted(() => {
    mql = window.matchMedia(query);
    matches.value = mql.matches;
    onChange = (e) => (matches.value = e.matches);
    mql.addEventListener("change", onChange);
  });

  onBeforeUnmount(() => {
    if (mql && onChange) mql.removeEventListener("change", onChange);
    mql = null;
    onChange = null;
  });

  return matches;
}

export const useHasHover = () =>
  useMediaQuery("(hover: hover) and (pointer: fine)");
export const useIsMobile = () => useMediaQuery("(max-width: 640px)");
