<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  downloadUrl,
  fetchMaterial,
  fetchMaterialComments,
  fetchMaterials,
  offlineMaterial,
  onlineMaterial,
  postMaterialComment,
  previewUrl,
  thanksMaterial,
  updateMaterial,
} from "@/api/materials";
import type { CommentVO, MaterialType, MaterialVO } from "@/types/api";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";
import { useAuthGate } from "@/composables/useAuthGate";
import CxButton from "@/components/ui/CxButton.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxChip from "@/components/ui/CxChip.vue";
import CxField from "@/components/ui/CxField.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxTabs from "@/components/ui/CxTabs.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import MaterialCard from "@/components/MaterialCard.vue";
import {
  IMG_EXT,
  TYPE_META,
  formatBytes,
  formatRelative,
  typeColorVar,
} from "@/utils/format";

const route = useRoute();
const router = useRouter();
const user = useUserStore();
const toast = useToastStore();
const gate = useAuthGate();

const id = computed(() => Number(route.params.id) || 0);

const m = ref<MaterialVO | null>(null);
const comments = ref<CommentVO[]>([]);
const related = ref<MaterialVO[]>([]);
const loading = ref(true);
const failed = ref(false);
const errMsg = ref("");

const thanked = ref(false);
const thanksBusy = ref(false);
const draft = ref("");
const replyTo = ref<CommentVO | null>(null);
const sending = ref(false);

const editOpen = ref(false);
const form = ref<{ title: string; type: MaterialType; description: string }>({
  title: "",
  type: 1,
  description: "",
});
const formErr = ref<{ title?: string }>({});
const saving = ref(false);

const isOwner = computed(
  () => !!user.user && m.value?.uploaderId === user.user.id,
);
const ext = computed(() =>
  (m.value?.extendName || "").toLowerCase().replace(/^\./, ""),
);
const previewKind = computed<"img" | "pdf" | "none">(() => {
  if (!m.value) return "none";
  if (IMG_EXT.includes(ext.value)) return "img";
  if (ext.value === "pdf") return "pdf";
  return "none";
});
const roots = computed(() => comments.value.filter((c) => !c.parentId));
const childrenOf = (cid: number) =>
  comments.value.filter((c) => c.parentId === cid);
const typeLabel = computed(() =>
  m.value ? TYPE_META[m.value.type].label : "",
);
const typeItems = computed(() =>
  ([1, 2, 3, 4, 5] as MaterialType[]).map((t) => ({
    value: t,
    label: TYPE_META[t].label,
  })),
);

async function load() {
  loading.value = true;
  failed.value = false;
  m.value = null;
  comments.value = [];
  related.value = [];
  try {
    const detail = await fetchMaterial(id.value);
    m.value = detail;
    const [cm, rl] = await Promise.allSettled([
      fetchMaterialComments(id.value, { page: 1, size: 50 }),
      detail.courseId
        ? fetchMaterials({ courseId: detail.courseId, page: 1, size: 7 })
        : Promise.resolve(null),
    ]);
    if (cm.status === "fulfilled") comments.value = cm.value.list;
    if (rl.status === "fulfilled" && rl.value) {
      related.value = rl.value.list
        .filter((x) => x.id !== detail.id)
        .slice(0, 4);
    }
  } catch (e) {
    failed.value = true;
    errMsg.value =
      (e as { message?: string }).message || "资料不存在或已被下架";
  } finally {
    loading.value = false;
  }
}

onMounted(load);
watch(id, load);

async function onThanks() {
  if (!gate.require()) return;
  if (thanksBusy.value || thanked.value) return;
  thanksBusy.value = true;
  try {
    const res = await thanksMaterial(id.value);
    thanked.value = true;
    if (m.value) m.value.thanksCount = res.thanksCount;
    toast.success("已送出感谢");
  } catch (e) {
    const err = e as { code?: number; message?: string };
    if (
      err.code === 409 ||
      err.code === 4006 ||
      /感谢/.test(err.message || "")
    ) {
      thanked.value = true;
      toast.info("你已经感谢过这份资料了");
    } else {
      toast.error(err.message || "感谢失败");
    }
  } finally {
    thanksBusy.value = false;
  }
}

