<script setup lang="ts">
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";
import { parseLockSeconds, useCooldown } from "@/composables/useCooldown";
import CxField from "@/components/ui/CxField.vue";
import CxButton from "@/components/ui/CxButton.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxReveal from "@/components/motion/CxReveal.vue";

const route = useRoute();
const router = useRouter();
const user = useUserStore();
const toast = useToastStore();
const lock = useCooldown();

const username = ref("");
const password = ref("");
const showPwd = ref(false);
const busy = ref(false);
const err = ref("");

const canSubmit = computed(
  () => !!username.value.trim() && !!password.value && !busy.value,
);

async function submit() {
  if (!canSubmit.value || lock.active.value) return;
  busy.value = true;
  err.value = "";
  try {
    await user.login(username.value.trim(), password.value);
    toast.success(`欢迎回来，${user.displayName()}`);
    const redirect =
      typeof route.query.redirect === "string" ? route.query.redirect : "/";
    await router.replace(redirect);
  } catch (e) {
    const ae = e as { code?: number; message?: string };
    if (ae.code === 429) {
      const s = parseLockSeconds(ae.message || "");
      if (s > 0) lock.start(s);
    }
    err.value = ae.message || "登录失败，请稍后再试";
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <CxReveal class="cx-auth-card" tag="div">
    <h1 class="cx-auth-title">登录传薪</h1>
    <p class="cx-auth-sub">继续你上传的资料，和还没看完的讨论。</p>

    <CxField
      v-model="username"
      label="用户名"
      placeholder="学号或自定义用户名"
      autocomplete="username"
      @enter="submit"
    />
    <CxField
      v-model="password"
      label="密码"
      :type="showPwd ? 'text' : 'password'"
      placeholder="输入密码"
      autocomplete="current-password"
      @enter="submit"
    >
      <template #tail>
        <button
          type="button"
          class="cx-pwd-toggle"
          :aria-label="showPwd ? '隐藏密码' : '显示密码'"
          :aria-pressed="showPwd"
          @mousedown.prevent
          @click="showPwd = !showPwd"
        >
          <CxIcon :name="showPwd ? 'eye-off' : 'eye'" :size="17" />
        </button>
      </template>
    </CxField>

    <p v-if="err" class="cx-field__hint cx-field__hint--error">
      <CxIcon name="alert" :size="14" style="vertical-align: -2px" /> {{ err }}
    </p>
    <p v-else-if="lock.active.value" class="cx-field__hint">
      账号已锁定，{{ lock.remaining.value }} 秒后可重试
    </p>

    <CxButton
      variant="primary"
      size="lg"
      block
      :loading="busy"
      :disabled="!canSubmit || lock.active.value"
      @click="submit"
    >
      {{ lock.active.value ? `请 ${lock.remaining.value} 秒后再试` : "登录" }}
    </CxButton>

    <p class="cx-auth-alt">
      还没有账号？<RouterLink :to="{ name: 'register' }">注册一个</RouterLink>
      ·
      <RouterLink :to="{ name: 'forgot' }">忘记密码</RouterLink>
    </p>
  </CxReveal>
</template>

<style scoped>
.cx-pwd-toggle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  color: var(--cx-ink-3);
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-pwd-toggle:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}
.cx-pwd-toggle:focus-visible {
  outline: 2px solid var(--cx-accent);
  outline-offset: 1px;
}
/* 给右侧的明文切换按钮让出位置，长密码不会压到图标下面 */
.cx-auth-card :deep(.cx-input-wrap:has(.cx-input-wrap__tail) .cx-input) {
  padding-right: 44px;
}
</style>
