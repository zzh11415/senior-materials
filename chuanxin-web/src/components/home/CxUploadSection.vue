<script setup lang="ts">
import { computed, ref } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";
import { usePendingUpload } from "@/composables/usePendingUpload";
import { formatBytes, validateMaterialFile } from "@/utils/format";
import CxIcon from "@/components/ui/CxIcon.vue";
import { vSpotlight } from "@/directives/cursorFx";

/**
 * 首页上传区（参考稿 5：暗色光晕里浮着一块上传弹层）。
 * 这里的拖放与选择是真的：校验体积与扩展名，选好后点「继续」，
 * 文件交给 usePendingUpload 带去 /upload（未登录会先被守卫送去登录，登录后自动回来）。
 */
const router = useRouter();
const user = useUserStore();
const { setPending } = usePendingUpload();

const file = ref<File | null>(null);
const dragOver = ref(false);
const error = ref("");
const input = ref<HTMLInputElement | null>(null);

const isLogin = computed(() => user.isLogin());
const ext = computed(() => {
  const n = file.value?.name ?? "";
  const i = n.lastIndexOf(".");
  return i > 0
    ? n
        .slice(i + 1)
        .toUpperCase()
        .slice(0, 4)
    : "FILE";
});

function accept(f: File | undefined | null) {
  if (!f) return;
  const msg = validateMaterialFile(f);
  error.value = msg;
  file.value = msg ? null : f;
}

function openPicker() {
  input.value?.click();
}

function onPick(e: Event) {
  const el = e.target as HTMLInputElement;
  accept(el.files?.[0]);
  el.value = "";
}

function onDrop(e: DragEvent) {
  dragOver.value = false;
  accept(e.dataTransfer?.files?.[0]);
}

function onDragLeave(e: DragEvent) {
  const box = e.currentTarget as HTMLElement | null;
  const to = e.relatedTarget as Node | null;
  if (!box || !to || !box.contains(to)) dragOver.value = false;
}

function clearFile() {
  file.value = null;
  error.value = "";
}

function goNext() {
  if (!file.value || validateMaterialFile(file.value)) return;
  setPending(file.value);
  router.push({ name: "upload" });
}
</script>