async function onSubmit() {
  if (!gate.require()) return;
  const content = draft.value.trim();
  if (!content) {
    toast.error("先写点什么再发送");
    return;
  }
  sending.value = true;
  try {
    await postMaterialComment(id.value, {
      content,
      parentId: replyTo.value?.id ?? null,
    });
    draft.value = "";
    replyTo.value = null;
    const res = await fetchMaterialComments(id.value, { page: 1, size: 50 });
    comments.value = res.list;
    toast.success("评论已发布");
  } catch (e) {
    toast.error((e as { message?: string }).message || "评论失败");
  } finally {
    sending.value = false;
  }
}

function openEdit() {
  if (!m.value) return;
  form.value = {
    title: m.value.title,
    type: m.value.type,
    description: m.value.description || "",
  };
  formErr.value = {};
  editOpen.value = true;
}

async function onSave() {
  if (!form.value.title.trim()) {
    formErr.value = { title: "标题不能为空" };
    return;
  }
  saving.value = true;
  try {
    await updateMaterial(id.value, {
      title: form.value.title.trim(),
      type: form.value.type,
      description: form.value.description.trim() || undefined,
    });
    editOpen.value = false;
    toast.success("已保存");
    await load();
  } catch (e) {
    toast.error((e as { message?: string }).message || "保存失败");
  } finally {
    saving.value = false;
  }
}

async function onToggleStatus() {
  if (!m.value) return;
  const off = m.value.status === 0;
  try {
    if (off) await offlineMaterial(id.value);
    else await onlineMaterial(id.value);
    m.value.status = off ? 1 : 0;
    toast.success(off ? "资料已下架（仅自己可见）" : "资料已重新上架");
  } catch (e) {
    toast.error((e as { message?: string }).message || "操作失败");
  }
}

function onDownloadClick() {
  toast.info("开始下载，浏览器会显示进度");
}
</script>

