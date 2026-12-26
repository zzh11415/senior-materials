import { onBeforeUnmount, onMounted, ref } from "vue";

export type Theme = "light" | "dark";

const KEY = "cx-theme";

function stored(): Theme | null {
  try {
    const s = localStorage.getItem(KEY);
    if (s === "dark" || s === "light") return s;
  } catch {
    /* 隐私模式下忽略 */
  }
  return null;
}

function systemTheme(): Theme {
  return window.matchMedia("(prefers-color-scheme: dark)").matches
    ? "dark"
    : "light";
}

/** 全站单例主题：未手动选过就跟随系统偏好，选过就记住 */
const theme = ref<Theme>(stored() ?? systemTheme());
let initialized = false;

function apply(next: Theme) {
  theme.value = next;
  const root = document.documentElement;
  root.setAttribute("data-theme", next);
  root.style.colorScheme = next;
  const meta = document.querySelector('meta[name="theme-color"]');
  if (meta)
    meta.setAttribute("content", next === "dark" ? "#000000" : "#F5F5F7");
}

export function useTheme() {
  onMounted(() => {
    if (initialized) return;
    initialized = true;
    apply(theme.value);
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    const onSystemChange = (e: MediaQueryListEvent) => {
      // 只有用户没手动选过时，系统切换才继续生效
      if (stored() === null) apply(e.matches ? "dark" : "light");
    };
    mq.addEventListener("change", onSystemChange);
    onBeforeUnmount(() => mq.removeEventListener("change", onSystemChange));
  });

  function toggle() {
    const next: Theme = theme.value === "dark" ? "light" : "dark";
    try {
      localStorage.setItem(KEY, next);
    } catch {
      /* ignore */
    }
    apply(next);
  }

  return { theme, toggle, set: apply };
}
