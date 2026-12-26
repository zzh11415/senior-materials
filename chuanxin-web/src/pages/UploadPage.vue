<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { uploadMaterial } from "@/api/materials";
import { fetchCourses, groupBySemester } from "@/api/courses";
import type { CourseVO, MaterialType } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import { usePendingUpload } from "@/composables/usePendingUpload";
import CxButton from "@/components/ui/CxButton.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxField from "@/components/ui/CxField.vue";
import CxTabs from "@/components/ui/CxTabs.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import CxEyeMascot from "@/components/motion/CxEyeMascot.vue";
import CxAsideCard from "@/components/blocks/CxAsideCard.vue";
import CxCheckList from "@/components/blocks/CxCheckList.vue";
import CxUploadPanel from "@/components/blocks/CxUploadPanel.vue";
import {
  TYPE_META,
  formatBytes,
  typeStyle,
  validateMaterialFile,
} from "@/utils/format";

const router = useRouter();
const route = useRoute();
const toast = useToastStore();
const { takePending } = usePendingUpload();

const courses = ref<CourseVO[]>([]);
const grouped = computed(() => groupBySemester(courses.value));

const file = ref<File | null>(null);
const dragOver = ref(false);
const fileErr = ref("");

const title = ref("");
const courseId = ref<number | 0>(0);
const type = ref<MaterialType>(1);
const major = ref("");
const grade = ref("");
const description = ref("");

const errors = ref<Record<string, string>>({});
const uploading = ref(false);
const doneId = ref(0);
/** 上传成功后留一份回执：表单会被 reset 清空，不回执用户看不到自己传了什么 */
const receipt = ref<{
  title: string;
  type: MaterialType;
  typeLabel: string;
  course: string;
  name: string;
  size: string;
} | null>(null);
const receiptTagStyle = computed(() =>
  receipt.value ? typeStyle(receipt.value.type) : undefined,
);
/** 真实上传百分比（由 onUploadProgress 喂），不传就是 0 */
const pct = ref(0);

const extOf = (name: string) => {
  const i = name.lastIndexOf(".");
  return i < 0 ? "" : name.slice(i + 1).toLowerCase();
};
const typeItems = computed(() =>
  ([1, 2, 3, 4, 5] as MaterialType[]).map((t) => ({
    value: t,
    label: TYPE_META[t].label,
  })),
);
const canSubmit = computed(
  () => !!file.value && title.value.trim().length > 0 && courseId.value > 0,
);

function accept(f: File | undefined | null) {
  if (!f) return;
  const msg = validateMaterialFile(f);
  fileErr.value = msg;
  file.value = msg ? null : f;
  if (!msg && !title.value)
    title.value = f.name.replace(/\.[^.]+$/, "").slice(0, 80);
  if (msg) toast.error(msg);
}

function onDrop(e: DragEvent) {
  dragOver.value = false;
  accept(e.dataTransfer?.files?.[0]);
}
function onPick(e: Event) {
  const input = e.target as HTMLInputElement;
  accept(input.files?.[0]);
  input.value = "";
}

function check(): boolean {
  const e: Record<string, string> = {};
  if (!file.value) e.file = fileErr.value || "请选择要上传的文件";
  else {
    const msg = validateMaterialFile(file.value);
    if (msg) e.file = msg;
  }
  if (!title.value.trim()) e.title = "给资料起个清楚的名字";
  if (title.value.trim().length > 80) e.title = "标题不超过 80 个字符";
  if (!courseId.value) e.courseId = "选择它属于哪门课";
  errors.value = e;
  return Object.keys(e).length === 0;
}

