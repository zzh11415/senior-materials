<template>
	<div class="course-manage">
		<h2>课程维护</h2>
		<div class="toolbar">
			<el-input v-model="newCourse.semester" class="field" placeholder="学期，如 第一学期" />
			<el-input v-model="newCourse.courseName" class="field" placeholder="课程名" />
			<el-button type="primary" @click="add">新增课程</el-button>
		</div>

		<el-table :data="flatCourses" border>
			<el-table-column prop="semester" label="学期" width="140" />
			<el-table-column prop="courseName" label="课程" />
			<el-table-column label="操作" width="170">
				<template #default="{ row }">
					<el-button size="small" @click="openEdit(row)">编辑</el-button>
					<el-button size="small" type="danger" @click="remove(row)">删除</el-button>
				</template>
			</el-table-column>
		</el-table>

		<el-dialog v-model="editVisible" title="编辑课程" width="420px">
			<el-form label-width="60px">
				<el-form-item label="学期"><el-input v-model="editForm.semester" /></el-form-item>
				<el-form-item label="课程"><el-input v-model="editForm.courseName" /></el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="editVisible = false">取消</el-button>
				<el-button type="primary" @click="saveEdit">保存</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script>
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCourseList, createCourse, updateCourse, deleteCourse } from '@/request/material.js'

export default {
	name: 'AdminCourseManage',
	data() {
		return {
			courseTree: [],
			newCourse: { semester: '', courseName: '' },
			editVisible: false,
			editForm: { courseId: null, semester: '', courseName: '' }
		}
	},
	computed: {
		flatCourses() {
			const result = []
			for (const group of this.courseTree) {
				for (const course of group.courses) {
					result.push({ ...course, semester: group.semester })
				}
			}
			return result
		}
	},
	created() {
		this.load()
	},
	methods: {
		load() {
			getCourseList()
				.then((res) => {
					if (res.success) this.courseTree = res.dataList || []
				})
				.catch(() => ElMessage.error('加载失败'))
		},
		add() {
			if (!this.newCourse.semester.trim() || !this.newCourse.courseName.trim()) {
				ElMessage.warning('请填写学期和课程名')
				return
			}
			createCourse(this.newCourse)
				.then((res) => {
					if (res.success) {
						ElMessage.success('新增成功')
						this.newCourse = { semester: '', courseName: '' }
						this.load()
					} else {
						ElMessage.error(res.message || '新增失败')
					}
				})
				.catch(() => ElMessage.error('新增失败'))
		},
		openEdit(row) {
			this.editForm = { courseId: row.courseId, semester: row.semester, courseName: row.courseName }
			this.editVisible = true
		},
		saveEdit() {
			updateCourse(this.editForm.courseId, { semester: this.editForm.semester, courseName: this.editForm.courseName })
				.then((res) => {
					if (res.success) {
						ElMessage.success('保存成功')
						this.editVisible = false
						this.load()
					} else {
						ElMessage.error(res.message || '保存失败')
					}
				})
				.catch(() => ElMessage.error('保存失败'))
		},
		remove(row) {
			ElMessageBox.confirm('确定删除课程「' + row.courseName + '」？', '提示', { type: 'warning' })
				.then(() => deleteCourse(row.courseId))
				.then((res) => {
					if (res.success) {
						ElMessage.success('删除成功')
						this.load()
					} else {
						ElMessage.error(res.message || '删除失败')
					}
				})
				.catch(() => {})
		}
	}
}
</script>

<style scoped>
.toolbar {
	display: flex;
	gap: 8px;
	margin-bottom: 12px;
}
.field {
	width: 200px;
}
</style>
