<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { RouterLink, RouterView, useRoute, useRouter } from "vue-router";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxLogo from "@/components/ui/CxLogo.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import CxButton from "@/components/ui/CxButton.vue";
import CxPaperBackdrop from "@/components/motion/CxPaperBackdrop.vue";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";
import { useTheme } from "@/composables/useTheme";

const route = useRoute();
const router = useRouter();
const user = useUserStore();
const toast = useToastStore();
const { theme, toggle } = useTheme();

const stuck = ref(false);
const progress = ref(0);
const far = ref(false);
const menuOpen = ref(false);
const q = ref("");
let ticking = false;

/** 页头搜索：把词交给资料库页（那里已有防抖与分页） */
function onSearch() {
  const s = q.value.trim();
  router.push({ name: "materials", query: s ? { keyword: s } : {} });
}

function measure() {
  ticking = false;
  const y = window.scrollY;
  stuck.value = y > 8;
  far.value = y > 700;
  const h = document.documentElement.scrollHeight - window.innerHeight;
  progress.value = h > 40 ? Math.min(1, y / h) : 0;
}
function onScroll() {
  if (!ticking) {
    ticking = true;
    requestAnimationFrame(measure);
  }
}

onMounted(() => {
  window.addEventListener("scroll", onScroll, { passive: true });
  window.addEventListener("resize", onResize, { passive: true });
  measure();
  buildAmbientCells();
});
onBeforeUnmount(() => {
  window.removeEventListener("scroll", onScroll);
  window.removeEventListener("resize", onResize);
  cancelAnimationFrame(ambientRaf);
  document.removeEventListener("click", onDocClick);
});

function onDocClick(e: MouseEvent) {
  if (!(e.target as HTMLElement).closest?.("[data-menu]"))
    menuOpen.value = false;
}
function toTop() {
  window.scrollTo({ top: 0, behavior: "smooth" });
}
watch(menuOpen, (v) => {
  if (v) document.addEventListener("click", onDocClick);
  else document.removeEventListener("click", onDocClick);
});

const NAV = [
  { name: "materials", label: "资料库" },
  { name: "discussions", label: "讨论区" },
] as const;

const activeName = computed(() => String(route.name ?? ""));
const showProgress = computed(() =>
  ["material-detail", "post-detail"].includes(activeName.value),
);

/* ---------- 环境背景：对齐 44px 网格的呼吸亮格（Magic UI Animated Grid Pattern 的纯 CSS 版） ---------- */
const AMBIENT_CELL = 44;
interface AmbientCell {
  id: number;
  x: number;
  y: number;
  delay: number;
  amber: boolean;
}
const ambientCells = ref<AmbientCell[]>([]);
let ambientRaf = 0;

function buildAmbientCells() {
  const w = window.innerWidth;
  const h = window.innerHeight;
  const cols = Math.max(4, Math.floor(w / AMBIENT_CELL));
  const rows = Math.max(4, Math.floor(h / AMBIENT_CELL));
  // 固定种子的伪随机：同尺寸下每次刷新分布一致，避免闪烁跳动
  let seed = 20261225;
  const rnd = () => {
    seed = (seed * 1103515245 + 12345) & 0x7fffffff;
    return seed / 0x7fffffff;
  };
  const count = Math.max(8, Math.min(20, Math.round((w * h) / 72000)));
  const used = new Set<string>();
  const cells: AmbientCell[] = [];
  let guard = 0;
  while (cells.length < count && guard++ < count * 12) {
    const col = Math.floor(rnd() * cols);
    const row = Math.floor(rnd() * rows);
    const key = `${col}:${row}`;
    if (used.has(key)) continue;
    used.add(key);
    cells.push({
      id: cells.length,
      x: col * AMBIENT_CELL + 2,
      y: row * AMBIENT_CELL + 2,
      delay: -Math.round(rnd() * 900) / 100,
      amber: rnd() > 0.78,
    });
  }
  ambientCells.value = cells;
}
function onResize() {
  cancelAnimationFrame(ambientRaf);
  ambientRaf = requestAnimationFrame(buildAmbientCells);
}

async function onLogout() {
  menuOpen.value = false;
  try {
    await user.logout();
    toast.success("已退出登录");
    router.replace({ name: "home" });
  } catch (e) {
    toast.error((e as Error).message || "退出失败");
  }
}
</script>

