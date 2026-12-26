<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { auditMaterial, fetchAdminMaterials } from "@/api/admin";
import type { MaterialStatus, MaterialVO } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import CxButton from "@/components/ui/CxButton.vue";
import CxTabs from "@/components/ui/CxTabs.vue";
import CxField from "@/components/ui/CxField.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxPager from "@/components/ui/CxPager.vue";
import CxEmpty from "@/components/ui/CxEmpty.vue";
import CxChip from "@/components/ui/CxChip.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import {
  TYPE_META,
  formatBytes,
  formatRelative,
  typeColorVar,
} from "@/utils/format";

const router = useRouter();
const toast = useToastStore();

const SIZE = 10;
const list = ref<MaterialVO[]>([]);
const total = ref(0);
const page = ref(1);
const keyword = ref("");
const status = ref<"" | MaterialStatus>("");
const loading = ref(true);

const audit = ref<MaterialVO | null>(null);
const target = ref<MaterialStatus>(1);
const reason = ref("");
const reasonErr = ref("");
const busy = ref(false);

const statusItems = [
  { value: "" as const, label: "全部" },
  { value: 0 as const, label: "在架" },
  { value: 1 as const, label: "已下架" },
];
const open = computed({
  get: () => !!audit.value,
  set: (v: boolean) => {
    if (!v) audit.value = null;
  },
});

async function load() {
  loading.value = true;
  try {
    const res = await fetchAdminMaterials({
      keyword: keyword.value || undefined,
      status: status.value === "" ? undefined : status.value,
      page: page.value,
      size: SIZE,
    });
    list.value = res.list;
    total.value = res.total;
  } catch (e) {
    toast.error((e as { message?: string }).message || "列表加载失败");
  } finally {
    loading.value = false;
  }
}

function apply(p: number = 1) {
  page.value = p;
  load();
}

let timer: ReturnType<typeof setTimeout> | null = null;
watch(keyword, () => {
  if (timer) clearTimeout(timer);
  timer = setTimeout(() => apply(1), 350);
});

function openAudit(m: MaterialVO, to: MaterialStatus) {
  audit.value = m;
  target.value = to;
  reason.value = "";
  reasonErr.value = "";
}