async function submit() {
  if (!check() || !file.value) return;
  uploading.value = true;
  try {
    const res = await uploadMaterial(
      {
        file: file.value,
        title: title.value.trim(),
        courseId: courseId.value,
        type: type.value,
        major: major.value.trim() || undefined,
        grade: grade.value.trim() || undefined,
        description: description.value.trim() || undefined,
      },
      (p) => (pct.value = p),
    );
    doneId.value = res.id;
    const c = courses.value.find((x) => x.id === courseId.value);
    receipt.value = {
      title: title.value.trim(),
      type: type.value,
      typeLabel: TYPE_META[type.value].label,
      course: c?.courseName ?? "未关联课程",
      name: file.value.name,
      size: formatBytes(file.value.size),
    };
    toast.success("上传成功，已上架");
  } catch (e) {
    const err = e as { code?: number; message?: string };
    toast.error(err.message || "上传失败，请稍后重试");
    if (err.code === 401)
      router.replace({ name: "login", query: { redirect: route.fullPath } });
  } finally {
    uploading.value = false;
  }
}

function reset() {
  file.value = null;
  fileErr.value = "";
  title.value = "";
  major.value = "";
  grade.value = "";
  description.value = "";
  errors.value = {};
  doneId.value = 0;
  pct.value = 0;
  receipt.value = null;
}

/* ---------- 侧栏：把“传之前 / 传之后”要知情的事都放这儿 ---------- */
const notice = [
  "一个文件就是一份资料，不要把一学期的东西压成一个 zip",
  "文件名用中文也行，但标题里要能看出课程与学期",
  "不上传课件密码、不上传带个人信息的截图",
  "涉密、侵权、买卖答案的资料会被直接下架",
];
const formats = [
  { g: "文档", items: ["pdf", "doc", "docx", "md", "txt"] },
  { g: "演示", items: ["ppt", "pptx", "key"] },
  { g: "表格", items: ["xls", "xlsx", "csv"] },
  { g: "图片", items: ["png", "jpg", "jpeg", "gif", "webp"] },
  { g: "压缩包", items: ["zip", "rar", "7z"] },
];

onMounted(() => {
  // 首页上传区先选好的文件：登录并回到本页后自动带入，不用再选一次
  const pending = takePending();
  if (pending) accept(pending);

  fetchCourses()
    .then((c) => {
      courses.value = c;
      if (!courseId.value && c.length) courseId.value = c[0].id;
    })
    .catch(() => toast.error("课程列表加载失败"));
});
</script>

