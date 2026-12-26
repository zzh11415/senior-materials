import { defineStore } from "pinia";
import { ref } from "vue";

/* ============================================================
   全局提示（顶部玻璃 toast，同类型合并，自动收起）
   ============================================================ */

export type ToastKind = "success" | "error" | "info";

export interface ToastItem {
  id: number;
  kind: ToastKind;
  text: string;
}

const LIFETIME = 4000;

export const useToastStore = defineStore("toast", () => {
  const items = ref<ToastItem[]>([]);
  let seq = 0;
  const timers = new Map<number, ReturnType<typeof setTimeout>>();

  function push(kind: ToastKind, text: string): number {
    // 合并：同类型同文案不重复出现
    const dup = items.value.find((t) => t.kind === kind && t.text === text);
    if (dup) return dup.id;

    const id = ++seq;
    items.value.push({ id, kind, text });
    timers.set(
      id,
      setTimeout(() => remove(id), LIFETIME),
    );
    return id;
  }

  function remove(id: number): void {
    const timer = timers.get(id);
    if (timer) {
      clearTimeout(timer);
      timers.delete(id);
    }
    const idx = items.value.findIndex((t) => t.id === id);
    if (idx >= 0) items.value.splice(idx, 1);
  }

  const success = (text: string) => push("success", text);
  const error = (text: string) => push("error", text);
  const info = (text: string) => push("info", text);

  function dispose(): void {
    timers.forEach((t) => clearTimeout(t));
    timers.clear();
    items.value = [];
  }

  return { items, push, remove, success, error, info, dispose };
});
