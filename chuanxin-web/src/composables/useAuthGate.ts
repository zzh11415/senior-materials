import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";

/* ============================================================
   需要登录的动作统一入口：未登录 → 提示 + 跳登录（带回跳）
   ============================================================ */
export function useAuthGate() {
  const user = useUserStore();
  const toast = useToastStore();
  const router = useRouter();
  const route = useRoute();

  function require(hint = "这个操作需要登录"): boolean {
    if (user.isLoggedIn) return true;
    toast.info(hint);
    const from = route.fullPath;
    void router.push({
      name: "login",
      query: from && from !== "/" ? { redirect: from } : {},
    });
    return false;
  }

  return { require };
}