<template>
  <div class="cx-detail">
    <div class="cx-container">
      <!-- 返回 -->
      <div class="cx-detail__top">
        <button class="cx-back" @click="router.back()">
          <CxIcon name="arrow-left" :size="16" /> 返回
        </button>
        <span v-if="m" class="cx-detail__crumb cx-muted"
          >资料库 / {{ m.courseName || "未归属课程" }} / {{ typeLabel }}</span
        >
      </div>

      <!-- 加载骨架 -->
      <div v-if="loading" class="cx-detail__skeleton">
        <CxSkeleton w="120px" h="16px" />
        <CxSkeleton w="70%" h="34px" />
        <CxSkeleton w="40%" h="16px" />
        <CxSkeleton h="320px" r="24px" />
      </div>

      <!-- 失败 -->
      <div v-else-if="failed || !m" class="cx-detail__failed cx-card">
        <p class="cx-eyebrow">Unavailable</p>
        <h1 class="cx-detail__fail-title">这份资料看不到了</h1>
        <p class="cx-lead">可能已被作者下架，或链接不正确。</p>
        <p
          v-if="errMsg"
          class="cx-muted cx-mono"
          style="font-size: var(--cx-fs-micro)"
        >
          {{ errMsg }}
        </p>
        <div class="cx-row" style="margin-top: var(--cx-s-5)">
          <CxButton
            :to="{ name: 'materials' }"
            variant="primary"
            iconRight="arrow-right"
            >回到资料库</CxButton
          >
        </div>
      </div>

      <template v-else>
        <!-- 已下架提示（作者视角） -->
        <div v-if="m.status === 1" class="cx-offline">
          <CxIcon name="alert" :size="18" />
          <div>
            <strong>该资料当前已下架。</strong>
            <span class="cx-muted">
              {{ m.offlineReason || "作者或管理员未填写原因" }}
            </span>
          </div>
        </div>

        <!-- 头部 -->
        <header class="cx-detail__head">
          <div class="cx-detail__head-l">
            <div class="cx-row">
              <i
                class="cx-detail__dot"
                :style="{ background: typeColorVar(m.type) }"
              />
              <span class="cx-eyebrow">{{ typeLabel }}</span>
              <CxChip v-if="m.grade" :label="m.grade" tone="quiet" />
              <CxChip v-if="m.major" :label="m.major" tone="quiet" />
            </div>
            <h1 class="cx-detail__title cx-mask-line is-in">
              <span>{{ m.title }}</span>
            </h1>
            <div class="cx-detail__meta cx-muted">
              <span class="cx-detail__course">{{
                m.courseName || "未归属课程"
              }}</span>
              <i />
              <span>{{ formatBytes(m.fileSize) }}</span>
              <i />
              <span class="cx-mono">{{ m.extendName }}</span>
              <i />
              <time :datetime="m.createdAt"
                >{{ formatRelative(m.createdAt) }} 上传</time
              >
            </div>
            <div class="cx-detail__uploader">
              <CxAvatar :name="m.uploaderName || '匿名学长'" :size="34" />
              <div>
                <p class="cx-detail__uploader-name">
                  {{ m.uploaderName || "匿名学长" }}
                </p>
                <p class="cx-detail__uploader-sub cx-muted">上传者</p>
              </div>
              <div v-if="isOwner" class="cx-row" style="margin-left: auto">
                <CxButton
                  variant="ghost"
                  size="sm"
                  icon="edit"
                  @click="openEdit"
                  >编辑</CxButton
                >
                <CxButton
                  :variant="m.status === 0 ? 'ghost' : 'secondary'"
                  size="sm"
                  :icon="m.status === 0 ? 'eye' : 'check'"
                  @click="onToggleStatus"
                  >{{ m.status === 0 ? "下架" : "重新上架" }}</CxButton
                >
              </div>
            </div>
          </div>

          <div class="cx-detail__nums cx-card cx-card--flat">
            <p class="cx-detail__num cx-nums">{{ m.downloadCount }}</p>
            <p class="cx-detail__num-label">次下载</p>
            <div class="cx-hr" style="margin: var(--cx-s-4) 0" />
            <p class="cx-detail__num cx-nums">
              {{ m.thanksCount + (thanked ? 1 : 0) }}
            </p>
            <p class="cx-detail__num-label">次感谢</p>
          </div>
        </header>

        <!-- 操作条 -->
        <div class="cx-detail__acts">
          <a class="cx-dl" :href="downloadUrl(m.id)" @click="onDownloadClick">
            <CxIcon name="download" :size="18" />
            <span>下载资料</span>
          </a>
          <button
            class="cx-thanks"
            :class="{ 'is-on': thanked }"
            :disabled="thanked"
            @click="onThanks"
          >
            <CxIcon :name="thanked ? 'check' : 'heart'" :size="18" />
            <span>{{ thanked ? "已感谢" : "感谢学长" }}</span>
          </button>
          <span class="cx-detail__acts-note cx-muted"
            >下载会打开浏览器原生下载，进度由浏览器显示。</span
          >
        </div>

        <!-- 主体：预览 + 侧栏 -->
        <div class="cx-detail__body">
          <CxReveal class="cx-detail__main">
            <section class="cx-panel cx-card">
              <div class="cx-panel__head">
                <h2 class="cx-panel__title">在线预览</h2>
                <span
                  class="cx-muted cx-mono"
                  style="font-size: var(--cx-fs-micro)"
                  >{{ m.fileName }}</span
                >
              </div>
              <div class="cx-preview" :class="`cx-preview--${previewKind}`">
                <img
                  v-if="previewKind === 'img'"
                  class="cx-preview__img"
                  :src="previewUrl(m.id)"
                  :alt="m.title"
                />
                <iframe
                  v-else-if="previewKind === 'pdf'"
                  class="cx-preview__frame"
                  :src="previewUrl(m.id)"
                  :title="m.title"
                  loading="lazy"
                />
                <div v-else class="cx-preview__none">
                  <CxIcon name="file" :size="30" />
                  <p class="cx-preview__none-t">这种格式不支持在线预览</p>
                  <p class="cx-muted">
                    {{ m.extendName }} 文件需要下载后打开。
                  </p>
                  <a
                    class="cx-dl cx-dl--sm"
                    :href="downloadUrl(m.id)"
                    @click="onDownloadClick"
                  >
                    <CxIcon name="download" :size="15" /> 下载查看
                  </a>
                </div>
              </div>
            </section>

            <section v-if="m.description" class="cx-panel cx-card">
              <div class="cx-panel__head">
                <h2 class="cx-panel__title">学长说明</h2>
              </div>
              <p class="cx-panel__text">{{ m.description }}</p>
            </section>

            <!-- 评论 -->
            <section class="cx-panel cx-card">
              <div class="cx-panel__head">
                <h2 class="cx-panel__title">
                  评论
                  <span class="cx-muted cx-nums">{{ comments.length }}</span>
                </h2>
              </div>

              <div class="cx-cmt-form">
                <div v-if="replyTo" class="cx-cmt-reply">
                  <span class="cx-muted">回复 {{ replyTo.username }}</span>
                  <button
                    class="cx-cmt-reply__x"
                    aria-label="取消回复"
                    @click="replyTo = null"
                  >
                    <CxIcon name="close" :size="14" />
                  </button>
                </div>
                <CxField
                  v-model="draft"
                  textarea
                  :rows="3"
                  :maxlength="500"
                  :placeholder="
                    user.isLoggedIn
                      ? '说点什么…（课程难度、重点章节、补充说明）'
                      : '登录后参与讨论'
                  "
                />
                <div
                  class="cx-row"
                  style="justify-content: flex-end; margin-top: var(--cx-s-3)"
                >
                  <CxButton
                    variant="primary"
                    size="sm"
                    :loading="sending"
                    icon="send"
                    @click="onSubmit"
                  >
                    {{ user.isLoggedIn ? "发表评论" : "登录后评论" }}
                  </CxButton>
                </div>
              </div>

              <p
                v-if="!roots.length"
                class="cx-muted"
                style="padding: var(--cx-s-5) 0; text-align: center"
              >
                还没有评论。第一个问问题的人，通常能问到最关键的点。
              </p>

              <ul v-else class="cx-cmts">
                <li v-for="c in roots" :key="c.id" class="cx-cmt">
                  <div class="cx-cmt__row">
                    <CxAvatar :name="c.username" :size="30" />
                    <div class="cx-cmt__box">
                      <div class="cx-cmt__head">
                        <span class="cx-cmt__name">{{ c.username }}</span>
                        <span
                          v-if="c.userId === m.uploaderId"
                          class="cx-cmt__badge"
                          >作者</span
                        >
                        <time class="cx-muted cx-fs-micro">{{
                          formatRelative(c.createdAt)
                        }}</time>
                      </div>
                      <p class="cx-cmt__text">{{ c.content }}</p>
                      <div v-if="isOwner" class="cx-cmt__acts">
                        <button class="cx-link" @click="replyTo = c">
                          回复
                        </button>
                      </div>
                    </div>
                  </div>
                  <ul v-if="childrenOf(c.id).length" class="cx-cmts__sub">
                    <li
                      v-for="r in childrenOf(c.id)"
                      :key="r.id"
                      class="cx-cmt cx-cmt--sub"
                    >
                      <div class="cx-cmt__row">
                        <CxAvatar :name="r.username" :size="24" />
                        <div class="cx-cmt__box">
                          <div class="cx-cmt__head">
                            <span class="cx-cmt__name">{{ r.username }}</span>
                            <span v-if="r.replyToUsername" class="cx-muted"
                              >回复 {{ r.replyToUsername }}</span
                            >
                            <time class="cx-muted">{{
                              formatRelative(r.createdAt)
                            }}</time>
                          </div>
                          <p class="cx-cmt__text">{{ r.content }}</p>
                        </div>
                      </div>
                    </li>
                  </ul>
                </li>
              </ul>
            </section>
          </CxReveal>

          <aside class="cx-detail__side">
            <div class="cx-side-card cx-card cx-card--flat">
              <p class="cx-eyebrow">File</p>
              <h3 class="cx-side-card__name">{{ m.fileName }}</h3>
              <dl class="cx-side-card__dl">
                <div>
                  <dt>大小</dt>
                  <dd class="cx-nums">{{ formatBytes(m.fileSize) }}</dd>
                </div>
                <div>
                  <dt>类型</dt>
                  <dd>{{ typeLabel }}</dd>
                </div>
                <div>
                  <dt>课程</dt>
                  <dd>{{ m.courseName || "—" }}</dd>
                </div>
                <div v-if="m.major">
                  <dt>专业</dt>
                  <dd>{{ m.major }}</dd>
                </div>
                <div v-if="m.grade">
                  <dt>年级</dt>
                  <dd>{{ m.grade }}</dd>
                </div>
                <div>
                  <dt>上传</dt>
                  <dd>{{ formatRelative(m.createdAt) }}</dd>
                </div>
              </dl>
              <a
                class="cx-dl cx-dl--block"
                :href="downloadUrl(m.id)"
                @click="onDownloadClick"
              >
                <CxIcon name="download" :size="16" /> 下载
              </a>
              <button
                class="cx-thanks cx-thanks--block"
                :class="{ 'is-on': thanked }"
                :disabled="thanked"
                @click="onThanks"
              >
                <CxIcon :name="thanked ? 'check' : 'heart'" :size="16" />
                <span>{{ thanked ? "已感谢" : "感谢" }}</span>
              </button>
            </div>

            <!-- 生态闭环：看完资料有问题，直接带到讨论区 -->
            <div class="cx-side-card cx-card cx-card--flat">
              <p class="cx-eyebrow">Ask</p>
              <h3 class="cx-side-card__title">没看明白？直接问</h3>
              <p class="cx-side-card__note cx-muted">
                把卡住的那一步写清楚，学长和同班的人看得到。
              </p>
              <CxButton
                variant="secondary"
                icon="chat"
                block
                :to="{ name: 'discussions', query: { ask: m.title } }"
                >去讨论区提问</CxButton
              >
            </div>

            <div
              v-if="related.length"
              class="cx-side-card cx-card cx-card--flat"
            >
              <p class="cx-eyebrow">Same course</p>
              <h3 class="cx-side-card__title">同一门课的其他资料</h3>
              <div class="cx-side-list">
                <MaterialCard v-for="r in related" :key="r.id" :m="r" compact />
              </div>
            </div>
          </aside>
        </div>
      </template>
    </div>

    <!-- 编辑弹窗 -->
    <CxModal v-model:open="editOpen" title="编辑资料">
      <div class="cx-stack">
        <CxField
          v-model="form.title"
          label="标题"
          :error="formErr.title"
          :maxlength="80"
        />
        <div class="cx-field">
          <span class="cx-field__label">资料类型</span>
          <CxTabs v-model="form.type" :items="typeItems" />
        </div>
        <CxField
          v-model="form.description"
          label="说明"
          textarea
          :rows="4"
          :maxlength="500"
          hint="可以补充重点章节、适用年级等信息"
        />
      </div>
      <template #foot>
        <CxButton variant="ghost" @click="editOpen = false">取消</CxButton>
        <CxButton
          variant="primary"
          :loading="saving"
          icon="check"
          @click="onSave"
          >保存</CxButton
        >
      </template>
    </CxModal>
  </div>
