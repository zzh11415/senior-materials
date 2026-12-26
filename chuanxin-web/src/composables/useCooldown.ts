import { onBeforeUnmount, ref } from "vue";

/**
 * 冷却 / 锁定倒计时（验证码 60s、登录锁定 429）
 * 单一 timer，卸载即清理
 */
export function useCooldown() {
  const remaining = ref(0);
  const active = ref(false);
  let timer: ReturnType<typeof setInterval> | null = null;

  function start(seconds: number) {
    stop();
    remaining.value = Math.max(0, Math.ceil(seconds));
    active.value = remaining.value > 0;
    if (!active.value) return;
    timer = setInterval(() => {
      remaining.value -= 1;
      if (remaining.value <= 0) stop();
    }, 1000);
  }

  function stop() {
    if (timer) {
      clearInterval(timer);
      timer = null;
    }
    remaining.value = 0;
    active.value = false;
  }

  onBeforeUnmount(stop);

  return { remaining, active, start, stop };
}

/** 从后端 message 中解析秒数，例如「账号已锁定，899 秒后再试」 */
export function parseLockSeconds(message: string): number {
  const m = /(\d+)\s*秒/.exec(message || "");
  return m ? Number(m[1]) : 0;
}