<template>
  <div class="cx-upload">
    <div class="cx-container cx-container--max cx-split">
      <div class="cx-upload__main">
        <CxReveal>
          <p class="cx-eyebrow">Upload</p>
          <h1 class="cx-upload__title">把资料传上来</h1>
          <p class="cx-upload__lead cx-lead">
            上传即上架，管理员会事后核对；如果不合规会被下架并写明原因。
          </p>
        </CxReveal>

        <!-- 成功态：印章 + 回执 + 下一步 -->
        <CxReveal v-if="doneId" class="cx-done cx-card">
          <span class="cx-done__stamp" aria-hidden="true">已上架</span>
          <div class="cx-done__ico cx-done__ico--mascot">
            <CxEyeMascot :size="78" mood="happy" label="上传成功" />
          </div>
          <h2 class="cx-done__title">上传完成</h2>
          <p class="cx-done__text cx-muted">
            资料已进入公共列表。下一个搜到它的人，不用再来问你。
          </p>

          <!-- 回执：表单会被清空，所以把刚传的东西回显一份 -->
          <dl class="cx-receipt">
            <div class="cx-receipt__row">
              <dt>标题</dt>
              <dd>{{ receipt?.title }}</dd>
            </div>
            <div class="cx-receipt__row">
              <dt>类型</dt>
              <dd>
                <span class="cx-receipt__tag" :style="receiptTagStyle">{{
                  receipt?.typeLabel
                }}</span>
              </dd>
            </div>
            <div class="cx-receipt__row">
              <dt>课程</dt>
              <dd>{{ receipt?.course }}</dd>
            </div>
            <div class="cx-receipt__row">
              <dt>文件</dt>
              <dd>
                {{ receipt?.name
                }}<span class="cx-receipt__dim"> · {{ receipt?.size }}</span>
              </dd>
            </div>
            <div class="cx-receipt__row">
              <dt>编号</dt>
              <dd class="cx-mono">#{{ doneId }}</dd>
            </div>
          </dl>

          <p class="cx-done__chain">
            它会出现在《{{ receipt?.course }}》的资料列表里，也能被关键词搜到。
          </p>

          <div
            class="cx-row"
            style="justify-content: center; margin-top: var(--cx-s-6)"
          >
            <CxButton
              variant="primary"
              iconRight="arrow-right"
              @click="
                router.push({ name: 'material-detail', params: { id: doneId } })
              "
            >
              查看这份资料
            </CxButton>
            <CxButton
              variant="secondary"
              icon="chat"
              @click="router.push({ name: 'discussions' })"
              >去讨论区说说它</CxButton
            >
            <CxButton variant="ghost" icon="upload" @click="reset"
              >再传一份</CxButton
            >
          </div>
        </CxReveal>

        <form v-else class="cx-form cx-card" @submit.prevent="submit">
          <!-- 文件区 -->
          <div
            class="cx-drop"
            :class="{
              'is-over': dragOver,
              'is-err': errors.file,
              'is-on': !!file,
            }"
            @dragover.prevent="dragOver = true"
            @dragleave.prevent="dragOver = false"
            @drop.prevent="onDrop"
            @click="($refs.input as HTMLInputElement)?.click()"
          >
            <input
              ref="input"
              class="cx-sr-only"
              type="file"
              @change="onPick"
            />
            <template v-if="file">
              <div class="cx-drop__file">
                <i class="cx-drop__ext">{{
                  extOf(file.name).slice(0, 4).toUpperCase() || "FILE"
                }}</i>
                <div class="cx-drop__info">
                  <p class="cx-drop__name">{{ file.name }}</p>
                  <p class="cx-drop__size cx-muted">
                    {{ formatBytes(file.size) }}
                  </p>
                </div>
                <button
                  type="button"
                  class="cx-drop__x"
                  aria-label="移除文件"
                  @click.stop="
                    file = null;
                    fileErr = '';
                  "
                >
                  <CxIcon name="close" :size="15" />
                </button>
              </div>
            </template>
            <template v-else>
              <CxEyeMascot
                :size="62"
                :mood="dragOver ? 'happy' : 'curious'"
                label="小薪在等你的文件"
              />
              <p class="cx-drop__t">把文件拖到这里，或点击选择</p>
              <p class="cx-drop__d cx-muted">
                笔记 / 真题 / 课件 / 经验，单个文件不超过 200MB
              </p>
              <p class="cx-drop__ban cx-mono">
                禁止 .exe .bat .cmd .sh .msi .jar .dll
              </p>
            </template>
          </div>
          <p v-if="errors.file" class="cx-field__hint cx-field__hint--error">
            <CxIcon name="alert" :size="14" /> {{ errors.file }}
          </p>

          <!-- 标题 -->
          <CxField
            v-model="title"
            label="标题"
            :error="errors.title"
            :maxlength="80"
            placeholder="如：数据结构期末复习笔记（2024 春）"
            hint="写清课程 + 内容 + 学期，别人更容易搜到"
          />

          <!-- 课程 -->
          <div class="cx-field">
            <label class="cx-field__label" for="course-select">所属课程</label>
            <div class="cx-lib__select">
              <CxIcon name="calendar" :size="16" />
              <select
                id="course-select"
                class="cx-select"
                v-model.number="courseId"
                :class="{ 'cx-select--error': errors.courseId }"
              >
                <option :value="0">请选择课程</option>
                <optgroup
                  v-for="g in grouped"
                  :key="g.semester"
                  :label="g.semester"
                >
                  <option v-for="c in g.courses" :key="c.id" :value="c.id">
                    {{ c.courseName }}
                  </option>
                </optgroup>
              </select>
            </div>
            <p
              v-if="errors.courseId"
              class="cx-field__hint cx-field__hint--error"
            >
              <CxIcon name="alert" :size="14" /> {{ errors.courseId }}
            </p>
            <p v-else-if="!courses.length" class="cx-field__hint">
              课程目录还没建好，可先联系管理员添加。
            </p>
          </div>

          <!-- 类型 -->
          <div class="cx-field">
            <span class="cx-field__label">资料类型</span>
            <CxTabs v-model="type" :items="typeItems" />
          </div>

          <div class="cx-two">
            <CxField
              v-model="major"
              label="专业（可选）"
              :maxlength="40"
              placeholder="如：软件工程"
            />
            <CxField
              v-model="grade"
              label="年级（可选）"
              :maxlength="20"
              placeholder="如：2023 级"
            />
          </div>

          <CxField
            v-model="description"
            label="说明（可选）"
            textarea
            :rows="4"
            :maxlength="500"
            placeholder="覆盖哪些章节、适合什么基础的人看、有没有答案…"
          />

          <div class="cx-form__foot">
            <p class="cx-muted" style="font-size: var(--cx-fs-micro)">
              上传代表你确认资料可以公开分享，不含涉密或个人隐私内容。
            </p>
            <CxButton
              type="submit"
              variant="primary"
              size="lg"
              :loading="uploading"
              :disabled="!canSubmit"
              icon="upload"
            >
              上传并上架
            </CxButton>
          </div>
        </form>

        <!-- 规则说明 -->
        <CxReveal class="cx-rules" :subtle="true">
          <div class="cx-rule">
            <p class="cx-eyebrow">Tip 01</p>
            <h3>标题带上学期和课程号</h3>
            <p class="cx-muted">
              「数据结构 0851003 期末笔记 2024春」比「笔记」好搜十倍。
            </p>
          </div>
          <div class="cx-rule">
            <p class="cx-eyebrow">Tip 02</p>
            <h3>真题记得标出处</h3>
            <p class="cx-muted">
              说明是哪一年的卷、有没有答案，别人判断起来更快。
            </p>
          </div>
          <div class="cx-rule">
            <p class="cx-eyebrow">Tip 03</p>
            <h3>图片类会自动预览</h3>
            <p class="cx-muted">
              png / jpg / gif / webp 会直接显示在详情页，其余格式需下载查看。
            </p>
          </div>
        </CxReveal>
      </div>

      <aside class="cx-aside">
        <CxUploadPanel
          :file="file"
          :uploading="uploading"
          :pct="pct"
          :done="!!doneId"
        />

        <CxAsideCard
          title="上传须知"
          icon="shield"
          hint="过了这关才不会白跑一次"
        >
          <CxCheckList :items="notice" accent />
        </CxAsideCard>

        <CxAsideCard
          title="支持的格式"
          icon="file"
          hint="禁用可执行与脚本类文件"
        >
          <div class="cx-fmt">
            <div v-for="g in formats" :key="g.g" class="cx-fmt__g">
              <p class="cx-fmt__k">{{ g.g }}</p>
              <div class="cx-fmt__row">
                <span v-for="e in g.items" :key="e" class="cx-fmt__e cx-mono"
                  >.{{ e }}</span
                >
              </div>
            </div>
          </div>
        </CxAsideCard>

        <CxAsideCard
          title="传完之后"
          icon="clock"
          hint="上架与下架都发生在这一条路上"
        >
          <ol class="cx-steps">
            <li><strong>立即上架</strong><span>所有人都能搜到、下到</span></li>
            <li>
              <strong>管理员核对</strong><span>不合规会被下架并写明原因</span>
            </li>
            <li>
              <strong>被下载与感谢</strong><span>数字会回到你自己的主页</span>
            </li>
          </ol>
        </CxAsideCard>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.cx-upload {
  padding: var(--cx-s-8) 0 var(--cx-s-9);
}
.cx-upload__main {
  min-width: 0;
}