</template>

<style scoped>
.cx-detail {
  padding: var(--cx-s-6) 0 var(--cx-s-9);
}
.cx-detail__top {
  display: flex;
  align-items: center;
  gap: var(--cx-s-4);
  padding-bottom: var(--cx-s-5);
}
.cx-back {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  color: var(--cx-ink-2);
  font-size: var(--cx-fs-small);
  cursor: pointer;
  transition:
    transform var(--cx-d-micro) var(--cx-ease),
    background-color var(--cx-d-micro) var(--cx-ease);
}
.cx-back:hover {
  transform: translateX(-2px);
  background: var(--cx-surface-3);
}
.cx-detail__crumb {
  font-size: var(--cx-fs-micro);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-detail__skeleton {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-detail__failed {
  padding: var(--cx-s-8) var(--cx-s-6);
  text-align: center;
}
.cx-detail__fail-title {
  font-size: var(--cx-fs-h2);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  margin: var(--cx-s-3) 0;
}

.cx-offline {
  display: flex;
  gap: var(--cx-s-3);
  align-items: flex-start;
  padding: var(--cx-s-4);
  border-radius: var(--cx-r-lg);
  background: var(--cx-danger-bg);
  border: 0.5px solid var(--cx-danger-line);
  color: var(--cx-danger-ink);
  font-size: var(--cx-fs-small);
  margin-bottom: var(--cx-s-5);
}

.cx-detail__head {
  display: flex;
  gap: var(--cx-s-6);
  align-items: flex-start;
  justify-content: space-between;
}
.cx-detail__head-l {
  flex: 1 1 auto;
  min-width: 0;
}
.cx-detail__dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}
.cx-detail__title {
  font-size: clamp(30px, 4.4vw, 52px);
  margin: var(--cx-s-3) 0 var(--cx-s-4);
}
.cx-detail__title .cx-mask-line > span {
  transform: none;
  filter: none;
  opacity: 1;
}
.cx-detail__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  font-size: var(--cx-fs-small);
}
.cx-detail__meta i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--cx-line-2);
}
.cx-detail__course {
  color: var(--cx-accent);
  font-weight: var(--cx-fw-strong);
}
.cx-detail__uploader {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  margin-top: var(--cx-s-5);
}
.cx-detail__uploader-name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
}
.cx-detail__uploader-sub {
  font-size: var(--cx-fs-micro);
}
.cx-detail__nums {
  flex: 0 0 auto;
  width: 140px;
  padding: var(--cx-s-5);
  text-align: center;
}
.cx-detail__num {
  font-size: 40px;
  font-weight: var(--cx-fw-hero);
  letter-spacing: -0.03em;
  line-height: 1;
}
.cx-detail__num-label {
  font-size: var(--cx-fs-micro);
  color: var(--cx-ink-3);
  margin-top: 6px;
}

