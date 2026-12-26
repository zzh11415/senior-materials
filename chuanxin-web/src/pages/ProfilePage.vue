<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import {
  changePassword,
  fetchProfile,
  updateProfile,
  uploadAvatar,
} from "@/api/profile";
import type { ProfileVO } from "@/types/api";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";
import CxButton from "@/components/ui/CxButton.vue";
import CxField from "@/components/ui/CxField.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import CxChip from "@/components/ui/CxChip.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import {
  AVATAR_EXT,
  MAX_AVATAR_SIZE,
  extOf,
  formatBytes,
  formatFull,
} from "@/utils/format";

const router = useRouter();
const user = useUserStore();
const toast = useToastStore();

const profile = ref<ProfileVO | null>(null);
const loading = ref(true);

const email = ref("");
const emailErr = ref("");
const savingEmail = ref(false);

const pwd = ref({ old: "", next: "", confirm: "" });
const pwdErr = ref<{ old?: string; next?: string; confirm?: string }>({});
const savingPwd = ref(false);

const avatarBusy = ref(false);
const avatarErr = ref("");

const roleLabel = computed(() =>
  profile.value?.role === "ROLE_ADMIN" ? "管理员" : "普通用户",
);
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

onMounted(async () => {
  try {
    const p = await fetchProfile();
    profile.value = p;
    email.value = p.email || "";
  } catch (e) {
    toast.error((e as { message?: string }).message || "资料加载失败");
  } finally {
    loading.value = false;
  }
});

async function saveEmail() {
  const v = email.value.trim();
  if (!v) {
    emailErr.value = "邮箱不能为空";
    return;
  }
  if (!EMAIL_RE.test(v)) {
    emailErr.value = "邮箱格式不正确";
    return;
  }
  emailErr.value = "";
  savingEmail.value = true;
  try {
    await updateProfile(v);
    if (profile.value) profile.value.email = v;
    toast.success("邮箱已更新");
    await user.refresh();
  } catch (e) {
    const err = e as { code?: number; message?: string };
    emailErr.value = err.message || "更新失败";
    toast.error(emailErr.value);
  } finally {
    savingEmail.value = false;
  }
}

async function onAvatar(e: Event) {
  const input = e.target as HTMLInputElement;
  const f = input.files?.[0];
  input.value = "";
  if (!f) return;
  const ext = extOf(f.name);
  if (!AVATAR_EXT.includes(ext)) {
    avatarErr.value = `不支持 .${ext || "?"}，可用：${AVATAR_EXT.join(" / ")}`;
    return;
  }
  if (f.size > MAX_AVATAR_SIZE) {
    avatarErr.value = `图片 ${formatBytes(f.size)}，超过 10MB 上限`;
    return;
  }
  avatarErr.value = "";
  avatarBusy.value = true;
  try {
    const res = await uploadAvatar(f);
    if (profile.value) profile.value.avatar = res.avatar;
    toast.success("头像已更新");
    await user.refresh();
  } catch (err) {
    const m = (err as { message?: string }).message || "头像上传失败";
    avatarErr.value = m;
    toast.error(m);
  } finally {
    avatarBusy.value = false;
  }
}

async function savePwd() {
  const e: { old?: string; next?: string; confirm?: string } = {};
  if (!pwd.value.old) e.old = "输入当前密码";
  if (pwd.value.next.length < 6) e.next = "新密码至少 6 位";
  if (pwd.value.next === pwd.value.old && pwd.value.old)
    e.next = "新密码不能和旧密码相同";
  if (pwd.value.confirm !== pwd.value.next) e.confirm = "两次输入不一致";
  pwdErr.value = e;
  if (Object.keys(e).length) return;

  savingPwd.value = true;
  try {
    await changePassword(pwd.value.old, pwd.value.next);
    pwd.value = { old: "", next: "", confirm: "" };
    toast.success("密码已修改");
  } catch (err) {
    const code = (err as { code?: number }).code;
    const msg = (err as { message?: string }).message || "修改失败";
    if (code === 4005 || /密码/.test(msg)) pwdErr.value = { old: msg };
    toast.error(msg);
  } finally {
    savingPwd.value = false;
  }
}

async function logout() {
  await user.logout();
  toast.info("已退出登录");
  await router.replace({ name: "login" });
}
</script>

