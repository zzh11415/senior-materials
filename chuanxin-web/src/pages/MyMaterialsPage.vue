<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import {
  fetchMyMaterials,
  offlineMaterial,
  onlineMaterial,
} from "@/api/materials";
import type { MaterialVO } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import CxButton from "@/components/ui/CxButton.vue";
import CxTabs from "@/components/ui/CxTabs.vue";
import CxPager from "@/components/ui/CxPager.vue";
import CxEmpty from "@/components/ui/CxEmpty.vue";
import CxChip from "@/components/ui/CxChip.vue";
import CxIcon from "@/components/ui/CxIcon.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxReveal from "@/components/motion/CxReveal.vue";
import {
  TYPE_META,
  formatBytes,
  formatRelative,
  typeColorVar,
} from "@/utils/format";

const router = useRouter();
const toast = useToastStore();

const SIZE = 20;
const list = ref<MaterialVO[]>([]);
const total = ref(0);
const page = ref(1);
const loading = ref(true);
const filter = ref<0 | 1 | "">("");

const filterItems = [
  { value: "" as const, label: "全部" },
  { value: 0 as const, label: "在架" },
  { value: 1 as const, label: "已下架" },
];

const busy = ref(0);
const picked = ref<{ m: MaterialVO; off: boolean } | null>(null);
const confirm = computed({
  get: () => !!picked.value,
  set: (v: boolean) => {
    if (!v) picked.value = null;
  },
});
const reason = computed(() => picked.value?.m.offlineReason || "");

async function load() {
  loading.value = true;
  try {
    const res = await fetchMyMaterials(
      filter.value === "" ? undefined : filter.value,
      page.value,
      SIZE,
    );
    list.value = res.list;
    total.value = res.total;
  } catch (e) {
    toast.error((e as { message?: string }).message || "加载失败");
  } finally {
    loading.value = false;
  }
}

watch(filter, () => {
  page.value = 1;
  load();
});

async function runToggle() {
  const target = picked.value?.m;
  if (!target) return;
  const off = target.status === 0;
  busy.value = target.id;
  try {
    if (off) await offlineMaterial(target.id);
    else await onlineMaterial(target.id);
    target.status = off ? 1 : 0;
    picked.value = null;
    toast.success(off ? "已下架，仅自己可见" : "已重新上架");
  } catch (e) {
    toast.error((e as { message?: string }).message || "操作失败");
  } finally {
    busy.value = 0;
  }
}

onMounted(load);
</script>