<template>
  <section id="upload" class="cx-up" aria-labelledby="cx-up-title">
    <!-- 参考稿 5 的紫蓝色光束：只在背后，纯 CSS -->
    <div class="cx-up__scene" aria-hidden="true">
      <span class="cx-up__beam cx-up__beam--a" />
      <span class="cx-up__beam cx-up__beam--b" />
      <span class="cx-up__beam cx-up__beam--c" />
      <span class="cx-up__core" />
    </div>

    <div class="cx-up__in">
      <div class="cx-up__copy">
        <p class="cx-up__eyebrow">03 · 上传资料</p>
        <h2 id="cx-up-title" class="cx-up__title">
          把资料传上来，<br />只要三步。
        </h2>
        <p class="cx-up__lead">
          先选好文件，到上传页填课程、标题、类型和说明，提交后立即上架。管理员会事后核对，不合规的会被下架并写明原因。
        </p>

        <ol class="cx-up__steps">
          <li>
            <span class="cx-up__step-n cx-mono">01</span>
            <div>
              <b>选文件</b>
              <em>笔记、真题、课件都能传，最大 200MB。</em>
            </div>
          </li>
          <li>
            <span class="cx-up__step-n cx-mono">02</span>
            <div>
              <b>填信息</b>
              <em>选课程和类型，写清标题。</em>
            </div>
          </li>
          <li>
            <span class="cx-up__step-n cx-mono">03</span>
            <div>
              <b>提交之后</b>
              <em>立即上架，下载与感谢记在你的主页。</em>
            </div>
          </li>
        </ol>
      </div>

      <!-- 上传弹层（v-spotlight：边框亮段跟着指针走） -->
      <div
        v-spotlight
        class="cx-up__panel"
        role="group"
        aria-labelledby="cx-up-panel-title"
      >
        <header class="cx-up__panel-hd">
          <span class="cx-up__dots" aria-hidden="true"><i /><i /><i /></span>
          <h3 id="cx-up-panel-title">上传资料</h3>
          <button
            type="button"
            class="cx-up__panel-x"
            :disabled="!file"
            aria-label="清空已选文件"
            @click="clearFile"
          >
            <CxIcon name="close" :size="15" :stroke="2" />
          </button>
        </header>

        <input
          ref="input"
          class="cx-sr-only"
          type="file"
          tabindex="-1"
          aria-hidden="true"
          @change="onPick"
        />

        <button
          type="button"
          class="cx-up__drop"
          :class="{ 'is-over': dragOver, 'is-on': !!file, 'is-err': !!error }"
          :aria-label="
            file
              ? '更换文件：点击选择，或把新文件拖到这里'
              : '选择文件：点击打开文件选择，或把文件拖到这里'
          "
          @click="openPicker"
          @dragover.prevent="dragOver = true"
          @dragleave.prevent="onDragLeave"
          @drop.prevent="onDrop"
        >
          <template v-if="file">
            <span class="cx-up__file">
              <i class="cx-up__ext cx-mono">{{ ext }}</i>
              <span class="cx-up__file-info">
                <b>{{ file.name }}</b>
                <em class="cx-nums"
                  >{{ formatBytes(file.size) }} · 已选好，可以继续</em
                >
              </span>
              <span class="cx-up__file-ok" aria-hidden="true">
                <CxIcon name="check" :size="15" :stroke="2.2" />
              </span>
            </span>
            <span class="cx-up__drop-hint"
              >点击或把新文件拖到这里，可以换成另一份</span
            >
          </template>
          <template v-else>
            <span class="cx-up__drop-ico" aria-hidden="true">
              <CxIcon name="upload" :size="22" :stroke="1.9" />
            </span>
            <span class="cx-up__drop-t">把资料拖到这里，或点击选择文件</span>
            <span class="cx-up__drop-d">单个文件不超过 200MB</span>
          </template>
        </button>

        <p v-if="error" class="cx-up__err" role="alert">
          <CxIcon name="alert" :size="14" :stroke="2" /> {{ error }}
        </p>

        <ul class="cx-up__next" :class="{ 'is-ready': !!file && !error }">
          <li>
            <span class="cx-up__next-ico" aria-hidden="true">
              <CxIcon name="book" :size="15" :stroke="1.9" />
            </span>
            <span class="cx-up__next-body">
              <b>所属课程与资料类型</b>
            </span>
          </li>
          <li>
            <span class="cx-up__next-ico" aria-hidden="true">
              <CxIcon name="file" :size="15" :stroke="1.9" />
            </span>
            <span class="cx-up__next-body">
              <b>说明、专业与年级（可选）</b>
            </span>
          </li>
        </ul>

        <div class="cx-up__acts">
          <button
            type="button"
            class="cx-up__btn cx-up__btn--ghost"
            :disabled="!file"
            @click="clearFile"
          >
            取消
          </button>
          <button
            type="button"
            class="cx-up__btn cx-up__btn--go"
            :disabled="!file"
            @click="goNext"
          >
            {{ isLogin ? "继续，去填课程信息" : "继续，登录后去填信息" }}
            <CxIcon name="arrow-right" :size="16" :stroke="2" />
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<style scoped>
.cx-up {
  position: relative;
  isolation: isolate;
  overflow: hidden;
  padding: 108px 0 122px;
  background: radial-gradient(
    44% 36% at 68% 66%,
    var(--cx-up-beam-core) 0%,
    transparent 72%
  );
  color: var(--cx-night-ink);
}

/* ---------- 背景光束 ---------- */
.cx-up__scene {
  position: absolute;
  inset: 0;
  z-index: -1;
  overflow: hidden;
  pointer-events: none;
  /* 上下缘淡出：光束与底核被段边界裁切时不会留下横向接缝 */
  -webkit-mask-image: linear-gradient(
    180deg,
    transparent 0%,
    black 10%,
    black 86%,
    transparent 100%
  );
  mask-image: linear-gradient(
    180deg,
    transparent 0%,
    black 10%,
    black 86%,
    transparent 100%
  );
}
.cx-up__beam {
  position: absolute;
  bottom: -14%;
  height: 132%;
  border-radius: var(--cx-r-full);
  filter: blur(44px);
  opacity: 0.72;
  animation: cx-up-breathe 7s ease-in-out infinite alternate;
}
.cx-up__beam--a {
  right: 6%;
  width: 25%;
  background: linear-gradient(
    180deg,
    transparent 0%,
    var(--cx-up-beam-a) 58%,
    transparent 100%
  );
  transform: rotate(-24deg);
}
.cx-up__beam--b {
  right: 24%;
  width: 19%;
  background: linear-gradient(
    180deg,
    transparent 4%,
    var(--cx-up-beam-b) 56%,
    transparent 100%
  );
  transform: rotate(5deg);
  animation-delay: -2.4s;
}
.cx-up__beam--c {
  right: 43%;
  width: 22%;
  background: linear-gradient(
    180deg,
    transparent 8%,
    var(--cx-up-beam-c) 60%,
    transparent 100%
  );
  transform: rotate(27deg);
  animation-delay: -4.6s;
}
.cx-up__core {
  position: absolute;
  right: 4%;
  bottom: 0;
  width: 620px;
  height: 320px;
  background: radial-gradient(
    closest-side,
    var(--cx-up-beam-core) 0%,
    transparent 100%
  );
  filter: blur(18px);
}
@keyframes cx-up-breathe {
  from {
    opacity: 0.5;
  }
  to {
    opacity: 0.92;
  }
}