<template>
  <div class="cx-shell">
    <!-- 非首页的环境底层：方格纸 + 三团缓慢漂移的柔光；home 自带夜航画布，不叠加 -->
    <div v-if="activeName !== 'home'" class="cx-ambient" aria-hidden="true">
      <span class="cx-ambient__glow cx-ambient__glow--a"></span>
      <span class="cx-ambient__glow cx-ambient__glow--b"></span>
      <span class="cx-ambient__glow cx-ambient__glow--c"></span>
      <div class="cx-ambient__mesh">
        <span class="cx-ambient__grid"></span>
        <i
          v-for="c in ambientCells"
          :key="c.id"
          class="cx-ambient__cell"
          :class="{ 'is-amber': c.amber }"
          :style="{
            left: `${c.x}px`,
            top: `${c.y}px`,
            animationDelay: `${c.delay}s`,
          }"
        ></i>
        <span class="cx-ambient__scan"></span>
      </div>
    </div>

    <!-- 非首页的纸纹掠光：铺在现有环境层之上、内容之下；首页在 .cx-home 内自带深色一组 -->
    <CxPaperBackdrop v-if="activeName !== 'home'" />

    <div v-if="showProgress" class="cx-progress" aria-hidden="true">
      <i :style="{ '--cx-progress-v': progress }" />
    </div>

    <header
      :class="[
        'cx-header',
        'cx-glass',
        { 'is-stuck': stuck, 'cx-header--home': activeName === 'home' },
      ]"
    >
      <div class="cx-container cx-header__in">
        <RouterLink
          class="cx-logo"
          :to="{ name: 'home' }"
          aria-label="传薪 首页"
        >
          <CxLogo :size="22" />
        </RouterLink>

        <nav class="cx-nav" aria-label="主导航">
          <RouterLink
            v-for="n in NAV"
            :key="n.name"
            :to="{ name: n.name }"
            :class="[
              'cx-nav__link',
              { 'is-active': activeName.startsWith(n.name) },
            ]"
          >
            {{ n.label }}
          </RouterLink>
          <RouterLink
            v-if="user.isLogin()"
            :to="{ name: 'upload' }"
            :class="['cx-nav__link', { 'is-active': activeName === 'upload' }]"
            >上传资料</RouterLink
          >
          <RouterLink
            v-if="user.isAdmin"
            :to="{ name: 'admin-dashboard' }"
            class="cx-nav__link"
            >管理后台</RouterLink
          >
        </nav>

        <!-- 资料库页已有工具条内的搜索框，页头不再重复渲染第二个 -->
        <form
          v-if="activeName !== 'materials'"
          class="cx-header__search"
          role="search"
          @submit.prevent="onSearch"
        >
          <CxIcon name="search" :size="15" />
          <input
            v-model="q"
            type="search"
            placeholder="搜资料、课程、学长"
            aria-label="搜索资料"
            maxlength="40"
          />
        </form>

        <div class="cx-header__right">
          <button
            class="cx-icon-btn"
            :aria-label="theme === 'dark' ? '切换到浅色' : '切换到深色'"
            @click="toggle"
          >
            <CxIcon :name="theme === 'dark' ? 'sun' : 'moon'" :size="18" />
          </button>

          <template v-if="user.isLogin()">
            <div class="cx-menu" data-menu>
              <button
                class="cx-menu__trigger"
                aria-haspopup="true"
                :aria-expanded="menuOpen"
                @click="menuOpen = !menuOpen"
              >
                <CxAvatar
                  :name="user.displayName()"
                  :src="user.user?.avatar"
                  :size="30"
                />
                <span class="cx-menu__name">{{ user.displayName() }}</span>
                <CxIcon name="chevron-down" :size="14" />
              </button>
              <Transition name="cx-pop">
                <div v-if="menuOpen" class="cx-menu__panel cx-glass">
                  <RouterLink
                    class="cx-menu__item"
                    :to="{ name: 'profile' }"
                    @click="menuOpen = false"
                  >
                    <CxIcon name="user" :size="17" /> 个人中心
                  </RouterLink>
                  <RouterLink
                    class="cx-menu__item"
                    :to="{ name: 'my-materials' }"
                    @click="menuOpen = false"
                  >
                    <CxIcon name="folder" :size="17" /> 我的上传
                  </RouterLink>
                  <RouterLink
                    class="cx-menu__item"
                    :to="{ name: 'upload' }"
                    @click="menuOpen = false"
                  >
                    <CxIcon name="upload" :size="17" /> 上传资料
                  </RouterLink>
                  <hr class="cx-hr" />
                  <button
                    class="cx-menu__item cx-menu__item--danger"
                    @click="onLogout"
                  >
                    <CxIcon name="logout" :size="17" /> 退出登录
                  </button>
                </div>
              </Transition>
            </div>
          </template>
          <template v-else>
            <CxButton :to="{ name: 'login' }" variant="ghost" size="sm"
              >登录</CxButton
            >
            <CxButton :to="{ name: 'register' }" variant="primary" size="sm"
              >注册</CxButton
            >
          </template>
        </div>
      </div>
    </header>

    <main class="cx-main">
      <RouterView v-slot="{ Component }">
        <Transition name="cx-page" mode="out-in">
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>

    <footer :class="['cx-foot', { 'cx-foot--home': activeName === 'home' }]">
      <div class="cx-container cx-foot__in">
        <div class="cx-foot__brand">
          <CxLogo :size="16" />
          <p class="cx-muted">
            课程笔记、历年真题、课件与经验长文，按课程归档，可在线预览和下载。
          </p>
        </div>
        <div class="cx-foot__links">
          <RouterLink :to="{ name: 'materials' }">资料库</RouterLink>
          <RouterLink :to="{ name: 'discussions' }">讨论区</RouterLink>
          <RouterLink :to="{ name: 'upload' }">上传资料</RouterLink>
          <RouterLink :to="{ name: 'home' }">关于</RouterLink>
        </div>
        <p class="cx-foot__copy cx-muted">
          © {{ new Date().getFullYear() }} 传薪 · 校园资料传承
        </p>
      </div>
    </footer>

    <!-- 回顶：滚过 700px 才出现，玻璃圆钮 -->
    <Transition name="cx-top">
      <button
        v-if="far"
        class="cx-totop cx-glass"
        type="button"
        aria-label="返回顶部"
        @click="toTop"
      >
        <CxIcon name="chevron-up" :size="18" />
      </button>
    </Transition>
  </div>
