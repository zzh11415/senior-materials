<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  commentDiscussion,
  deleteDiscussion,
  fetchDiscussion,
} from "@/api/discussions";
import type { PostCommentVO, PostDetailVO } from "@/types/api";
import { useUserStore } from "@/stores/user";
import { useToastStore } from "@/stores/toast";
import { useAuthGate } from "@/composables/useAuthGate";
import CxButton from "@/components/ui/CxButton.vue";
import CxField from "@/components/ui/CxField.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import { formatRelative } from "@/utils/format";

const route = useRoute();
const router = useRouter();
const user = useUserStore();
const toast = useToastStore();
const gate = useAuthGate();

const id = computed(() => Number(route.params.id) || 0);
const post = ref<PostDetailVO | null>(null);
const loading = ref(true);
const failed = ref(false);
const errMsg = ref("");

const draft = ref("");
const replyTo = ref<PostCommentVO | null>(null);
const sending = ref(false);
const confirmOpen = ref(false);
const deleting = ref(false);

const canManage = computed(
  () => !!user.user && (post.value?.userId === user.user.id || user.isAdmin),
);
const roots = computed(() =>
  (post.value?.comments || []).filter((c) => !c.parentId),
);
const childrenOf = (cid: number) =>
  (post.value?.comments || []).filter((c) => c.parentId === cid);

async function load() {
  loading.value = true;
  failed.value = false;
  post.value = null;
  try {
    post.value = await fetchDiscussion(id.value);
  } catch (e) {
    failed.value = true;
    errMsg.value =
      (e as { message?: string }).message || "帖子不存在或已被删除";
  } finally {
    loading.value = false;
  }
}

onMounted(load);
watch(id, load);

async function submit() {
  if (!gate.require()) return;
  const content = draft.value.trim();
  if (!content) {
    toast.error("先写点内容");
    return;
  }
  if (content.length > 1000) {
    toast.error("单条跟帖不超过 1000 字");
    return;
  }
  sending.value = true;
  try {
    await commentDiscussion(id.value, {
      content,
      parentId: replyTo.value?.id ?? null,
    });
    draft.value = "";
    replyTo.value = null;
    const fresh = await fetchDiscussion(id.value);
    post.value = fresh;
    toast.success("已跟帖");
  } catch (e) {
    toast.error((e as { message?: string }).message || "跟帖失败");
  } finally {
    sending.value = false;
  }
}

async function remove() {
  deleting.value = true;
  try {
    await deleteDiscussion(id.value);
    confirmOpen.value = false;
    toast.success("帖子已删除");
    await router.replace({ name: "discussions" });
  } catch (e) {
    toast.error((e as { message?: string }).message || "删除失败");
  } finally {
    deleting.value = false;
  }
}
</script>

<template>
  <div class="cx-post">
    <div class="cx-container cx-narrow">
      <div class="cx-post__top">
        <button class="cx-back" @click="router.push({ name: 'discussions' })">
          <CxIcon name="arrow-left" :size="16" /> 讨论区
        </button>
        <div v-if="canManage" class="cx-row">
          <CxButton
            variant="ghost"
            size="sm"
            icon="trash"
            @click="confirmOpen = true"
            >删除帖子</CxButton
          >
        </div>
      </div>

      <div v-if="loading" class="cx-post__skel">
        <CxSkeleton w="50%" h="28px" />
        <CxSkeleton w="30%" h="14px" />
        <CxSkeleton h="120px" r="20px" />
      </div>

      <div v-else-if="failed || !post" class="cx-card cx-post__failed">
        <p class="cx-eyebrow">Not found</p>
        <h1 class="cx-post__fail-t">这帖看不到了</h1>
        <p class="cx-muted">{{ errMsg }}</p>
        <div class="cx-row" style="margin-top: var(--cx-s-5)">
          <CxButton
            :to="{ name: 'discussions' }"
            variant="primary"
            iconRight="arrow-right"
            >回讨论区</CxButton
          >
        </div>
      </div>

      <template v-else>
        <CxReveal>
          <article class="cx-post__body cx-card">
            <h1 class="cx-post__title">{{ post.title }}</h1>
            <div class="cx-post__meta cx-muted">
              <CxAvatar :name="post.username" :size="26" />
              <span class="cx-post__author">{{ post.username }}</span>
              <i />
              <time :datetime="post.createdAt">{{
                formatRelative(post.createdAt)
              }}</time>
              <i />
              <span class="cx-nums">{{ post.commentCount }} 条跟帖</span>
            </div>
            <p class="cx-post__text">{{ post.content }}</p>
          </article>
        </CxReveal>

        <section class="cx-post__cmts">
          <h2 class="cx-post__sec-t">
            全部跟帖
            <span class="cx-muted cx-nums">{{ post.comments.length }}</span>
          </h2>

          <div class="cx-card cx-post__form">
            <div v-if="replyTo" class="cx-post__reply">
              <span class="cx-muted">回复 {{ replyTo.username }}</span>
              <button
                class="cx-post__reply-x"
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
              :maxlength="1000"
              :placeholder="user.isLoggedIn ? '说点什么…' : '登录后参与讨论'"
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
                @click="submit"
              >
                {{ user.isLoggedIn ? "跟帖" : "登录后跟帖" }}
              </CxButton>
            </div>
          </div>

          <p
            v-if="!roots.length"
            class="cx-muted"
            style="text-align: center; padding: var(--cx-s-6) 0"
          >
            还没人回过。你的一句话，可能正好是别人要的答案。
          </p>

          <ul v-else class="cx-post__list">
            <li v-for="c in roots" :key="c.id" class="cx-card cx-post__cmt">
              <div class="cx-post__cmt-row">
                <CxAvatar :name="c.username" :size="30" />
                <div class="cx-post__cmt-box">
                  <div class="cx-post__cmt-head">
                    <span class="cx-post__cmt-name">{{ c.username }}</span>
                    <span v-if="c.userId === post.userId" class="cx-post__badge"
                      >楼主</span
                    >
                    <time class="cx-muted">{{
                      formatRelative(c.createdAt)
                    }}</time>
                  </div>
                  <p class="cx-post__cmt-text">{{ c.content }}</p>
                  <button class="cx-link" @click="replyTo = c">回复</button>
                </div>
              </div>
              <ul v-if="childrenOf(c.id).length" class="cx-post__sub">
                <li
                  v-for="r in childrenOf(c.id)"
                  :key="r.id"
                  class="cx-post__cmt-row cx-post__cmt-row--sub"
                >
                  <CxAvatar :name="r.username" :size="24" />
                  <div class="cx-post__cmt-box">
                    <div class="cx-post__cmt-head">
                      <span class="cx-post__cmt-name">{{ r.username }}</span>
                      <time class="cx-muted">{{
                        formatRelative(r.createdAt)
                      }}</time>
                    </div>
                    <p class="cx-post__cmt-text">{{ r.content }}</p>
                    <button class="cx-link" @click="replyTo = r">回复</button>
                  </div>
                </li>
              </ul>
            </li>
          </ul>
        </section>
      </template>
    </div>

    <CxModal v-model:open="confirmOpen" title="删除这个帖子？">
      <p class="cx-body-2">
        删除后帖子不再出现在列表里，跟帖也会一并失效。这个操作不能撤销。
      </p>
      <template #foot>
        <CxButton variant="ghost" @click="confirmOpen = false">取消</CxButton>
        <CxButton
          variant="danger"
          :loading="deleting"
          icon="trash"
          @click="remove"
          >确认删除</CxButton
        >
      </template>
    </CxModal>
  </div>
