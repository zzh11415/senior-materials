<template>
	<div class="upload-page">
		<h2>上传资料</h2>
		<p class="muted">分享你的笔记、真题和课件，帮到学弟学妹</p>

		<div class="card">
			<el-form label-position="top">
				<el-form-item label="标题">
					<el-input v-model="form.title" maxlength="100" placeholder="如：数据结构期末重点" />
				</el-form-item>
				<el-form-item label="所属课程">
					<el-select v-model="form.courseId" placeholder="请选择课程" class="wide">
						<el-option-group v-for="group in courseTree" :key="group.semester" :label="group.semester">
							<el-option v-for="course in group.courses" :key="course.courseId" :label="course.courseName" :value="course.courseId" />
						</el-option-group>
					</el-select>
				</el-form-item>
				<el-form-item label="资料类型">
					<el-select v-model="form.type" class="wide">
						<el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
					</el-select>
				</el-form-item>
				<div class="row">
					<el-form-item label="适用专业" class="row-item">
						<el-input v-model="form.major" placeholder="如：软件工程" />
					</el-form-item>
					<el-form-item label="适用年级" class="row-item">
						<el-input v-model="form.grade" placeholder="如：大二 / 2023级" />
					</el-form-item>
				</div>
				<el-form-item label="描述">
					<el-input v-model="form.description" type="textarea" :rows="3" maxlength="1000" show-word-limit />
				</el-form-item>
				<el-form-item label="文件">
					<div class="file-picker" @click="$refs.fileInput.click()">
						<input ref="fileInput" type="file" hidden @change="onFileChange" />
						<span class="picker-icon">⬆️</span>
						<span class="picker-name">{{ file ? file.name + '（' + (file.size / 1024).toFixed(1) + ' KB）' : '点击选择文件' }}</span>
						<span class="muted">支持常见文档、图片、音视频，单文件不超过 200MB</span>
					</div>
				</el-form-item>
				<el-button type="primary" class="submit-btn" :loading="loading" @click="submit">提交</el-button>
			</el-form>
		</div>
	</div>
</template>

<script>
import { getCourseList, uploadMaterial } from '@/request/material.js'
import { MATERIAL_TYPES } from '@/libs/materialOptions.js'

export default {
	name: 'MaterialUpload',
	data() {
		return {
			courseTree: [],
			file: null,
			loading: false,
			typeOptions: MATERIAL_TYPES,
			form: { title: '', courseId: null, type: 1, major: '', grade: '', description: '' }
		}
	},
	created() {
		getCourseList()
			.then((res) => {
				if (res.success) this.courseTree = res.dataList || []
			})
			.catch(() => {})
	},
	methods: {
		onFileChange(event) {
			const files = event.target.files
			this.file = files && files.length ? files[0] : null
		},
		submit() {
			if (!this.form.title.trim()) {
				this.$message.warning('请填写标题')
				return
			}
			if (!this.form.courseId) {
				this.$message.warning('请选择课程')
				return
			}
			if (!this.file) {
				this.$message.warning('请选择文件')
				return
			}
			this.loading = true
			uploadMaterial({ ...this.form, file: this.file })
				.then((res) => {
					if (res.success) {
						this.$message.success('上传成功')
						this.$router.push('/my')
					} else {
						this.$message.error(res.message || '上传失败')
					}
				})
				.catch(() => this.$message.error('上传失败'))
				.finally(() => {
					this.loading = false
				})
		}
	}
}
</script>

<style scoped>
.upload-page {
	max-width: 640px;
	padding-bottom: 12px;
}
h2 {
	margin: 0 0 4px;
}
.muted {
	color: #999;
	font-size: 12px;
}
.card {
	background: #fafbfc;
	border-radius: 12px;
	padding: 14px;
	margin-top: 12px;
}
.wide {
	width: 100%;
}
.row {
	display: flex;
	gap: 10px;
}
.row-item {
	flex: 1;
}
.file-picker {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 4px;
	width: 100%;
	padding: 18px 10px;
	border: 1px dashed #d6dbe3;
	border-radius: 10px;
	background: #fff;
	cursor: pointer;
}
.picker-icon {
	font-size: 22px;
}
.picker-name {
	font-size: 14px;
	color: #333;
	word-break: break-all;
	text-align: center;
}
.submit-btn {
	width: 100%;
}
@media (max-width: 600px) {
	.row {
		flex-direction: column;
		gap: 0;
	}
}
</style>