async function submit() {
  if (!audit.value) return;
  if (target.value === 1 && !reason.value.trim()) {
    reasonErr.value = "下架必须填写原因（1–255 字）";
    return;
  }
  if (reason.value.trim().length > 255) {
    reasonErr.value = "原因不超过 255 字";
    return;
  }
  busy.value = true;
  try {
    await auditMaterial(audit.value.id, {
      status: target.value,
      reason: target.value === 1 ? reason.value.trim() : undefined,
    });
    toast.success(target.value === 0 ? "已恢复上架" : "已下架");
    audit.value = null;
    await load();
  } catch (e) {
    toast.error((e as { message?: string }).message || "审核操作失败");
  } finally {
    busy.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="cx-audit">
    <div
      class="cx-between"
      style="align-items: flex-end; gap: var(--cx-s-4); flex-wrap: wrap"
    >
      <div>
        <p class="cx-eyebrow">Audit</p>
        <h1 class="cx-audit__title">资料审核</h1>
        <p class="cx-lead">下架需要写原因，作者会在「我的上传」里看到。</p>
      </div>
      <span class="cx-muted cx-nums" style="font-size: var(--cx-fs-micro)"
        >共 {{ total }} 条</span
      >
    </div>

    <div class="cx-audit__bar">
      <CxTabs v-model="status" :items="statusItems" />
      <div style="max-width: 320px; flex: 1 1 220px">
        <CxField
          v-model="keyword"
          type="search"
          placeholder="搜索标题、课程、上传者…"
          icon="search"
        />
      </div>
      <CxButton variant="ghost" size="sm" icon="refresh" @click="load"
        >刷新</CxButton
      >
    </div>

    <div v-if="loading" class="cx-card" style="padding: var(--cx-s-6)">
      <CxSkeleton v-for="i in 6" :key="i" w="100%" h="34px" />
    </div>

    <div v-else-if="list.length" class="cx-card cx-audit__table">
      <table class="cx-table">
        <thead>
          <tr>
            <th>资料</th>
            <th>课程</th>
            <th>类型</th>
            <th>上传者</th>
            <th>大小</th>
            <th>下载</th>
            <th>状态</th>
            <th>时间</th>
            <th aria-label="操作" />
          </tr>
        </thead>
        <tbody>
          <tr v-for="m in list" :key="m.id">
            <td>
              <div class="cx-audit__t">
                <i :style="{ background: typeColorVar(m.type) }" />
                <button
                  class="cx-audit__link"
                  @click="
                    router.push({
                      name: 'material-detail',
                      params: { id: m.id },
                    })
                  "
                >
                  {{ m.title }}
                </button>
              </div>
              <p v-if="m.offlineReason" class="cx-audit__reason cx-mono">
                {{ m.offlineReason }}
              </p>
            </td>
            <td class="cx-muted">{{ m.courseName || "—" }}</td>
            <td>{{ TYPE_META[m.type].label }}</td>
            <td class="cx-muted">{{ m.uploaderName || "匿名学长" }}</td>
            <td class="cx-nums">{{ formatBytes(m.fileSize) }}</td>
            <td class="cx-nums">{{ m.downloadCount }}</td>
            <td>
              <CxChip
                :label="m.status === 0 ? '在架' : '已下架'"
                :tone="m.status === 0 ? 'mint' : 'danger'"
              />
            </td>
            <td class="cx-muted">{{ formatRelative(m.createdAt) }}</td>
            <td>
              <div class="cx-row" style="justify-content: flex-end">
                <CxButton
                  v-if="m.status === 0"
                  variant="ghost"
                  size="sm"
                  icon="eye"
                  @click="openAudit(m, 1)"
                  >下架</CxButton
                >
                <CxButton
                  v-else
                  variant="secondary"
                  size="sm"
                  icon="check"
                  @click="openAudit(m, 0)"
                >
                  恢复
                </CxButton>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <CxEmpty
      v-else
      icon="shield"
      title="没有符合条件的资料"
      text="换个关键词，或把状态筛选切回「全部」。"
    />

    <CxPager :page="page" :total="total" :size="SIZE" @update:page="apply" />

    <CxModal
      v-model:open="open"
      :title="target === 1 ? '下架这份资料' : '恢复上架'"
    >
      <div class="cx-stack">
        <p class="cx-body-2">
          操作对象：<strong>{{ audit?.title }}</strong>
          <span class="cx-muted"
            >（{{ audit?.courseName || "未归属课程" }} ·
            {{ audit ? TYPE_META[audit.type].label : "" }}）</span
          >
        </p>
        <div class="cx-row">
          <CxButton
            :variant="target === 1 ? 'danger' : 'ghost'"
            size="sm"
            icon="eye"
            @click="target = 1"
            >下架</CxButton
          >
          <CxButton
            :variant="target === 0 ? 'primary' : 'ghost'"
            size="sm"
            icon="check"
            @click="target = 0"
            >恢复上架</CxButton
          >
        </div>
        <CxField
          v-if="target === 1"
          v-model="reason"
          label="下架原因"
          textarea
          :rows="3"
          :maxlength="255"
          :error="reasonErr"
          placeholder="如：内容与课程无关 / 涉及版权材料 / 标题与实际文件不符"
        />
      </div>
      <template #foot>
        <CxButton variant="ghost" @click="open = false">取消</CxButton>
        <CxButton
          :variant="target === 1 ? 'danger' : 'primary'"
          :loading="busy"
          icon="check"
          @click="submit"
          >确认</CxButton
        >
      </template>
    </CxModal>
  </div>
</template>

<style scoped>
.cx-audit {
  padding-bottom: var(--cx-s-8);
}
.cx-audit__title {
  font-size: clamp(30px, 3.6vw, 44px);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}
.cx-audit__bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--cx-s-3);
  padding: var(--cx-s-4);
  margin: var(--cx-s-6) 0 var(--cx-s-4);
  border-radius: var(--cx-r-xl);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
}
.cx-audit__table {
  padding: 0;
  overflow: hidden;
}
.cx-audit__t {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}
.cx-audit__t i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex: 0 0 auto;
}
.cx-audit__link {
  text-align: left;
  font-weight: var(--cx-fw-strong);
  font-size: var(--cx-fs-small);
  color: var(--cx-ink);
  cursor: pointer;
  transition: color var(--cx-d-micro) var(--cx-ease);
}
.cx-audit__link:hover {
  color: var(--cx-accent);
}
.cx-audit__reason {
  font-size: var(--cx-fs-micro);
  color: var(--cx-danger-ink);
  margin-top: 4px;
  max-width: 320px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 900px) {
  .cx-audit__table {
    overflow-x: auto;
  }
  .cx-table {
    min-width: 860px;
  }
}
</style>
