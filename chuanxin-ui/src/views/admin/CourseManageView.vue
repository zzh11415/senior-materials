<script setup lang="ts">
import { reactive, ref } from 'vue'
import { BookOpen, Plus, Trash2 } from 'lucide-vue-next'
import { mockCourses } from '../../data/mock'
import type { CourseVO } from '../../types'

const courses = ref<CourseVO[]>([...mockCourses])
const form = reactive({ name: '', code: '', teacher: '' })
const toast = ref('')

function addCourse() {
  if (!form.name.trim()) return
  courses.value.unshift({
    id: Date.now(),
    name: form.name.trim(),
    code: form.code.trim() || null,
    teacher: form.teacher.trim() || null,
    materialCount: 0,
  })
  form.name = ''
  form.code = ''
  form.teacher = ''
  toast.value = '课程已添加（演示数据）'
  window.setTimeout(() => (toast.value = ''), 2000)
}

function removeCourse(id: number) {
  courses.value = courses.value.filter((c) => c.id !== id)
}
</script>

<template>
  <div>
    <div class="admin-head">
      <h1>课程管理</h1>
      <span class="tag"><BookOpen :size="12" /> {{ courses.length }} 门课程</span>
    </div>

    <div class="panel" style="padding: 1.2rem 1.3rem">
      <h3 class="panel-title"><Plus :size="16" /> 新增课程</h3>
      <form class="form-grid" style="align-items: end" @submit.prevent="addCourse">
        <div class="form-field" style="margin-bottom: 0">
          <label for="course-name">课程名称</label>
          <input id="course-name" v-model="form.name" type="text" placeholder="如：编译原理" />
        </div>
        <div class="form-field" style="margin-bottom: 0">
          <label for="course-code">课程代码</label>
          <input id="course-code" v-model="form.code" type="text" placeholder="如：CS402" />
        </div>
        <div class="form-field" style="margin-bottom: 0">
          <label for="course-teacher">任课教师</label>
          <input id="course-teacher" v-model="form.teacher" type="text" placeholder="如：孙老师" />
        </div>
        <div class="form-field" style="margin-bottom: 0">
          <button class="btn" type="submit" style="width: 100%"><Plus :size="15" /> 添加</button>
        </div>
      </form>
    </div>

    <div class="panel" style="padding: 1rem 1.2rem">
      <div class="table-wrap">
        <table>
          <thead>
            <tr><th>ID</th><th>课程名称</th><th>代码</th><th>教师</th><th>资料数</th><th>操作</th></tr>
          </thead>
          <tbody>
            <tr v-for="c in courses" :key="c.id">
              <td class="num">{{ c.id }}</td>
              <td>{{ c.name }}</td>
              <td>{{ c.code || '—' }}</td>
              <td>{{ c.teacher || '—' }}</td>
              <td class="num">{{ c.materialCount ?? 0 }}</td>
              <td>
                <button class="btn danger sm" @click="removeCourse(c.id)"><Trash2 :size="13" /> 删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>
