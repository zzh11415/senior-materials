import { defineStore } from "pinia";
import { computed, ref } from "vue";
import * as authApi from "@/api/auth";
import type { Role, UserVO } from "@/types/api";

/* ============================================================
   登录态（接口契约 §9.1 / §9.2）
   - 启动时 probe() 探测会话（同时拿到 XSRF-TOKEN）
   - 登录成功后必须再取一次 /api/me（登录接口不返回用户体）
   ============================================================ */

export const useUserStore = defineStore("user", () => {
  const user = ref<UserVO | null>(null);
  const ready = ref(false);
  const pending = ref<Promise<UserVO | null> | null>(null);

  const isLogin = (): boolean => user.value !== null;
  const isAdminRole = (): boolean =>
    user.value?.role === ("ROLE_ADMIN" as Role);
  const displayName = (): string => user.value?.username ?? "";

  /** 模板用：登录态 */
  const isLoggedIn = computed(() => user.value !== null);
  /** 模板用：是否管理员 */
  const isAdmin = computed(() => user.value?.role === ("ROLE_ADMIN" as Role));

  /** 探测当前会话；并发调用共享同一个请求 */
  async function probe(force = false): Promise<UserVO | null> {
    if (!force && ready.value) return user.value;
    if (!force && pending.value) return pending.value;
    const task = authApi.fetchMe().then((me) => {
      user.value = me;
      ready.value = true;
      pending.value = null;
      return me;
    });
    pending.value = task;
    return task;
  }

  async function login(username: string, password: string): Promise<UserVO> {
    await authApi.login(username, password);
    const me = await probe(true);
    if (!me) throw new Error("登录状态获取失败，请重试");
    return me;
  }

  async function logout(): Promise<void> {
    try {
      await authApi.logout();
    } finally {
      clear();
    }
  }

  function clear(): void {
    user.value = null;
    ready.value = true;
  }

  /** 头像等本地变更后再取一次 */
  async function refresh(): Promise<void> {
    await probe(true);
  }

  return {
    user,
    ready,
    isLogin,
    isLoggedIn,
    isAdminRole,
    isAdmin,
    displayName,
    probe,
    login,
    logout,
    clear,
    refresh,
  };
});
