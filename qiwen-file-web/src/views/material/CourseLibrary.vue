<template>
	<div class="course-library">
		<h2>课程库</h2>
		<p class="muted">按学期找到你的课程资料</p>

		<section v-for="(group, index) in courseTree" :key="group.semester" class="semester-card" :class="'tone-' + (index % 4)">
			<h3 class="semester-title">{{ group.semester }}</h3>
			<div class="course-grid">
				<div v-for="course in group.courses" :key="course.courseId" class="course-item" @click="goCourse(course)">
					<span class="course-icon">📚</span>
					<span class="course-name">{{ course.courseName }}</span>
				</div>
			</div>
		</section>

		<el-empty v-if="!courseTree.length" description="暂无课程" />
	</div>
</template>

<script>
import { getCourseList } from '@/request/material.js'

export default {
	name: 'CourseLibrary',
	data() {
		return { courseTree: [] }
	},
	created() {
		getCourseList()
			.then((res) => {
				if (res.success) this.courseTree = res.dataList || []
			})
			.catch(() => this.$message.error('加载失败'))
	},
	methods: {
		goCourse(course) {
			this.$router.push({ path: '/', query: { courseId: course.courseId } })
		}
	}
}
</script>

<style scoped>
.course-library {
	padding-bottom: 10px;
}
.muted {
	color: #999;
	font-size: 13px;
	margin: 4px 0 12px;
}
.semester-card {
	border-radius: 14px;
	padding: 14px;
	margin-bottom: 12px;
}
.tone-0 {
	background: #eef4ff;
}
.tone-1 {
	background: #fff4e8;
}
.tone-2 {
	background: #f3ecff;
}
.tone-3 {
	background: #e9f9f1;
}
.semester-title {
	margin: 0 0 10px;
	font-size: 17px;
}
.course-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
	gap: 8px;
}
.course-item {
	display: flex;
	align-items: center;
	gap: 6px;
	background: #fff;
	border-radius: 10px;
	padding: 10px;
	cursor: pointer;
	font-size: 14px;
}
.course-item:hover {
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}
.course-icon {
	font-size: 16px;
}
.course-name {
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}
</style>
