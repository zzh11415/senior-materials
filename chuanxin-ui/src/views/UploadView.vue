<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { CloudUpload, Send } from 'lucide-vue-next'
import PageHeader from '../components/PageHeader.vue'
import { mockCourses } from '../data/mock'
import type { MaterialForm } from '../types'

const router = useRouter()

const form = reactive<MaterialForm>({
  title: '',
  description: '',
  courseId: null,
  type: 'NOTE',
  tags: [],
})
const tagText = ref('')
const fileName = ref('')
const error = ref('')
const submitting = ref(false)

const types = [
  { value: 'NOTE', label: '课程笔记' },
  { value: 'EXAM', label: '期末真题' },
  { value: 'PROJECT', label: '课程设计 / 项目' },
  { value: 'OTHER', label: '其他' },
]

function onFile(e: Event) {
  const input = e.target as HTMLInputElement
  fileName.value = input.files?.[0]?.name ?? ''
}

async function onSubmit() {
  error.value = ''
  if (!form.title.trim()) {
    error.value = '请填写资料标题'
    return
  }
  if (form.courseId == null) {
    error.value = '请选择所属课程'
    return
  }
  if (!fileName.value) {
    error.value = '请选择要上传的文件'
    return
  }
  form.tags = tagText.value.split(/[,，\s]+/).map((t) => t.trim()).filter(Boolean)
  submitting.value = true
  // 占位：接后端后调用 api/material.ts 的 uploadMaterial(form, file)
  await new Promise((resolve) => setTimeout(resolve, 500))
  submitting.value = false
  router.push({ name: 'my-materials', query: { uploaded: '1' } })
}
</script>

<template>
  <div>
    <PageHeader
      eyebrow="SHARE"
      title="上传资料"
      subtitle="一份笔记可能帮到下一个人。上传后需经管理员审核，通过后才会出现在资料库。"
    />

    <div class="page-body">
      <div class="page-inner">
        <div class="panel">
          <h2 class="panel-title"><CloudUpload :size="17" /> 资料信息</h2>
          <div v-if="error" class="alert error">{{ error }}</div>

          <form @submit.prevent="onSubmit">
            <div class="form-field">
              <label for="title">标题</label>
              <input id="title" v-model="form.title" type="text" placeholder="例如：数据结构期末复习提纲（含真题）" />
            </div>

            <div class="form-grid">
              <div class="form-field">
                <label for="course">所属课程</label>
                <select id="course" v-model="form.courseId">
                  <option :value="null" disabled>请选择课程</option>
                  <option v-for="c in mockCourses" :key="c.id" :value="c.id">{{ c.name }}</option>
                </select>
              </div>
              <div class="form-field">
                <label for="type">资料类型</label>
                <select id="type" v-model="form.type">
                  <option v-for="t in types" :key="t.value" :value="t.value">{{ t.label }}</option>
                </select>
              </div>
            </div>

            <div class="form-field">
              <label for="desc">简介</label>
              <textarea id="desc" v-model="form.description" placeholder="简单介绍资料内容、适用场景、版本等…"></textarea>
            </div>

            <div class="form-field">
              <label for="tags">标签</label>
              <input id="tags" v-model="tagText" type="text" placeholder="用逗号或空格分隔，例如：期末 真题 复习" />
              <p class="field-hint">标签会显示在资料卡片上，方便检索。</p>
            </div>

            <div class="form-field">
              <label for="file">文件</label>
              <input id="file" type="file" @change="onFile" />
              <p class="field-hint">{{ fileName ? `已选择：${fileName}` : '支持 PDF、Word、PPT、ZIP 等，单个文件不超过 50MB。' }}</p>
            </div>

            <div class="row">
              <button class="btn" type="submit" :disabled="submitting">
                <Send :size="15" /> {{ submitting ? '提交中…' : '提交审核' }}
              </button>
              <RouterLink class="btn outline" to="/">取消</RouterLink>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>