<template>
  <div class="cx-mine">
    <div class="cx-container">
      <CxReveal class="cx-mine__head">
        <p class="cx-eyebrow">My uploads</p>
        <h1 class="cx-mine__title">我的上传</h1>
        <p class="cx-lead">这里能看到全部状态，包括已下架的资料和下架原因。</p>
      </CxReveal>

      <div class="cx-mine__bar">
        <CxTabs v-model="filter" :items="filterItems" />
        <CxButton
          variant="primary"
          size="sm"
          icon="upload"
          @click="router.push({ name: 'upload' })"
          >上传新资料</CxButton
        >
      </div>

      <div v-if="loading" class="cx-mine__list">
        <div
          v-for="i in 4"
          :key="i"
          class="cx-card"
          style="padding: var(--cx-s-5); min-height: 88px"
        >
          <CxSkeleton w="40%" h="18px" />
          <CxSkeleton w="70%" h="14px" />
        </div>
      </div>

      <div v-else-if="list.length" class="cx-mine__list">
        <CxReveal
          v-for="(m, i) in list"
          :key="m.id"
          :delay="Math.min(i, 6) * 40"
          :subtle="true"
        >
          <div class="cx-mine__row cx-card">
            <i
              class="cx-mine__dot"
              :style="{ background: typeColorVar(m.type) }"
            />
            <div class="cx-mine__info">
              <button
                class="cx-mine__title-btn"
                @click="
                  router.push({ name: 'material-detail', params: { id: m.id } })
                "
              >
                {{ m.title }}
              </button>
              <div class="cx-mine__meta cx-muted">
                <span>{{ TYPE_META[m.type].label }}</span>
                <i />
                <span>{{ m.courseName || "未归属课程" }}</span>
                <i />
                <span class="cx-nums">{{ formatBytes(m.fileSize) }}</span>
                <i />
                <span class="cx-nums">{{ m.downloadCount }} 次下载</span>
                <i />
                <span class="cx-nums">{{ m.thanksCount }} 感谢</span>
                <i />
                <time :datetime="m.createdAt">{{
                  formatRelative(m.createdAt)
                }}</time>
              </div>
              <p
                v-if="m.status === 1 && m.offlineReason"
                class="cx-mine__reason"
              >
                <CxIcon name="alert" :size="14" /> 下架原因：{{
                  m.offlineReason
                }}
              </p>
            </div>
            <div class="cx-mine__acts">
              <CxChip
                :label="m.status === 0 ? '在架' : '已下架'"
                :tone="m.status === 0 ? 'mint' : 'danger'"
              />
              <CxButton
                variant="ghost"
                size="sm"
                icon="eye"
                @click="
                  router.push({ name: 'material-detail', params: { id: m.id } })
                "
              >
                查看
              </CxButton>
              <CxButton
                :variant="m.status === 0 ? 'ghost' : 'secondary'"
                size="sm"
                :icon="m.status === 0 ? 'eye' : 'check'"
                :disabled="busy === m.id"
                @click="picked = { m, off: m.status === 0 }"
                >{{ m.status === 0 ? "下架" : "重新上架" }}</CxButton
              >
            </div>
          </div>
        </CxReveal>
      </div>

      <CxEmpty
        v-else
        icon="folder"
        title="还没有上传过资料"
        text="传一份你留下的笔记或真题，它会被下一个人找到。"
      >
        <CxButton
          variant="primary"
          size="sm"
          icon="upload"
          @click="router.push({ name: 'upload' })"
          >去上传</CxButton
        >
      </CxEmpty>

      <CxPager
        :page="page"
        :total="total"
        :size="SIZE"
        @update:page="
          (p) => {
            page = p;
            load();
          }
        "
      />
    </div>

    <CxModal
      v-model:open="confirm"
      :title="picked?.off ? '下架这份资料？' : '重新上架这份资料？'"
    >
      <p class="cx-body-2">
        {{
          picked?.off
            ? "下架后它不会出现在公共列表和搜索结果里，但已下载过的人不受影响。"
            : "重新上架后，资料会再次出现在公共列表，管理员可能再次审核。"
        }}
      </p>
      <p
        v-if="!picked?.off && reason"
        class="cx-muted"
        style="font-size: var(--cx-fs-small); margin-top: var(--cx-s-3)"
      >
        上次下架原因：{{ reason }}
      </p>
      <template #foot>
        <CxButton variant="ghost" @click="picked = null">取消</CxButton>
        <CxButton
          :variant="picked?.off ? 'danger' : 'primary'"
          :loading="busy === picked?.m.id"
          icon="check"
          @click="runToggle"
          >{{ picked?.off ? "确认下架" : "确认上架" }}</CxButton
        >
      </template>
    </CxModal>
  </div>
</template>

<style scoped>
.cx-mine {
  padding: var(--cx-s-8) 0 var(--cx-s-9);
}
.cx-mine__head {
  margin-bottom: var(--cx-s-6);
}
.cx-mine__title {
  font-size: clamp(36px, 4.6vw, 60px);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}
.cx-mine__bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-4);
  flex-wrap: wrap;
  margin-bottom: var(--cx-s-5);
}
.cx-mine__list {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-3);
}
.cx-mine__row {
  display: flex;
  gap: var(--cx-s-4);
  align-items: flex-start;
  padding: var(--cx-s-5);
}
.cx-mine__dot {
  flex: 0 0 auto;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-top: 7px;
}
.cx-mine__info {
  flex: 1 1 auto;
  min-width: 0;
}
.cx-mine__title-btn {
  display: block;
  text-align: left;
  font-size: var(--cx-fs-body);
  font-weight: var(--cx-fw-strong);
  letter-spacing: var(--cx-ls-body);
  color: var(--cx-ink);
  cursor: pointer;
  transition: color var(--cx-d-micro) var(--cx-ease);
}
.cx-mine__title-btn:hover {
  color: var(--cx-accent);
}
.cx-mine__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  font-size: var(--cx-fs-micro);
  margin-top: 6px;
}
.cx-mine__meta i {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--cx-line-2);
}
.cx-mine__reason {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: var(--cx-s-3);
  padding: 6px 10px;
  border-radius: var(--cx-r-sm);
  background: var(--cx-danger-bg);
  color: var(--cx-danger-ink);
  font-size: var(--cx-fs-micro);
}
.cx-mine__acts {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: var(--cx-s-2);
  flex-wrap: wrap;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .cx-mine__row {
    flex-direction: column;
  }
  .cx-mine__dot {
    display: none;
  }
  .cx-mine__acts {
    justify-content: flex-start;
    width: 100%;
  }
}
</style>