</template>

<style scoped>
.cx-shell {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  /* 允许主视觉故意越出视口右缘，同时不产生横向滚动条 */
  overflow-x: clip;
}
.cx-totop {
  position: fixed;
  right: var(--cx-s-5);
  bottom: var(--cx-s-5);
  z-index: var(--cx-z-rail);
  width: 46px;
  height: 46px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: var(--cx-ink-2);
  border: 0.5px solid var(--cx-line);
  cursor: pointer;
  transition:
    color var(--cx-d-micro) var(--cx-ease),
    transform var(--cx-d-micro) var(--cx-ease);
}
.cx-totop:hover {
  color: var(--cx-accent);
  transform: translateY(-2px);
}
.cx-top-enter-active,
.cx-top-leave-active {
  transition:
    opacity var(--cx-d-base) var(--cx-ease),
    transform var(--cx-d-base) var(--cx-ease-spring);
}
.cx-top-enter-from,
.cx-top-leave-to {
  opacity: 0;
  transform: translateY(14px) scale(0.94);
}
@media (prefers-reduced-motion: reduce) {
  .cx-top-enter-active,
  .cx-top-leave-active {
    transition-duration: 1ms;
  }
}
.cx-main {
  position: relative;
  z-index: 1;
  flex: 1 1 auto;
}

