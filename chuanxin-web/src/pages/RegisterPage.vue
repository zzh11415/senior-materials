<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useToastStore } from "@/stores/toast";
import { useCooldown } from "@/composables/useCooldown";
import { useUserStore } from "@/stores/user";
import { register, sendEmailCode } from "@/api/auth";
import CxField from "@/components/ui/CxField.vue";
import CxButton from "@/components/ui/CxButton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import type { ApiError } from "@/api/http";

const router = useRouter();
const toast = useToastStore();
const user = useUserStore();
const cooldown = useCooldown();

const form = ref({
  username: "",
  password: "",
  confirm: "",
  email: "",
  emailCode: "",
});
const busy = ref(false);
const errors = ref<Record<string, string>>({});

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const USER_RE = /^[\w\u4e00-\u9fa5]{2,20}$/;

function validate(): boolean {
  const e: Record<string, string> = {};
  const f = form.value;
  if (!USER_RE.test(f.username.trim()))
    e.username = "用户名 2–20 位，可为字母、数字、下划线或中文";
  if (f.password.length < 6 || f.password.length > 20)
    e.password = "密码长度 6–20 位";
  if (f.password !== f.confirm) e.confirm = "两次输入的密码不一致";
  if (!EMAIL_RE.test(f.email.trim())) e.email = "请输入有效的邮箱地址";
  errors.value = e;
  return Object.keys(e).length === 0;
}

async function sendCode() {
  if (cooldown.active.value) return;
  if (!EMAIL_RE.test(form.value.email.trim())) {
    errors.value = { ...errors.value, email: "先填写正确的邮箱" };
    return;
  }
  try {
    const res = await sendEmailCode({
      email: form.value.email.trim(),
      scene: "register",
    });
    cooldown.start(60);
    toast.success("验证码已发送，5 分钟内有效");
    if (res.devCode) {
      form.value.emailCode = res.devCode;
      toast.info(`开发模式验证码：${res.devCode}（已自动填入）`);
    }
  } catch (err) {
    toast.error((err as ApiError).message || "验证码发送失败");
  }
}

async function submit() {
  if (busy.value) return;
  if (!validate()) return;
  busy.value = true;
  try {
    await register({
      username: form.value.username.trim(),
      password: form.value.password,
      email: form.value.email.trim(),
      emailCode: form.value.emailCode.trim(),
    });
    toast.success("注册成功，正在登录…");
    await user.login(form.value.username.trim(), form.value.password);
    await router.replace({ name: "home" });
  } catch (err) {
    const ae = err as ApiError;
    if (ae.code === 429) toast.error(ae.message || "操作过于频繁，请稍后再试");
    else if (ae.code === 4002)
      errors.value = { ...errors.value, email: ae.message };
    else if (/验证码/.test(ae.message || ""))
      errors.value = { ...errors.value, emailCode: ae.message };
    else toast.error(ae.message || "注册失败");
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <CxReveal tag="div" class="cx-auth-card">
    <h1 class="cx-auth-title">创建账号</h1>
    <p class="cx-auth-sub">注册后即可上传资料、参与讨论。</p>

    <CxField
      v-model="form.username"
      label="用户名"
      placeholder="2–20 位，支持中文"
      :error="errors.username"
      autocomplete="username"
    />
    <CxField
      v-model="form.password"
      label="密码"
      type="password"
      placeholder="6–20 位"
      :error="errors.password"
      autocomplete="new-password"
    />
    <CxField
      v-model="form.confirm"
      label="确认密码"
      type="password"
      placeholder="再输入一次"
      :error="errors.confirm"
      autocomplete="new-password"
    />
    <CxField
      v-model="form.email"
      label="邮箱"
      placeholder="用于找回密码"
      :error="errors.email"
      autocomplete="email"
    />

    <CxField
      v-model="form.emailCode"
      label="邮箱验证码"
      placeholder="6 位数字"
      :error="errors.emailCode"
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

    <CxButton variant="primary" size="lg" block :loading="busy" @click="submit"
      >注册</CxButton
    >

    <p class="cx-auth-alt">
      已有账号？<RouterLink :to="{ name: 'login' }">直接登录</RouterLink>
    </p>
  </CxReveal>
</template>