/* ---------- 两栏 ---------- */
.cx-up__in {
  display: grid;
  grid-template-columns: minmax(0, 0.92fr) minmax(0, 1.08fr);
  align-items: center;
  gap: clamp(32px, 6vw, 88px);
  width: 100%;
  max-width: 1240px;
  margin-inline: auto;
  padding-inline: var(--cx-s-5);
}

.cx-up__eyebrow {
  margin: 0;
  font-size: 15.4px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--cx-home-violet-2);
}
.cx-up__title {
  margin: 16px 0 0;
  font-family: var(--cx-font-serif);
  font-size: clamp(47.6px, 6.16vw, 84px);
  font-weight: var(--cx-fw-hero);
  line-height: 1.2;
  letter-spacing: 0.005em;
  color: var(--cx-night-ink);
  text-wrap: balance;
}
.cx-up__lead {
  margin: 20px 0 0;
  max-width: 34em;
  font-size: 21.7px;
  line-height: 1.75;
  color: var(--cx-night-ink-2);
}

.cx-up__steps {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin: 30px 0 0;
}
.cx-up__steps li {
  display: grid;
  grid-template-columns: 34px minmax(0, 1fr);
  gap: 14px;
  align-items: flex-start;
}
.cx-up__step-n {
  display: inline-grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  border: 1px solid var(--cx-up-line-2);
  background: var(--cx-up-well);
  font-size: 14.7px;
  letter-spacing: 0.04em;
  color: var(--cx-home-violet-2);
}
.cx-up__steps b {
  display: block;
  font-size: 18.9px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.5;
  color: var(--cx-night-ink);
}
.cx-up__steps em {
  display: block;
  margin-top: 2px;
  font-style: normal;
  font-size: 17.5px;
  line-height: 1.65;
  color: var(--cx-night-ink-3);
}

/* ---------- 上传弹层 ---------- */
.cx-up__panel {
  position: relative;
  /* 自成层叠上下文：::before 的表面追光（z-index: -1）就能压在面板底色之上、表单控件之下 */
  isolation: isolate;
  width: 100%;
  max-width: 560px;
  justify-self: end;
  padding: 18px 18px 16px;
  border-radius: 24px;
  border: 1px solid var(--cx-up-line);
  background: linear-gradient(
    180deg,
    var(--cx-up-modal-2) 0%,
    var(--cx-up-modal) 100%
  );
  box-shadow:
    var(--cx-night-shadow),
    0 0 80px -24px var(--cx-up-beam-core);
}
/* 表面追光（v-spotlight 写入 --cx-spot-x / -y 并切 .is-lit）：
   一团柔光在面板底色上跟着指针走，表单控件在它上面，不影响可读性 */