/* ---------- 环境背景：固定底层，不影响滚动与点击 ---------- */
.cx-ambient {
  position: fixed;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  pointer-events: none;
  /* 顶部一层很淡的雾光，让首屏与页头之间有呼吸 */
  background: radial-gradient(
    120% 60% at 50% 0%,
    var(--cx-ambient-glow-c),
    transparent 62%
  );
}
.cx-ambient__glow {
  position: absolute;
  border-radius: 50%;
  transform: translate3d(0, 0, 0);
  will-change: transform;
}
.cx-ambient__glow--a {
  top: -280px;
  left: -200px;
  width: 780px;
  height: 640px;
  background: radial-gradient(
    closest-side,
    var(--cx-ambient-glow-a),
    transparent
  );
  animation: cx-ambient-a 28s ease-in-out infinite alternate;
}
.cx-ambient__glow--b {
  top: -240px;
  right: -220px;
  width: 700px;
  height: 580px;
  background: radial-gradient(
    closest-side,
    var(--cx-ambient-glow-b),
    transparent
  );
  animation: cx-ambient-b 34s ease-in-out infinite alternate;
}
.cx-ambient__glow--c {
  bottom: -340px;
  left: 16%;
  width: 860px;
  height: 600px;
  background: radial-gradient(
    closest-side,
    var(--cx-ambient-glow-c),
    transparent
  );
  animation: cx-ambient-c 40s ease-in-out infinite alternate;
}
/* 网格层：椭圆蒙版让方格与亮格在上方 / 中部清晰，向四周和底部自然融入纸面 */
.cx-ambient__mesh {
  position: absolute;
  inset: 0;
  -webkit-mask-image: radial-gradient(
    ellipse 92% 84% at 50% 24%,
    black 6%,
    transparent 80%
  );
  mask-image: radial-gradient(
    ellipse 92% 84% at 50% 24%,
    black 6%,
    transparent 80%
  );
}
/* 方格纸：44px 细网格（与亮格共用同一套对齐） */
.cx-ambient__grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(to right, var(--cx-ambient-grid) 1px, transparent 1px),
    linear-gradient(to bottom, var(--cx-ambient-grid) 1px, transparent 1px);
  background-size: 44px 44px;
  background-position: -1px -1px;
}
/* 呼吸亮格：从网格里随机挑出的格子缓缓亮起再熄灭（Magic UI Animated Grid Pattern 思路） */
.cx-ambient__cell {
  position: absolute;
  width: 40px;
  height: 40px;
  border-radius: 6px;
  background: var(--cx-ambient-cell);
  opacity: 0;
  animation: cx-ambient-breathe 9s var(--cx-ease) infinite;
  will-change: opacity;
}
.cx-ambient__cell.is-amber {
  background: var(--cx-ambient-cell-2);
}
/* 扫光：一条很淡的斜向光带从上往下慢慢扫过网格 */
.cx-ambient__scan {
  position: absolute;
  top: -200px;
  left: -12%;
  right: -12%;
  height: 200px;
  background: linear-gradient(
    to bottom,
    transparent,
    var(--cx-ambient-scan) 52%,
    transparent
  );
  transform: skewY(-6deg) translate3d(0, 0, 0);
  animation: cx-ambient-scan 18s linear infinite;
  will-change: transform;
}
@keyframes cx-ambient-a {
  to {
    transform: translate3d(70px, 36px, 0) scale(1.08);
  }
}
@keyframes cx-ambient-b {
  to {
    transform: translate3d(-64px, 44px, 0) scale(1.06);
  }
}
@keyframes cx-ambient-c {
  to {
    transform: translate3d(48px, -30px, 0) scale(1.1);
  }
}
@keyframes cx-ambient-breathe {
  0%,
  100% {
    opacity: 0;
  }
  42%,
  58% {
    opacity: 0.85;
  }
}
@keyframes cx-ambient-scan {
  from {
    transform: skewY(-6deg) translate3d(0, -20vh, 0);
  }
  to {
    transform: skewY(-6deg) translate3d(0, 128vh, 0);
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-ambient__glow,
  .cx-ambient__scan {
    animation: none;
  }
  .cx-ambient__scan {
    display: none;
  }
  .cx-ambient__cell {
    animation: none;
    opacity: 0.32;
  }
}

.cx-header__in {
  height: 56px;
  display: flex;
  align-items: center;
  gap: var(--cx-s-5);
}

.cx-logo {
  display: inline-flex;
  align-items: center;
  gap: var(--cx-s-2);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  flex: 0 0 auto;
}
.cx-logo__word {
  font-size: 19px;
}

.cx-nav {
  display: flex;
  align-items: center;
  gap: var(--cx-s-1);
  flex: 1 1 auto;
  overflow-x: auto;
  scrollbar-width: none;
}
.cx-nav::-webkit-scrollbar {
  display: none;
}

/* 页头搜索：填住导航与右侧控件之间那条 500px 的死区 */
.cx-header__search {
  flex: 0 0 auto;
  display: none;
  align-items: center;
  gap: 7px;
  width: 260px;
  height: 34px;
  padding: 0 12px;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line-3);
  background: var(--cx-surface-2);
  color: var(--cx-ink-2);
  transition:
    width var(--cx-d-base) var(--cx-ease),
    border-color var(--cx-d-micro) var(--cx-ease),
    background-color var(--cx-d-micro) var(--cx-ease);
}
.cx-header__search:focus-within {
  width: 320px;
  border-color: var(--cx-accent);
  background: var(--cx-surface);
  color: var(--cx-accent);
}
.cx-header__search input {
  flex: 1 1 auto;
  min-width: 0;
  border: 0;
  background: transparent;
  font: inherit;
  font-size: 13px;
  color: var(--cx-ink);
  outline: none;
}
.cx-header__search input::placeholder {
  color: var(--cx-ink-3);
  opacity: 1;
}
.cx-header__search input::-webkit-search-cancel-button {
  -webkit-appearance: none;
}
@media (min-width: 900px) {
  .cx-header__search {
    display: flex;
  }
}
.cx-nav__link {
  padding: 7px 12px;
  border-radius: var(--cx-r-full);
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
  white-space: nowrap;
  transition:
    color var(--cx-d-micro) var(--cx-ease),
    background-color var(--cx-d-micro) var(--cx-ease);
}
.cx-nav__link:hover {
  color: var(--cx-ink);
  background: var(--cx-surface-3);
}
.cx-nav__link.is-active {
  color: var(--cx-ink);
}

