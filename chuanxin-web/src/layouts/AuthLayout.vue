<script setup lang="ts">
import { ref, watch } from "vue";
import { RouterLink, RouterView, useRoute } from "vue-router";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxLogo from "@/components/ui/CxLogo.vue";
import CxAuthMascot from "@/components/auth/CxAuthMascot.vue";
import { useTheme } from "@/composables/useTheme";

const { theme, toggle } = useTheme();
const route = useRoute();

/**
 * 密码框获得焦点时，左侧插画里的猫闭眼。
 * 用 autocomplete 而不是 type="password" 判断，密码被切换成明文后仍是同一个输入框、仍然闭眼。
 */
const SECRET_SELECTOR =
  'input[type="password"], input[autocomplete="current-password"], input[autocomplete="new-password"]';
const eyesClosed = ref(false);

function isSecret(el: EventTarget | null) {
  return el instanceof HTMLInputElement && el.matches(SECRET_SELECTOR);
}

function onFocusIn(e: FocusEvent) {
  if (isSecret(e.target)) eyesClosed.value = true;
}

function onFocusOut(e: FocusEvent) {
  if (isSecret(e.relatedTarget)) {
    eyesClosed.value = true;
    return;
  }
  if (isSecret(e.target)) eyesClosed.value = false;
}

watch(
  () => route.fullPath,
  () => {
    eyesClosed.value = false;
  },
);
</script>

<template>
  <div class="cx-auth" @focusin="onFocusIn" @focusout="onFocusOut">
    <header class="cx-auth__top">
      <RouterLink class="cx-logo" :to="{ name: 'home' }">
        <CxLogo :size="18" />
      </RouterLink>
      <button
        class="cx-icon-btn"
        :aria-label="theme === 'dark' ? '切换到浅色' : '切换到深色'"
        @click="toggle"
      >
        <CxIcon :name="theme === 'dark' ? 'sun' : 'moon'" :size="18" />
      </button>
    </header>

    <main class="cx-auth__main">
      <aside class="cx-auth__stage">
        <div class="cx-auth__art">
          <CxAuthMascot :closed="eyesClosed" />
        </div>
      </aside>

      <div class="cx-auth__col">
        <RouterView v-slot="{ Component }">
          <Transition name="cx-page" mode="out-in">
            <component :is="Component" />
          </Transition>
        </RouterView>
      </div>
    </main>
  </div>
</template>

<style scoped>
.cx-auth {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--cx-page);
}
.cx-auth__top {
  width: 100%;
  max-width: 1184px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--cx-s-5) var(--cx-s-5) var(--cx-s-2);
}
.cx-logo {
  display: inline-flex;
  align-items: center;
  gap: var(--cx-s-2);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  font-size: 19px;
}
.cx-icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: var(--cx-ink-2);
  transition: background-color var(--cx-d-micro) var(--cx-ease);
}
.cx-icon-btn:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}

/* 两栏：左侧插画舞台固定在左，表单卡片在右 */
.cx-auth__main {
  flex: 1 1 auto;
  width: 100%;
  max-width: 1184px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 420px);
  align-content: center;
  align-items: start;
  gap: var(--cx-s-7);
  padding: var(--cx-s-3) var(--cx-s-5) var(--cx-s-7);
}

.cx-auth__stage {
  position: sticky;
  top: var(--cx-s-5);
  align-self: start;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: clamp(560px, 68vh, 656px);
  padding: var(--cx-s-6);
  border: 1px solid var(--cx-line);
  border-radius: var(--cx-r-3xl);
  background: linear-gradient(
    155deg,
    var(--cx-auth-stage-a) 0%,
    var(--cx-auth-stage-b) 100%
  );
  box-shadow: var(--cx-e-2);
  overflow: hidden;
  isolation: isolate;
}
/* 右上角淡淡的点阵纸，越往左下越淡 */
.cx-auth__stage::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  background-image: radial-gradient(
    var(--cx-auth-stage-dot) 1.2px,
    transparent 1.4px
  );
  background-size: 22px 22px;
  -webkit-mask-image: radial-gradient(
    85% 70% at 78% 18%,
    black 0%,
    transparent 72%
  );
  mask-image: radial-gradient(85% 70% at 78% 18%, black 0%, transparent 72%);
  pointer-events: none;
}

.cx-auth__art {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
}
.cx-auth__art :deep(.cx-mascot) {
  width: min(100%, 512px);
  height: auto;
}

.cx-auth__col {
  align-self: center;
  width: 100%;
  display: flex;
  justify-content: center;
}

/* 供子页面复用 */
:deep(.cx-auth-card) {
  width: 100%;
  max-width: 420px;
  background: var(--cx-surface);
  border: 1px solid var(--cx-line);
  border-radius: var(--cx-r-2xl);
  box-shadow: var(--cx-e-2);
  padding: var(--cx-s-7) var(--cx-s-6);
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-5);
}
:deep(.cx-auth-title) {
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  line-height: var(--cx-lh-snug);
}
:deep(.cx-auth-sub) {
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-3);
  margin-top: -8px;
}
:deep(.cx-auth-alt) {
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-3);
  text-align: center;
}
:deep(.cx-auth-alt a) {
  color: var(--cx-accent);
  font-weight: var(--cx-fw-strong);
}

/* 平板：单栏，插画缩成卡片上方的一条横幅 */
@media (max-width: 980px) {
  .cx-auth__main {
    grid-template-columns: minmax(0, 1fr);
    align-content: center;
    max-width: 640px;
    gap: var(--cx-s-5);
    padding-top: var(--cx-s-2);
  }
  .cx-auth__stage {
    position: static;
    min-height: 0;
    padding: var(--cx-s-5);
    border-radius: var(--cx-r-2xl);
  }
  .cx-auth__art :deep(.cx-mascot) {
    width: min(280px, 58vw);
  }
  .cx-auth__col {
    align-self: start;
  }
}

/* 手机：只留一只猫 */
@media (max-width: 600px) {
  .cx-auth__top {
    padding: var(--cx-s-4) var(--cx-s-4) var(--cx-s-1);
  }
  .cx-auth__main {
    padding: var(--cx-s-2) var(--cx-s-4) var(--cx-s-7);
    gap: var(--cx-s-4);
  }
  .cx-auth__stage {
    padding: var(--cx-s-4) var(--cx-s-3) var(--cx-s-3);
    border-radius: var(--cx-r-xl);
  }
  .cx-auth__art :deep(.cx-mascot) {
    width: min(248px, 76vw);
  }
  :deep(.cx-auth-card) {
    padding: var(--cx-s-6) var(--cx-s-5);
    border-radius: var(--cx-r-xl);
  }
}
</style>