.cx-up__panel::before {
  content: "";
  position: absolute;
  inset: 0;
  z-index: -1;
  border-radius: inherit;
  background: radial-gradient(
    380px circle at var(--cx-spot-x, 50%) var(--cx-spot-y, 0%),
    var(--cx-home-spot-fill),
    transparent 72%
  );
  opacity: 0;
  transition: opacity var(--cx-d-base) var(--cx-ease);
  pointer-events: none;
}
.cx-up__panel.is-lit::before {
  opacity: 1;
}
/* 边框追光：只有 1.5px 的环被着色，指针附近的环段亮起 */
.cx-up__panel::after {
  content: "";
  position: absolute;
  inset: -1px;
  padding: 1.5px;
  border-radius: inherit;
  background: radial-gradient(
    260px circle at var(--cx-spot-x, 50%) var(--cx-spot-y, 0%),
    var(--cx-home-spot-edge),
    transparent 72%
  );
  -webkit-mask:
    linear-gradient(#000 0 0) content-box,
    linear-gradient(#000 0 0);
  -webkit-mask-composite: xor;
  mask:
    linear-gradient(#000 0 0) content-box,
    linear-gradient(#000 0 0);
  mask-composite: exclude;
  opacity: 0;
  transition: opacity var(--cx-d-base) var(--cx-ease);
  pointer-events: none;
}
.cx-up__panel.is-lit::after {
  opacity: 1;
}
/* 触屏 / 无悬停设备：不创建追光层（指令本身也不会绑定） */
@media (hover: none), (pointer: coarse) {
  .cx-up__panel::before,
  .cx-up__panel::after {
    display: none;
  }
}

.cx-up__panel-hd {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 2px 2px 14px;
}
.cx-up__dots {
  display: inline-flex;
  gap: 5px;
  width: 34px;
  flex: none;
}
.cx-up__dots i {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--cx-up-violet);
}
.cx-up__dots i:nth-child(2) {
  background: var(--cx-home-blue);
}
.cx-up__dots i:nth-child(3) {
  background: var(--cx-night-5);
}
.cx-up__panel-hd h3 {
  flex: 1 1 auto;
  text-align: center;
  font-size: 18.2px;
  font-weight: var(--cx-fw-strong);
  letter-spacing: 0.02em;
  color: var(--cx-night-ink);
}
.cx-up__panel-x {
  flex: none;
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  color: var(--cx-night-ink-3);
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    color var(--cx-d-fast) var(--cx-ease);
}
.cx-up__panel-x:hover:not(:disabled) {
  background: var(--cx-night-3);
  color: var(--cx-night-ink);
}
.cx-up__panel-x:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.cx-up__drop {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  min-height: 250px;
  padding: 22px 18px;
  border-radius: 16px;
  border: 0;
  background: transparent;
  color: inherit;
  text-align: center;
  cursor: pointer;
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-ease);
}
.cx-up__drop:hover {
  background: var(--cx-home-violet-soft);
}
.cx-up__drop.is-on {
  align-items: stretch;
  justify-content: flex-start;
  min-height: 0;
  padding: 16px 14px 12px;
  background: var(--cx-up-well);
  text-align: left;
}
.cx-up__drop.is-over {
  background: var(--cx-home-violet-soft);
  transform: scale(1.008);
}
.cx-up__drop.is-err {
  background: var(--cx-danger-bg);
}

.cx-up__drop-ico {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  margin-bottom: 6px;
  border-radius: 50%;
  border: 1px solid var(--cx-home-violet-line);
  background: var(--cx-home-violet-soft);
  color: var(--cx-up-violet-2);
  box-shadow: 0 0 34px -6px var(--cx-home-violet-line);
  transition: transform var(--cx-d-fast) var(--cx-spring);
}
.cx-up__drop:hover .cx-up__drop-ico,
.cx-up__drop.is-over .cx-up__drop-ico {
  transform: translateY(-3px);
}
.cx-up__drop-t {
  font-size: 21px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.4;
  color: var(--cx-night-ink);
}
.cx-up__drop-d {
  font-size: 17.5px;
  line-height: 1.6;
  color: var(--cx-night-ink-3);
}
.cx-up__drop-t {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}
.cx-up__ext {
  flex: none;
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 12px;
  background: linear-gradient(
    135deg,
    var(--cx-up-violet) 0%,
    var(--cx-home-violet) 100%
  );
  color: var(--cx-up-violet-ink);
  font-size: 14.7px;
  font-weight: 700;
  letter-spacing: 0.04em;
}
.cx-up__file-info {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.cx-up__file-info b {
  font-size: 18.9px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.4;
  color: var(--cx-night-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-up__file-info em {
  font-style: normal;
  font-size: 16.1px;
  line-height: 1.4;
  color: var(--cx-night-ink-3);
}
.cx-up__file-ok {
  flex: none;
  display: grid;
  place-items: center;
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: var(--cx-home-lime-soft);
  color: var(--cx-home-lime);
}
.cx-up__drop-hint {
  display: block;
  margin-top: 2px;
  font-size: 15.4px;
  line-height: 1.5;
  color: var(--cx-night-ink-3);
}

.cx-up__err {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  margin: 10px 2px 0;
  font-size: 16.8px;
  line-height: 1.55;
  color: var(--cx-danger-ink);
}
.cx-up__err svg {
  flex: none;
  margin-top: 1px;
}

/* 接下来要填的两行：未选文件时退后，选好后亮起（无边框，透明底） */
.cx-up__next {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin: 14px 0 0;
}
.cx-up__next li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border-radius: 12px;
  opacity: 0.58;
  transition: opacity var(--cx-d-base) var(--cx-ease);
}
.cx-up__next.is-ready li {
  opacity: 1;
}
.cx-up__next-ico {
  flex: none;
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: var(--cx-night-3);
  color: var(--cx-night-ink-3);
  transition:
    background-color var(--cx-d-base) var(--cx-ease),
    color var(--cx-d-base) var(--cx-ease);
}
.cx-up__next.is-ready .cx-up__next-ico {
  background: var(--cx-home-violet-soft);
  color: var(--cx-up-violet-2);
}
.cx-up__next-body {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 1px;
}
.cx-up__next-body b {
  font-size: 17.5px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.45;
  color: var(--cx-night-ink-2);
  transition: color var(--cx-d-base) var(--cx-ease);
}
.cx-up__next.is-ready .cx-up__next-body b {
  color: var(--cx-night-ink);
}

.cx-up__acts {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr);
  gap: 10px;
  margin-top: 16px;
}
.cx-up__btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 44px;
  padding: 0 20px;
  border-radius: 12px;
  font-size: 18.2px;
  font-weight: var(--cx-fw-strong);
  line-height: 1.2;
  white-space: nowrap;
  cursor: pointer;
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    color var(--cx-d-fast) var(--cx-ease),
    opacity var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-ease);
}
.cx-up__btn:active:not(:disabled) {
  transform: scale(0.985);
}
.cx-up__btn:disabled {
  opacity: 0.42;
  cursor: not-allowed;
}
.cx-up__btn--ghost {
  padding: 0 18px;
  border: 1px solid var(--cx-up-line-2);
  background: transparent;
  color: var(--cx-night-ink-2);
}
.cx-up__btn--ghost:hover:not(:disabled) {
  background: var(--cx-night-3);
  color: var(--cx-night-ink);
}
.cx-up__btn--go {
  background: var(--cx-up-violet);
  color: var(--cx-up-violet-ink);
  box-shadow: 0 12px 32px -12px var(--cx-home-violet-line);
}
.cx-up__btn--go:hover:not(:disabled) {
  background: var(--cx-up-violet-2);
}
.cx-up__btn--go svg {
  transition: transform var(--cx-d-fast) var(--cx-spring);
}
.cx-up__btn--go:hover:not(:disabled) svg {
  transform: translateX(3px);
}

/* ---------- 响应式 ---------- */
@media (max-width: 1000px) {
  .cx-up {
    padding: 84px 0 96px;
  }
  .cx-up__in {
    grid-template-columns: minmax(0, 1fr);
    gap: 40px;
  }
  .cx-up__copy {
    max-width: 620px;
  }
  .cx-up__panel {
    max-width: 580px;
    justify-self: center;
  }
  .cx-up__scene {
    opacity: 0.85;
  }
  .cx-up__beam--a {
    right: -6%;
  }
  .cx-up__beam--b {
    right: 20%;
  }
  .cx-up__beam--c {
    right: 44%;
  }
}

@media (max-width: 560px) {
  .cx-up {
    padding: 68px 0 82px;
  }
  .cx-up__in {
    padding-inline: var(--cx-s-4);
    gap: 32px;
  }
  .cx-up__title {
    font-size: 44.8px;
    margin-top: 12px;
  }
  .cx-up__lead {
    margin-top: 14px;
    font-size: 20.3px;
  }
  .cx-up__steps {
    margin-top: 22px;
    gap: 13px;
  }
  .cx-up__panel {
    padding: 14px 12px 12px;
    border-radius: 20px;
  }
  .cx-up__drop {
    min-height: 212px;
    padding: 20px 14px;
  }
  .cx-up__drop-t {
    font-size: 19.6px;
  }
  .cx-up__btn {
    height: 42px;
    padding: 0 14px;
    font-size: 17.5px;
  }
  .cx-up__btn--ghost {
    padding: 0 14px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-up__beam {
    animation: none;
    opacity: 0.78;
  }
  .cx-up__drop,
  .cx-up__drop-ico,
  .cx-up__next li,
  .cx-up__next-ico,
  .cx-up__next-body b,
  .cx-up__btn,
  .cx-up__btn--go svg,
  .cx-up__panel-x {
    transition: none;
  }
  /* 静止态：不画追光 */
  .cx-up__panel::before,
  .cx-up__panel::after {
    display: none;
  }
}
</style>
