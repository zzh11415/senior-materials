<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { resetPassword, sendEmailCode } from "@/api/auth";
import { useToastStore } from "@/stores/toast";
import { useCooldown } from "@/composables/useCooldown";
import CxField from "@/components/ui/CxField.vue";
import CxButton from "@/components/ui/CxButton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import type { ApiError } from "@/api/http";

const router = useRouter();
const toast = useToastStore();
const cooldown = useCooldown();

const email = ref("");
const code = ref("");
const password = ref("");
const errors = ref<Record<string, string>>({});
const busy = ref(false);

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

async function sendCode() {
  if (cooldown.active.value) return;
  if (!EMAIL_RE.test(email.value.trim())) {
    errors.value = { email: "先填写有效的邮箱" };
    return;
  }
  try {
    const res = await sendEmailCode({
      email: email.value.trim(),
      scene: "reset",
    });
    cooldown.start(60);
    toast.success("重置验证码已发送");
    if (res.devCode) {
      code.value = res.devCode;
      toast.info(`开发模式验证码：${res.devCode}（已自动填入）`);
    }
  } catch (err) {
    const ae = err as ApiError;
    if (ae.code === 4007) errors.value = { email: ae.message };
    else toast.error(ae.message || "发送失败");
  }
}

async function submit() {
  if (busy.value) return;
  const e: Record<string, string> = {};
  if (!EMAIL_RE.test(email.value.trim())) e.email = "请输入有效的邮箱地址";
  if (!/^\d{6}$/.test(code.value.trim())) e.code = "验证码为 6 位数字";
  if (password.value.length < 6 || password.value.length > 20)
    e.password = "新密码长度 6–20 位";
  errors.value = e;
  if (Object.keys(e).length) return;

  busy.value = true;
  try {
    await resetPassword({
      email: email.value.trim(),
      code: code.value.trim(),
      newPassword: password.value,
    });
    toast.success("密码已重置，请用新密码登录");
    await router.replace({ name: "login" });
  } catch (err) {
    toast.error((err as ApiError).message || "重置失败");
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <CxReveal tag="div" class="cx-auth-card">
    <h1 class="cx-auth-title">找回密码</h1>
    <p class="cx-auth-sub">验证注册邮箱后设置新密码。</p>

    <CxField
      v-model="email"
      label="注册邮箱"
      placeholder="账号绑定的邮箱"
      :error="errors.email"
      autocomplete="email"
    />

    <CxField
      v-model="code"
      label="验证码"
      placeholder="6 位数字"
      :error="errors.code"
      hint="5 分钟内有效"
    >
      <template #tail>
        <CxButton
          size="sm"
          variant="ghost"
          :disabled="cooldown.active.value"
          @click="sendCode"
        >
          {{
            cooldown.active.value
              ? `${cooldown.remaining.value}s`
              : "发送验证码"
          }}
        </CxButton>
      </template>
    </CxField>

    <CxField
      v-model="password"
      label="新密码"
      type="password"
      placeholder="6–20 位"
      :error="errors.password"
      autocomplete="new-password"
    />

    <CxButton variant="primary" size="lg" block :loading="busy" @click="submit"
      >重置密码</CxButton
    >

    <p class="cx-auth-alt">
      <RouterLink :to="{ name: 'login' }">返回登录</RouterLink>
    </p>
  </CxReveal>
</template>