/* 支持格式：分组列扩展名 */
.cx-fmt {
  display: flex;
  flex-direction: column;
  gap: 9px;
}
.cx-fmt__k {
  margin: 0 0 4px;
  font-size: 10.5px;
  letter-spacing: 0.08em;
  color: var(--cx-ink-3);
}
.cx-fmt__row {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.cx-fmt__e {
  padding: 2px 6px;
  border-radius: var(--cx-r-sm);
  background: var(--cx-surface-3);
  border: 0.5px solid var(--cx-line);
  font-size: 10.5px;
  color: var(--cx-ink-2);
}

/* 传完之后：竖排三步，左侧一条线串起来 */
.cx-steps {
  list-style: none;
  margin: 0;
  padding: 0 0 0 14px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  position: relative;
}
.cx-steps::before {
  content: "";
  position: absolute;
  left: 2px;
  top: 7px;
  bottom: 7px;
  width: 1px;
  background: var(--cx-line-2);
}
.cx-steps li {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 1px;
  font-size: var(--cx-fs-small);
}
.cx-steps li::before {
  content: "";
  position: absolute;
  left: -14px;
  top: 7px;
  width: 5px;
  height: 5px;
  border-radius: var(--cx-r-full);
  background: var(--cx-accent);
}
.cx-steps strong {
  color: var(--cx-ink);
}
.cx-steps span {
  color: var(--cx-ink-3);
  line-height: 1.5;
}
.cx-upload__title {
  font-size: clamp(36px, 4.6vw, 60px);
  margin: var(--cx-s-3) 0;
}
.cx-upload__lead {
  margin-bottom: var(--cx-s-7);
}
.cx-form {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-5);
  padding: var(--cx-s-6);
}
.cx-two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--cx-s-4);
}
.cx-form__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-4);
  padding-top: var(--cx-s-2);
}