.cx-header__right {
  display: flex;
  align-items: center;
  gap: var(--cx-s-2);
  flex: 0 0 auto;
}

.cx-icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: var(--cx-ink-2);
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-icon-btn:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}

.cx-menu {
  position: relative;
}
.cx-menu__trigger {
  display: inline-flex;
  align-items: center;
  gap: var(--cx-s-2);
  padding: 4px 10px 4px 4px;
  border-radius: var(--cx-r-full);
  color: var(--cx-ink);
  transition: background-color var(--cx-d-micro) var(--cx-ease);
}
.cx-menu__trigger:hover {
  background: var(--cx-surface-3);
}
.cx-menu__name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-menu__panel {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 210px;
  padding: var(--cx-s-2);
  border: 0.5px solid var(--cx-line);
  border-radius: var(--cx-r-lg);
  box-shadow: var(--cx-e-2);
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.cx-menu__item {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  padding: 9px 10px;
  border-radius: var(--cx-r-sm);
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-2);
  text-align: left;
  transition:
    background-color var(--cx-d-micro) var(--cx-ease),
    color var(--cx-d-micro) var(--cx-ease);
}
.cx-menu__item:hover {
  background: var(--cx-surface-3);
  color: var(--cx-ink);
}
.cx-menu__item--danger:hover {
  color: var(--cx-danger);
}

.cx-pop-enter-active,
.cx-pop-leave-active {
  transition:
    opacity var(--cx-d-micro) var(--cx-ease),
    transform var(--cx-d-micro) var(--cx-spring);
  transform-origin: top right;
}
.cx-pop-enter-from,
.cx-pop-leave-to {
  opacity: 0;
  transform: scale(0.96) translate3d(0, -4px, 0);
}

.cx-foot {
  position: relative;
  z-index: 1;
  border-top: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  padding-block: var(--cx-s-7);
  margin-top: var(--cx-s-9);
}
/* 首页是整块暗色画布，页脚直接接在收尾 CTA 后面，不留浅色缝 */
.cx-foot--home {
  margin-top: 0;
}
/* 首页的页头与页脚跟随首页字体（思源黑体）；其他页面仍是全局系统字体栈 */
.cx-header--home,
.cx-foot--home {
  --cx-font: var(--cx-font-home);
  font-family: var(--cx-font);
}
.cx-foot__in {
  display: grid;
  gap: var(--cx-s-5);
}
.cx-foot__brand p {
  margin-top: var(--cx-s-2);
  font-size: var(--cx-fs-small);
  max-width: 380px;
}
.cx-foot__links {
  display: flex;
  flex-wrap: wrap;
  gap: var(--cx-s-4);
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-2);
}
.cx-foot__links a:hover {
  color: var(--cx-ink);
}
.cx-foot__copy {
  font-size: var(--cx-fs-micro);
}

@media (max-width: 640px) {
  .cx-header__in {
    gap: var(--cx-s-3);
  }
  .cx-logo__word,
  .cx-menu__name {
    display: none;
  }
  .cx-foot__in {
    grid-template-columns: 1fr;
  }
}
</style>