</template>

<style scoped>
.cx-post {
  padding: var(--cx-s-6) 0 var(--cx-s-9);
}
.cx-post__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-3);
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
.cx-post__skel {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-post__failed {
  padding: var(--cx-s-8) var(--cx-s-6);
  text-align: center;
}
.cx-post__fail-t {
  font-size: var(--cx-fs-h2);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}

.cx-post__body {
  padding: var(--cx-s-7) var(--cx-s-6);
}
.cx-post__title {
  font-size: clamp(26px, 3.6vw, 40px);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  line-height: var(--cx-lh-title);
}
.cx-post__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--cx-fs-micro);
  margin: var(--cx-s-4) 0 var(--cx-s-5);
}
.cx-post__meta i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--cx-line-2);
}
.cx-post__author {
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink-2);
  font-size: var(--cx-fs-small);
}
.cx-post__text {
  font-size: var(--cx-fs-body);
  line-height: var(--cx-lh-body);
  white-space: pre-wrap;
  color: var(--cx-ink-2);
}

.cx-post__cmts {
  margin-top: var(--cx-s-7);
}
.cx-post__sec-t {
  font-size: var(--cx-fs-h3);
  font-weight: var(--cx-fw-hero);
  letter-spacing: var(--cx-ls-hero);
  margin-bottom: var(--cx-s-4);
}
.cx-post__form {
  padding: var(--cx-s-5);
  margin-bottom: var(--cx-s-5);
}
.cx-post__reply {
  display: flex;
  align-items: center;
  gap: var(--cx-s-2);
  font-size: var(--cx-fs-micro);
  margin-bottom: var(--cx-s-2);
}
.cx-post__reply-x {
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
.cx-post__list {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-post__cmt {
  padding: var(--cx-s-5);
}
.cx-post__cmt-row {
  display: flex;
  gap: var(--cx-s-3);
  align-items: flex-start;
}
.cx-post__cmt-row--sub {
  padding-left: 0;
}
.cx-post__cmt-box {
  flex: 1 1 auto;
  min-width: 0;
}
.cx-post__cmt-head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--cx-fs-micro);
  margin-bottom: 4px;
}
.cx-post__cmt-name {
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  color: var(--cx-ink);
}
.cx-post__badge {
  padding: 1px 6px;
  border-radius: var(--cx-r-full);
  background: var(--cx-accent-soft);
  color: var(--cx-accent-hover);
  font-weight: var(--cx-fw-strong);
}
.cx-post__cmt-text {
  font-size: var(--cx-fs-small);
  line-height: 1.5;
  color: var(--cx-ink-2);
  white-space: pre-wrap;
}
.cx-post__sub {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
  margin: var(--cx-s-4) 0 0 42px;
  padding-left: var(--cx-s-4);
  border-left: 0.5px solid var(--cx-line);
}

@media (max-width: 640px) {
  .cx-post__body {
    padding: var(--cx-s-6) var(--cx-s-4);
  }
}
</style>
