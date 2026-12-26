<script setup lang="ts">
import { RouterLink, RouterView, useRoute } from "vue-router";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxLogo from "@/components/ui/CxLogo.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import { useUserStore } from "@/stores/user";
import { useTheme } from "@/composables/useTheme";

const route = useRoute();
const user = useUserStore();
const { theme, toggle } = useTheme();

const NAV = [
  { name: "admin-dashboard", label: "数据看板", icon: "gauge" },
  { name: "admin-materials", label: "资料审核", icon: "shield" },
  { name: "admin-courses", label: "课程管理", icon: "book" },
] as const;

const active = () => String(route.name ?? "");
</script>

<template>
  <div class="cx-admin">
    <aside class="cx-admin__side cx-glass">
      <RouterLink class="cx-logo" :to="{ name: 'home' }">
        <CxLogo :size="17" :word="false" />
        <span>传薪 · 后台</span>
      </RouterLink>

      <nav class="cx-admin__nav">
        <RouterLink
          v-for="n in NAV"
          :key="n.name"
          :to="{ name: n.name }"
          :class="['cx-admin__link', { 'is-active': active() === n.name }]"
        >
          <CxIcon :name="n.icon" :size="18" />
          {{ n.label }}
        </RouterLink>
      </nav>

      <div class="cx-admin__foot">
        <RouterLink class="cx-admin__link" :to="{ name: 'home' }">
          <CxIcon name="arrow-left" :size="18" /> 返回前台
        </RouterLink>
        <div class="cx-admin__me">
          <CxAvatar
            :name="user.displayName()"
            :src="user.user?.avatar"
            :size="28"
          />
          <span class="cx-admin__me-name">{{ user.displayName() }}</span>
          <button
            class="cx-icon-btn"
            :aria-label="theme === 'dark' ? '浅色' : '深色'"
            @click="toggle"
          >
            <CxIcon :name="theme === 'dark' ? 'sun' : 'moon'" :size="16" />
          </button>
        </div>
      </div>
    </aside>

    <main class="cx-admin__main">
      <RouterView v-slot="{ Component }">
        <Transition name="cx-page" mode="out-in">
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>
  </div>
</template>

<style scoped>
.cx-admin {
  display: grid;
  grid-template-columns: 232px 1fr;
  min-height: 100vh;
}
.cx-admin__side {
  position: sticky;
  top: 0;
  height: 100vh;
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-6);
  padding: var(--cx-s-5) var(--cx-s-4);
  border-right: 0.5px solid var(--cx-line);
}
.cx-logo {
  display: inline-flex;
  align-items: center;
  gap: var(--cx-s-2);
  font-weight: var(--cx-fw-hero);
  font-size: 17px;
  letter-spacing: var(--cx-ls-hero);
  padding-left: var(--cx-s-2);
}
.cx-admin__nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1 1 auto;
}
.cx-admin__link {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  padding: 10px 12px;
  border-radius: var(--cx-r-md);
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-admin__link:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}
.cx-admin__link.is-active {
  background: var(--cx-ink);
  color: var(--cx-page);
}
.cx-admin__foot {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
  border-top: 0.5px solid var(--cx-line);
  padding-top: var(--cx-s-4);
}
.cx-admin__me {
  display: flex;
  align-items: center;
  gap: var(--cx-s-2);
  padding-left: var(--cx-s-2);
}
.cx-admin__me-name {
  flex: 1 1 auto;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: var(--cx-ink-2);
}
.cx-icon-btn:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}
.cx-admin__main {
  padding: var(--cx-s-6) var(--cx-s-7) var(--cx-s-9);
  min-width: 0;
}

@media (max-width: 900px) {
  .cx-admin {
    grid-template-columns: 1fr;
  }
  .cx-admin__side {
    position: static;
    height: auto;
    flex-direction: row;
    align-items: center;
    flex-wrap: wrap;
    border-right: 0;
    border-bottom: 0.5px solid var(--cx-line);
  }
  .cx-admin__nav {
    flex-direction: row;
    flex: 1 1 auto;
  }
  .cx-admin__foot {
    border-top: 0;
    padding-top: 0;
    flex-direction: row;
  }
  .cx-admin__me {
    display: none;
  }
  .cx-admin__main {
    padding: var(--cx-s-5);
  }
}
</style>
