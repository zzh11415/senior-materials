<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { createCourse, deleteCourse, updateCourse } from "@/api/admin";
import { fetchCourses, groupBySemester } from "@/api/courses";
import type { CourseVO } from "@/types/api";
import { useToastStore } from "@/stores/toast";
import CxButton from "@/components/ui/CxButton.vue";
import CxField from "@/components/ui/CxField.vue";
import CxModal from "@/components/ui/CxModal.vue";
import CxEmpty from "@/components/ui/CxEmpty.vue";
import CxSkeleton from "@/components/ui/CxSkeleton.vue";
import CxChip from "@/components/ui/CxChip.vue";

const toast = useToastStore();

const courses = ref<CourseVO[]>([]);
const loading = ref(true);
const keyword = ref("");

const formOpen = ref(false);
const editing = ref<CourseVO | null>(null);
const form = ref({ semester: "", courseName: "" });
const formErr = ref<{ semester?: string; courseName?: string }>({});
const saving = ref(false);

const removing = ref<CourseVO | null>(null);
const removeOpen = computed({
  get: () => !!removing.value,
  set: (v: boolean) => {
    if (!v) removing.value = null;
  },
});
const deleting = ref(false);

const filtered = computed(() => {
  const k = keyword.value.trim().toLowerCase();
  if (!k) return courses.value;
  return courses.value.filter(
    (c) =>
      c.courseName.toLowerCase().includes(k) ||
      c.semester.toLowerCase().includes(k),
  );
});
const grouped = computed(() => groupBySemester(filtered.value));
const semesters = computed(() =>
  Array.from(new Set(courses.value.map((c) => c.semester))).sort(),
);

async function load() {
  loading.value = true;
  try {
    courses.value = await fetchCourses();
  } catch (e) {
    toast.error((e as { message?: string }).message || "课程加载失败");
  } finally {
    loading.value = false;
  }
}

function openCreate() {
  editing.value = null;
  form.value = { semester: semesters.value[0] || "", courseName: "" };
  formErr.value = {};
  formOpen.value = true;
}
function openEdit(c: CourseVO) {
  editing.value = c;
  form.value = { semester: c.semester, courseName: c.courseName };
  formErr.value = {};
  formOpen.value = true;
}

async function save() {
  const s = form.value.semester.trim();
  const n = form.value.courseName.trim();
  const e: { semester?: string; courseName?: string } = {};
  if (!s) e.semester = "填写学期，如 2024-2025-1";
  if (!n) e.courseName = "填写课程名称";
  if (n.length > 60) e.courseName = "课程名不超过 60 字";
  formErr.value = e;
  if (Object.keys(e).length) return;

  saving.value = true;
  try {
    if (editing.value) {
      await updateCourse(editing.value.id, { semester: s, courseName: n });
      toast.success("课程已更新");
    } else {
      await createCourse({ semester: s, courseName: n });
      toast.success("课程已添加");
    }
    formOpen.value = false;
    await load();
  } catch (err) {
    const code = (err as { code?: number }).code;
    const msg = (err as { message?: string }).message || "保存失败";
    if (code === 409 || /重复|已存在/.test(msg)) {
      formErr.value = { courseName: msg };
      toast.error("该学期下已存在同名课程");
    } else {
      toast.error(msg);
    }
  } finally {
    saving.value = false;
  }
}