.cx-drop {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--cx-s-2);
  padding: var(--cx-s-8) var(--cx-s-5);
  text-align: center;
  border-radius: var(--cx-r-xl);
  border: 1.5px dashed var(--cx-line-2);
  background: var(--cx-surface-2);
  color: var(--cx-ink-2);
  cursor: pointer;
  transition:
    border-color var(--cx-d-fast) var(--cx-ease),
    background-color var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-ease);
}
.cx-drop:hover {
  border-color: var(--cx-accent);
  background: var(--cx-accent-soft);
}
.cx-drop.is-over {
  border-color: var(--cx-accent);
  background: var(--cx-accent-soft);
  transform: scale(1.01);
}
.cx-drop.is-err {
  border-color: var(--cx-danger-line);
  background: var(--cx-danger-bg);
}
.cx-drop.is-on {
  border-style: solid;
  padding: var(--cx-s-4);
  align-items: stretch;
  text-align: left;
  cursor: default;
}
.cx-drop__t {
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
}
.cx-drop__d {
  font-size: var(--cx-fs-small);
}
.cx-drop__ban {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
  margin-top: var(--cx-s-2);
}
.cx-drop__file {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
}
.cx-drop__ext {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  border-radius: var(--cx-r-md);
  background: var(--cx-accent);
  color: #fff;
  font-size: 11px;
  font-weight: var(--cx-fw-hero);
  letter-spacing: 0.02em;
  font-family: var(--cx-font-mono);
}
.cx-drop__info {
  min-width: 0;
  flex: 1 1 auto;
}
.cx-drop__name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-drop__size {
  font-size: var(--cx-fs-micro);
}
.cx-drop__x {
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  color: var(--cx-ink-3);
  cursor: pointer;
}
.cx-drop__x:hover {
  color: var(--cx-danger-ink);
  border-color: var(--cx-danger-line);
}

.cx-lib__select {
  position: relative;
  display: flex;
  align-items: center;
}
.cx-lib__select > svg {
  position: absolute;
  left: 12px;
  color: var(--cx-ink-3);
  pointer-events: none;
}
.cx-lib__select .cx-select {
  padding-left: 36px;
}