.cx-detail__acts {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--cx-s-3);
  margin: var(--cx-s-6) 0 var(--cx-s-7);
  padding: var(--cx-s-4);
  border-radius: var(--cx-r-xl);
  background: var(--cx-surface);
  border: 0.5px solid var(--cx-line);
}
.cx-detail__acts-note {
  font-size: var(--cx-fs-micro);
  margin-left: auto;
}
.cx-dl {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: var(--cx-r-full);
  background: var(--cx-accent);
  color: #fff;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  transition:
    background-color var(--cx-d-fast) var(--cx-ease),
    transform var(--cx-d-fast) var(--cx-ease);
}
.cx-dl:hover {
  background: var(--cx-accent-hover);
  transform: translateY(-1px);
}
.cx-dl--sm {
  padding: 7px 14px;
  font-size: var(--cx-fs-micro);
}
.cx-dl--block {
  display: flex;
  justify-content: center;
  width: 100%;
  margin-top: var(--cx-s-4);
}
.cx-thanks {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line-2);
  background: transparent;
  color: var(--cx-ink);
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  cursor: pointer;
  transition:
    border-color var(--cx-d-fast) var(--cx-ease),
    color var(--cx-d-fast) var(--cx-ease),
    background-color var(--cx-d-fast) var(--cx-ease);
}
.cx-thanks:hover:not(:disabled) {
  border-color: var(--cx-danger-line);
  color: var(--cx-danger-ink);
  background: var(--cx-danger-bg);
}
.cx-thanks.is-on,
.cx-thanks:disabled {
  border-color: var(--cx-mint-line);
  color: var(--cx-mint-ink);
  background: var(--cx-mint-bg);
  cursor: default;
}
.cx-thanks--block {
  justify-content: center;
  width: 100%;
  margin-top: var(--cx-s-2);
}

