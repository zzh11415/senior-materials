<script setup lang="ts">
import { onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { createDiscussion, fetchDiscussions } from "@/api/discussions";
import type { PostVO } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import { useAuthGate } from "@/composables/useAuthGate";
import CxButton from "@/components/ui/CxButton.vue";
import CxField from "@/components/ui/CxField.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxPager from "@/components/ui/CxPager.vue";
import CxEmpty from "@/components/ui/CxEmpty.vue";
import CxAvatar from "@/components/ui/CxAvatar.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import { formatRelative } from "@/utils/format";

const route = useRoute();
const router = useRouter();
const toast = useToastStore();
const gate = useAuthGate();

const SIZE = 10;
const list = ref<PostVO[]>([]);
const total = ref(0);
const page = ref(1);
const keyword = ref("");
const loading = ref(true);

const composer = ref(false);
const form = ref({ title: "", content: "" });
const formErr = ref<{ title?: string; content?: string }>({});
const submitting = ref(false);

async function load() {
  loading.value = true;
  try {
    const res = await fetchDiscussions({
      keyword: keyword.value || undefined,
      page: page.value,
      size: SIZE,
    });
    list.value = res.list;
    total.value = res.total;
  } catch (e) {
    toast.error((e as { message?: string }).message || "讨论区加载失败");
  } finally {
    loading.value = false;
  }
}

let timer: ReturnType<typeof setTimeout> | null = null;
watch(keyword, () => {
  if (timer) clearTimeout(timer);
  timer = setTimeout(() => {
    page.value = 1;
    load();
  }, 350);
});
watch(page, load);

function syncFromUrl() {
  page.value = Number(route.query.page) > 0 ? Number(route.query.page) : 1;
  keyword.value =
    typeof route.query.keyword === "string" ? route.query.keyword : "";
}

onMounted(() => {
  syncFromUrl();
  load();
  /* 从资料详情页的“关于这份资料提问”过来：直接把标题填好 */
  const ask = route.query.ask;
  if (typeof ask === "string" && ask.trim()) {
    usePrompt(`关于《${ask.trim().slice(0, 40)}》，我想问——`);
  }
});

function openComposer() {
  if (!gate.require()) return;
  formErr.value = {};
  composer.value = true;
}

/** 从详情页带着问题过来：先过登录门，再把标题填进去 */
function usePrompt(t: string) {
  openComposer();
  if (composer.value) form.value.title = t;
}

async function submit() {
  const t = form.value.title.trim();
  const c = form.value.content.trim();
  const e: { title?: string; content?: string } = {};
  if (!t) e.title = "写个标题，别人才知道要不要点进来";
  if (t.length > 50) e.title = "标题不超过 50 字";
  if (!c) e.content = "正文不能为空";
  if (c.length > 2000) e.content = "正文不超过 2000 字";
  formErr.value = e;
  if (Object.keys(e).length) return;

  submitting.value = true;
  try {
    const res = await createDiscussion({ title: t, content: c });
    composer.value = false;
    form.value = { title: "", content: "" };
    toast.success("已发布");
    await router.push({ name: "post-detail", params: { id: res.id } });
  } catch (err) {
    toast.error((err as { message?: string }).message || "发布失败");
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <div class="cx-disc">
    <div class="cx-container cx-container--max">
      <div class="cx-disc__main">
        <div
          class="cx-between"
          style="align-items: flex-end; gap: var(--cx-s-4); flex-wrap: wrap"
        >
          <CxReveal>
            <p class="cx-eyebrow">Discussions</p>
            <h1 class="cx-disc__title">讨论区</h1>
            <p class="cx-disc__lead cx-lead">
              选课、备考、专业方向的问题，都可以开一帖。
            </p>
          </CxReveal>
          <CxButton variant="primary" icon="plus" @click="openComposer"
            >发起讨论</CxButton
          >
        </div>

        <CxReveal class="cx-disc__bar" :subtle="true">
          <CxField
            v-model="keyword"
            type="search"
            placeholder="搜索标题或正文…"
            icon="search"
          />
          <span
            class="cx-muted cx-nums"
            style="font-size: var(--cx-fs-micro); white-space: nowrap"
          >
            {{ loading ? "加载中…" : `共 ${total} 帖` }}
          </span>
        </CxReveal>

        <div v-if="loading" class="cx-disc__list">
          <div
            v-for="i in 5"
            :key="i"
            class="cx-card"
            style="padding: var(--cx-s-5); min-height: 96px"
          >
            <CxSkeleton w="60%" h="18px" />
            <CxSkeleton w="90%" h="14px" />
            <CxSkeleton w="30%" h="12px" />
          </div>
        </div>

        <div v-else-if="list.length" class="cx-disc__list">
          <CxReveal
            v-for="(p, i) in list"
            :key="p.id"
            :delay="Math.min(i, 5) * 50"
            :subtle="true"
          >
            <RouterLink
              class="cx-prow cx-card cx-lift"
              :to="{ name: 'post-detail', params: { id: p.id } }"
            >
              <div class="cx-prow__main">
                <h2 class="cx-prow__title">{{ p.title }}</h2>
                <p class="cx-prow__excerpt">{{ p.content }}</p>
                <div class="cx-prow__meta cx-muted">
                  <CxAvatar :name="p.username" :size="20" />
                  <span>{{ p.username }}</span>
                  <i />
                  <time :datetime="p.createdAt">{{
                    formatRelative(p.createdAt)
                  }}</time>
                </div>
              </div>
              <div class="cx-prow__count">
                <CxIcon name="chat" :size="16" />
                <span class="cx-nums">{{ p.commentCount }}</span>
              </div>
            </RouterLink>
          </CxReveal>
        </div>

        <CxEmpty
          v-else
          icon="chat"
          title="还没有讨论"
          text="开第一帖，把你在群里问过的问题写下来。"
        >
          <CxButton
            variant="secondary"
            size="sm"
            icon="plus"
            @click="openComposer"
            >发起讨论</CxButton
          >
        </CxEmpty>

        <CxPager
          :page="page"
          :total="total"
          :size="SIZE"
          @update:page="(p) => (page = p)"
        />
      </div>
    </div>

    <CxModal v-model:open="composer" title="发起讨论">
      <div class="cx-stack">
        <CxField
          v-model="form.title"
          label="标题"
          :error="formErr.title"
          :maxlength="50"
          placeholder="如：数据结构期末会考红黑树吗？"
        />
        <CxField
          v-model="form.content"
          label="正文"
          textarea
          :rows="6"
          :maxlength="2000"
          :error="formErr.content"
          placeholder="补充背景：哪门课、哪个老师、你已经查到了什么…"
        />
      </div>
      <template #foot>
        <CxButton variant="ghost" @click="composer = false">取消</CxButton>
        <CxButton
          variant="primary"
          :loading="submitting"
          icon="send"
          @click="submit"
          >发布</CxButton
        >
      </template>
    </CxModal>
  </div>
</template>

<style scoped>
.cx-disc {
  padding: var(--cx-s-8) 0 var(--cx-s-9);
}
.cx-disc__main {
  min-width: 0;
}
.cx-disc__title {
  font-size: clamp(36px, 4.6vw, 60px);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}
.cx-disc__lead {
  margin-bottom: var(--cx-s-6);
}
.cx-disc__bar {
  display: flex;
  align-items: center;
  gap: var(--cx-s-4);
  padding: var(--cx-s-3) var(--cx-s-4);
  margin-bottom: var(--cx-s-5);
  border-radius: var(--cx-r-xl);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
}
.cx-disc__list {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-prow {
  display: flex;
  gap: var(--cx-s-4);
  align-items: center;
  padding: var(--cx-s-5);
}
.cx-prow__main {
  flex: 1 1 auto;
  min-width: 0;
}
.cx-prow__title {
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-prow__excerpt {
  font-size: var(--cx-fs-small);
  color: var(--cx-ink-3);
  margin-top: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.cx-prow__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--cx-fs-micro);
  margin-top: var(--cx-s-3);
}
.cx-prow__meta i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--cx-line-2);
}
.cx-prow__count {
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: var(--cx-r-full);
  border: 0.5px solid var(--cx-line);
  color: var(--cx-ink-2);
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
}
</style>