<template>
  <div class="cx-profile">
    <div class="cx-container cx-narrow">
      <CxReveal>
        <p class="cx-eyebrow">Account</p>
        <h1 class="cx-profile__title">个人中心</h1>
      </CxReveal>

      <div v-if="loading" class="cx-profile__grid">
        <div
          v-for="i in 3"
          :key="i"
          class="cx-card"
          style="padding: var(--cx-s-6); min-height: 160px"
        >
          <CxSkeleton w="30%" h="14px" />
          <CxSkeleton w="70%" h="20px" />
          <CxSkeleton w="50%" h="14px" />
        </div>
      </div>

      <div v-else-if="profile" class="cx-profile__grid">
        <!-- 账号 -->
        <section class="cx-card cx-profile__card">
          <div class="cx-profile__id">
            <CxAvatar
              :name="profile.username"
              :src="profile.avatar"
              :size="64"
            />
            <div>
              <h2 class="cx-profile__name">{{ profile.username }}</h2>
              <div class="cx-row" style="margin-top: 6px">
                <CxChip
                  :label="roleLabel"
                  :tone="profile.role === 'ROLE_ADMIN' ? 'accent' : 'quiet'"
                />
                <span class="cx-muted" style="font-size: var(--cx-fs-micro)">
                  {{ formatFull(profile.createdAt) }} 注册
                </span>
              </div>
            </div>
          </div>
          <div class="cx-hr" style="margin: var(--cx-s-5) 0" />
          <div class="cx-row">
            <CxButton
              :to="{ name: 'my-materials' }"
              variant="secondary"
              size="sm"
              icon="folder"
              >我的上传</CxButton
            >
            <CxButton
              :to="{ name: 'upload' }"
              variant="ghost"
              size="sm"
              icon="upload"
              >上传资料</CxButton
            >
            <CxButton variant="ghost" size="sm" icon="logout" @click="logout"
              >退出登录</CxButton
            >
          </div>
        </section>

        <!-- 头像 -->
        <section class="cx-card cx-profile__card">
          <h3 class="cx-profile__sec">头像</h3>
          <p class="cx-profile__desc cx-muted">
            jpg / png / gif / webp / bmp，不超过 10MB。
          </p>
          <div class="cx-profile__av">
            <CxAvatar
              :name="profile.username"
              :src="profile.avatar"
              :size="52"
            />
            <label class="cx-btn cx-btn--secondary cx-btn--sm">
              <input
                class="cx-sr-only"
                type="file"
                :disabled="avatarBusy"
                @change="onAvatar"
              />
              <CxIcon
                :name="avatarBusy ? 'refresh' : 'image'"
                :size="16"
                :class="{ 'cx-btn__spin': avatarBusy }"
              />
              <span>{{ avatarBusy ? "上传中…" : "选择图片" }}</span>
            </label>
          </div>
          <p v-if="avatarErr" class="cx-field__hint cx-field__hint--error">
            <CxIcon name="alert" :size="14" /> {{ avatarErr }}
          </p>
        </section>

        <!-- 邮箱 -->
        <section class="cx-card cx-profile__card">
          <h3 class="cx-profile__sec">邮箱</h3>
          <p class="cx-profile__desc cx-muted">
            用于找回密码与验证码登录通知。
          </p>
          <div class="cx-profile__line">
            <CxField
              v-model="email"
              type="email"
              :error="emailErr"
              placeholder="you@example.com"
            />
            <CxButton
              variant="primary"
              :loading="savingEmail"
              icon="check"
              @click="saveEmail"
              >保存</CxButton
            >
          </div>
        </section>

        <!-- 密码 -->
        <section class="cx-card cx-profile__card">
          <h3 class="cx-profile__sec">修改密码</h3>
          <p class="cx-profile__desc cx-muted">改完需要重新登录一次。</p>
          <div class="cx-stack">
            <CxField
              v-model="pwd.old"
              type="password"
              label="当前密码"
              :error="pwdErr.old"
              autocomplete="current-password"
            />
            <CxField
              v-model="pwd.next"
              type="password"
              label="新密码"
              :error="pwdErr.next"
              autocomplete="new-password"
              hint="至少 6 位"
            />
            <CxField
              v-model="pwd.confirm"
              type="password"
              label="确认新密码"
              :error="pwdErr.confirm"
              autocomplete="new-password"
            />
          </div>
          <div
            class="cx-row"
            style="justify-content: flex-end; margin-top: var(--cx-s-4)"
          >
            <CxButton
              variant="secondary"
              :loading="savingPwd"
              icon="lock"
              @click="savePwd"
              >更新密码</CxButton
            >
          </div>
        </section>
      </div>

      <div v-else class="cx-card cx-profile__none">
        <p class="cx-muted">没有取到账号信息。</p>
        <CxButton
          variant="secondary"
          size="sm"
          icon="refresh"
          @click="router.go(0)"
          >重试</CxButton
        >
      </div>
    </div>
  </div>
</template>

<style scoped>
.cx-profile {
  padding: var(--cx-s-8) 0 var(--cx-s-9);
}
.cx-profile__title {
  font-size: clamp(36px, 4.6vw, 60px);
  margin-bottom: var(--cx-s-7);
}
.cx-profile__grid {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-profile__card {
  padding: var(--cx-s-6);
}
.cx-profile__id {
  display: flex;
  align-items: center;
  gap: var(--cx-s-4);
}
.cx-profile__name {
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
}
.cx-profile__sec {
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
}
.cx-profile__desc {
  font-size: var(--cx-fs-micro);
  margin: 4px 0 var(--cx-s-4);
}
.cx-profile__av {
  display: flex;
  align-items: center;
  gap: var(--cx-s-4);
}
.cx-profile__line {
  display: flex;
  align-items: flex-start;
  gap: var(--cx-s-3);
}
.cx-profile__line > :first-child {
  flex: 1 1 auto;
}
.cx-profile__none {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--cx-s-4);
  padding: var(--cx-s-7);
}

@media (max-width: 640px) {
  .cx-profile__card {
    padding: var(--cx-s-5) var(--cx-s-4);
  }
  .cx-profile__line {
    flex-direction: column;
  }
}
</style>