async function remove() {
  if (!removing.value) return;
  deleting.value = true;
  try {
    await deleteCourse(removing.value.id);
    toast.success("课程已删除");
    removing.value = null;
    await load();
  } catch (err) {
    const code = (err as { code?: number }).code;
    const msg = (err as { message?: string }).message || "删除失败";
    if (code === 409 || code === 4045 || /资料/.test(msg)) {
      toast.error("该课程下还有资料，先把资料改挂到别的课程");
    } else {
      toast.error(msg);
    }
  } finally {
    deleting.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="cx-course">
    <div
      class="cx-between"
      style="align-items: flex-end; gap: var(--cx-s-4); flex-wrap: wrap"
    >
      <div>
        <p class="cx-eyebrow">Courses</p>
        <h1 class="cx-course__title">课程管理</h1>
        <p class="cx-lead">课程是资料的归属，删课前得先把资料改挂走。</p>
      </div>
      <CxButton variant="primary" icon="plus" @click="openCreate"
        >新增课程</CxButton
      >
    </div>

    <div class="cx-course__bar">
      <CxField
        v-model="keyword"
        type="search"
        placeholder="搜索课程或学期…"
        icon="search"
      />
      <span
        class="cx-muted cx-nums"
        style="font-size: var(--cx-fs-micro); white-space: nowrap"
      >
        {{ courses.length }} 门课
      </span>
    </div>

    <div v-if="loading" class="cx-card" style="padding: var(--cx-s-6)">
      <CxSkeleton v-for="i in 5" :key="i" w="100%" h="32px" />
    </div>

    <div v-else-if="grouped.length" class="cx-course__groups">
      <section
        v-for="g in grouped"
        :key="g.semester"
        class="cx-card cx-course__group"
      >
        <header class="cx-course__group-head">
          <CxChip :label="g.semester" tone="accent" />
          <span class="cx-muted cx-nums" style="font-size: var(--cx-fs-micro)"
            >{{ g.courses.length }} 门</span
          >
        </header>
        <ul class="cx-course__list">
          <li v-for="c in g.courses" :key="c.id" class="cx-course__row">
            <span class="cx-course__name">{{ c.courseName }}</span>
            <span class="cx-muted cx-mono" style="font-size: var(--cx-fs-micro)"
              >#{{ c.id }}</span
            >
            <div class="cx-row">
              <CxButton
                variant="ghost"
                size="sm"
                icon="edit"
                @click="openEdit(c)"
                >编辑</CxButton
              >
              <CxButton
                variant="ghost"
                size="sm"
                icon="trash"
                @click="removing = c"
                >删除</CxButton
              >
            </div>
          </li>
        </ul>
      </section>
    </div>

    <CxEmpty
      v-else
      icon="book"
      title="课程目录还是空的"
      text="先加几门课，上传时才能选到归属。"
    >
      <CxButton variant="primary" size="sm" icon="plus" @click="openCreate"
        >新增第一门课</CxButton
      >
    </CxEmpty>

    <CxModal v-model:open="formOpen" :title="editing ? '编辑课程' : '新增课程'">
      <div class="cx-stack">
        <CxField
          v-model="form.semester"
          label="学期"
          :error="formErr.semester"
          placeholder="2024-2025-1"
          hint="同一个字符串会被归到同一组"
        />
        <CxField
          v-model="form.courseName"
          label="课程名称"
          :error="formErr.courseName"
          :maxlength="60"
          placeholder="数据结构"
        />
      </div>
      <template #foot>
        <CxButton variant="ghost" @click="formOpen = false">取消</CxButton>
        <CxButton
          variant="primary"
          :loading="saving"
          icon="check"
          @click="save"
        >
          {{ editing ? "保存" : "添加" }}
        </CxButton>
      </template>
    </CxModal>

    <CxModal v-model:open="removeOpen" title="删除这门课？">
      <p class="cx-body-2">
        将从目录中移除 <strong>{{ removing?.courseName }}</strong>（{{
          removing?.semester
        }}）。 如果课程下还有资料，删除会被拒绝。
      </p>
      <template #foot>
        <CxButton variant="ghost" @click="removeOpen = false">取消</CxButton>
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
.cx-course {
  padding-bottom: var(--cx-s-8);
}
.cx-course__title {
  font-size: clamp(30px, 3.6vw, 44px);
  margin: var(--cx-s-3) 0 var(--cx-s-2);
}
.cx-course__bar {
  display: flex;
  align-items: center;
  gap: var(--cx-s-4);
  padding: var(--cx-s-3) var(--cx-s-4);
  margin: var(--cx-s-6) 0 var(--cx-s-4);
  border-radius: var(--cx-r-xl);
  border: 0.5px solid var(--cx-line);
  background: var(--cx-surface);
}
.cx-course__groups {
  display: flex;
  flex-direction: column;
  gap: var(--cx-s-4);
}
.cx-course__group {
  padding: var(--cx-s-5);
}
.cx-course__group-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--cx-s-3);
  padding-bottom: var(--cx-s-3);
  border-bottom: 0.5px solid var(--cx-line);
}
.cx-course__list {
  display: flex;
  flex-direction: column;
}
.cx-course__row {
  display: flex;
  align-items: center;
  gap: var(--cx-s-3);
  padding: var(--cx-s-3) 0;
  border-bottom: 0.5px solid var(--cx-line);
}
.cx-course__row:last-child {
  border-bottom: 0;
}
.cx-course__name {
  flex: 1 1 auto;
  font-size: var(--cx-fs-small);
  font-weight: var(--cx-fw-strong);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.cx-course__row .cx-row {
  flex: 0 0 auto;
  opacity: 0.65;
  transition: opacity var(--cx-d-micro) var(--cx-ease);
}
.cx-course__row:hover .cx-row {
  opacity: 1;
}
</style>