.cx-done {
  position: relative;
  padding: var(--cx-s-8) var(--cx-s-6);
  text-align: center;
}
/* 塑上去的圆形印章：从上方放大落下、回弹、转到位。
   用统一蓝 --cx-accent（系统态），不跟分类色，也不另开一个绿色强调 */
.cx-done__stamp {
  position: absolute;
  top: var(--cx-s-6);
  right: var(--cx-s-6);
  display: grid;
  place-items: center;
  width: 68px;
  height: 68px;
  border: 2px solid var(--cx-accent);
  border-radius: 50%;
  color: var(--cx-accent);
  font-size: var(--cx-fs-micro);
  font-weight: var(--cx-fw-hero);
  letter-spacing: 0.06em;
  opacity: 1;
  transform: rotate(-10deg);
  animation: cx-stamp-in 620ms var(--cx-spring) 240ms both;
}
@keyframes cx-stamp-in {
  0% {
    opacity: 0;
    transform: scale(1.8) rotate(-24deg);
  }
  55% {
    opacity: 1;
    transform: scale(0.92) rotate(-8deg);
  }
  100% {
    opacity: 1;
    transform: scale(1) rotate(-10deg);
  }
}
.cx-done__ico {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  margin: 0 auto var(--cx-s-4);
  border-radius: 50%;
  background: var(--cx-mint-bg);
  color: var(--cx-mint-ink);
}
.cx-done__ico--mascot {
  width: auto;
  height: auto;
  background: none;
  color: inherit;
}
.cx-done__title {
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
}
.cx-done__text {
  font-size: var(--cx-fs-small);
  margin-top: 6px;
}
.cx-done__chain {
  margin-top: var(--cx-s-5);
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}

/* 回执：左标右值，逐行进场 */
.cx-receipt {
  max-width: 500px;
  margin: var(--cx-s-6) auto 0;
  text-align: left;
  border-top: 0.5px solid var(--cx-line);
}
.cx-receipt__row {
  display: grid;
  grid-template-columns: 58px minmax(0, 1fr);
  gap: var(--cx-s-4);
  align-items: baseline;
  padding: 10px 2px;
  border-bottom: 0.5px solid var(--cx-line);
  font-size: var(--cx-fs-small);
  animation: cx-row-in var(--cx-d-slow) var(--cx-ease-out) both;
}
.cx-receipt__row:nth-child(1) {
  animation-delay: 80ms;
}
.cx-receipt__row:nth-child(2) {
  animation-delay: 150ms;
}
.cx-receipt__row:nth-child(3) {
  animation-delay: 220ms;
}
.cx-receipt__row:nth-child(4) {
  animation-delay: 290ms;
}
.cx-receipt__row:nth-child(5) {
  animation-delay: 360ms;
}
.cx-receipt__row dt {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
}
.cx-receipt__row dd {
  margin: 0;
  color: var(--cx-ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-receipt__dim {
  color: var(--cx-ink-3);
}
.cx-receipt__tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 9px;
  border-radius: var(--cx-r-full);
  background: var(--cx-type);
  color: var(--cx-on-solid);
  font-size: var(--cx-fs-micro);
  font-weight: var(--cx-fw-strong);
}
@keyframes cx-row-in {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  .cx-done__stamp,
  .cx-receipt__row {
    animation: none;
    opacity: 1;
    transform: none;
  }
}

.cx-rules {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: var(--cx-s-4);
  margin-top: var(--cx-s-7);
}
.cx-rule {
  padding: var(--cx-s-5);
  border-radius: var(--cx-r-lg);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
}
.cx-rule h3 {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  margin: var(--cx-s-2) 0;
}
.cx-rule p {
  font-size: var(--cx-fs-small);
  line-height: 1.45;
}

@media (max-width: 640px) {
  .cx-form {
    padding: var(--cx-s-5) var(--cx-s-4);
  }
  .cx-two,
  .cx-form__foot {
    grid-template-columns: 1fr;
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