.cx-detail__body {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: var(--cx-s-6);
  align-items: start;
}
.cx-detail__main {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-5);
  min-width: 0;
}
.cx-panel {
  padding: var(--cx-s-5);
}
.cx-panel__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-3);
  margin-bottom: var(--cx-s-4);
}
.cx-panel__title {
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
}
.cx-panel__text {
  font-size: var(--cx-fs-small);
  line-height: var(--cx-lh-body);
  white-space: pre-wrap;
  color: var(--cx-ink-2);
}

.cx-preview {
  border-radius: var(--cx-r-lg);
  overflow: hidden;
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface-2);
}
.cx-preview__img {
  display: block;
  width: 100%;
  max-height: 72vh;
  object-fit: contain;
  background: #fff;
}
.cx-preview__frame {
  display: block;
  width: 100%;
  height: 68vh;
  border: 0;
  background: #fff;
}
.cx-preview__none {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--cx-s-2);
  padding: var(--cx-s-8) var(--cx-s-5);
  text-align: center;
  color: var(--cx-ink-3);
}
.cx-preview__none-t {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
}
.cx-preview__none .cx-dl--sm {
  margin-top: var(--cx-s-3);
}

.cx-cmt-form {
  padding-bottom: var(--cx-s-5);
  border-bottom: 0.5px solid var(--cx-line);
}
.cx-cmt-reply {
  display: flex;
  align-items: center;
  gap: var(--cx-s-2);
  font-size: var(--cx-fs-micro);
  margin-bottom: var(--cx-s-2);
}
.cx-cmt-reply__x {
  display: inline-grid;
  place-items: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
  color: var(--cx-ink-3);
  cursor: pointer;
}
.cx-cmts {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-5);
  padding-top: var(--cx-s-5);
}
.cx-cmt__row {
  display: flex;
  gap: var(--cx-s-3);
  align-items: flex-start;
}
.cx-cmt__box {
  flex: 1 1 auto;
  min-width: 0;
}
.cx-cmt__head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--cx-fs-micro);
  margin-bottom: 4px;
}
.cx-cmt__name {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
  font-size: var(--cx-fs-small);
}
.cx-cmt__badge {
  padding: 1px 6px;
  border-radius: var(--cx-r-full);
  background: var(--cx-accent-soft);
  color: var(--cx-accent-hover);
  font-weight: var(--cx-fw-strong);
}
.cx-cmt__text {
  font-size: var(--cx-fs-small);
  line-height: 1.5;
  color: var(--cx-ink-2);
  white-space: pre-wrap;
}
.cx-cmt__acts {
  margin-top: 6px;
}
.cx-cmts__sub {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
  margin: var(--cx-s-4) 0 0 42px;
  padding-left: var(--cx-s-4);
  border-left: 0.5px solid var(--cx-line);
}
.cx-cmt--sub .cx-cmt__head {
  flex-wrap: wrap;
}

.cx-detail__side {
  position: sticky;
  top: 88px;
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-side-card {
  padding: var(--cx-s-5);
}
.cx-side-card__name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  margin: var(--cx-s-2) 0 var(--cx-s-4);
  word-break: break-all;
}
.cx-side-card__dl {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.cx-side-card__dl > div {
  display: flex;
  justify-content: space-between;
  gap: var(--cx-s-3);
  font-size: var(--cx-fs-micro);
}
.cx-side-card__dl dt {
  color: var(--cx-ink-3);
}
.cx-side-card__dl dd {
  font-weight: var(--cx-fw-strong);
  text-align: right;
}
.cx-side-card__title {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  margin: var(--cx-s-2) 0 var(--cx-s-4);
}
.cx-side-card__note {
  font-size: var(--cx-fs-micro);
  line-height: 1.55;
  margin: calc(var(--cx-s-4) * -1) 0 var(--cx-s-4);
}
.cx-side-card__note + .cx-btn {
  width: 100%;
}
.cx-side-list {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-side-list :deep(.cx-mat) {
  padding: var(--cx-s-4);
}

@media (max-width: 1024px) {
  .cx-detail__body {
    grid-template-columns: minmax(0, 1fr);
  }
  .cx-detail__side {
    position: static;
  }
}
@media (max-width: 640px) {
  .cx-detail__head {
    flex-direction: column;
  }
  .cx-detail__nums {
    width: 100%;
    display: flex;
    justify-content: space-around;
    align-items: center;
  }
  .cx-detail__num-label {
    margin-top: 0;
  }
  .cx-detail__acts-note {
    display: none;
  }
}
@media (prefers-reduced-motion: reduce) {
  .cx-preview__frame,
  .cx-preview__img {
    height: auto;
  }
}
</style>
