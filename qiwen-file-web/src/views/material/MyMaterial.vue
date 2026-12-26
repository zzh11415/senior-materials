<template>
	<div class="my-material">
		<div class="user-card">
			<span class="avatar"><i class="el-icon-user"></i></span>
			<div class="user-meta">
				<span class="user-name">{{ username }}</span>
				<span class="muted">私有存储 · 安全无忧</span>
			</div>
			<span class="user-count">{{ total }} 份资料</span>
		</div>

		<div class="section-head">
			<h2>我的上传</h2>
			<el-select v-model="status" placeholder="全部状态" clearable class="status-select" @change="load(1)">
				<el-option label="上架中" :value="0" />
				<el-option label="已下架" :value="1" />
			</el-select>
		</div>

		<div v-for="item in list" :key="item.materialId" class="card">
			<div class="title" @click="$router.push('/material/' + item.materialId)">{{ item.title }}</div>
			<div class="meta">
				<span>{{ item.courseName }}</span>
				<span>{{ item.typeName }}</span>
				<span>下载 {{ item.downloadCount }}</span>
				<span>感谢 {{ item.thanksCount }}</span>
				<el-tag size="small" :type="item.status === 0 ? 'success' : 'info'">{{ item.status === 0 ? '上架中' : '已下架' }}</el-tag>
			</div>
			<div v-if="item.status === 1" class="meta muted">下架原因：{{ item.offlineReason || '-' }}</div>
			<div class="ops">
				<el-button size="small" @click="openEdit(item)">编辑</el-button>
				<el-button v-if="item.status === 0" size="small" @click="toggle(item, 'offline')">下架</el-button>
				<el-button v-else size="small" @click="toggle(item, 'online')">重新上架</el-button>
			</div>
		</div>
		<el-empty v-if="!loading && !list.length" description="还没有上传过资料" />

		<el-pagination
			v-if="total > pageCount"
			background
			layout="prev, pager, next, total"
			:current-page="currentPage"
			:page-size="pageCount"
			:total="total"
			@current-change="load"
		/>

		<el-dialog v-model="editVisible" title="编辑资料" width="480px">
			<el-form label-width="80px">
				<el-form-item label="标题"><el-input v-model="editForm.title" /></el-form-item>
				<el-form-item label="课程">
					<el-select v-model="editForm.courseId" class="wide">
						<el-option-group v-for="group in courseTree" :key="group.semester" :label="group.semester">
							<el-option v-for="course in group.courses" :key="course.courseId" :label="course.courseName" :value="course.courseId" />
						</el-option-group>
					</el-select>
				</el-form-item>
				<el-form-item label="类型">
					<el-select v-model="editForm.type" class="wide">
						<el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
					</el-select>
				</el-form-item>
				<el-form-item label="专业"><el-input v-model="editForm.major" /></el-form-item>
				<el-form-item label="年级"><el-input v-model="editForm.grade" /></el-form-item>
				<el-form-item label="描述"><el-input v-model="editForm.description" type="textarea" :rows="3" /></el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="editVisible = false">取消</el-button>
				<el-button type="primary" :loading="saving" @click="saveEdit">保存</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script>
import {
	getCourseList,
	getMyMaterials,
	updateMaterial,
	offlineMaterial,
	onlineMaterial
} from '@/request/material.js'
import { MATERIAL_TYPES } from '@/libs/materialOptions.js'

export default {
	name: 'MyMaterial',
	data() {
		return {
			list: [],
			total: 0,
			currentPage: 1,
			pageCount: 10,
			status: null,
			loading: false,
			courseTree: [],
			typeOptions: MATERIAL_TYPES,
			editVisible: false,
			saving: false,
			editForm: { materialId: '', title: '', courseId: null, type: 1, major: '', grade: '', description: '' }
		}
	},
	computed: {
		username() {
			return this.$store.state.user.userInfoObj.username || ''
		}
	},
	created() {
		this.loadCourses()
		this.load(1)
	},
	methods: {
		loadCourses() {
			getCourseList()
				.then((res) => {
					if (res.success) this.courseTree = res.dataList || []
				})
				.catch(() => {})
		},
		load(page) {
			this.currentPage = page || 1
			this.loading = true
			getMyMaterials({ status: this.status, currentPage: this.currentPage, pageCount: this.pageCount })
				.then((res) => {
					if (res.success) {
						this.list = res.dataList || []
						this.total = res.total || 0
					}
				})
				.catch(() => this.$message.error('加载失败'))
				.finally(() => {
					this.loading = false
				})
		},
		openEdit(item) {
			this.editForm = {
				materialId: item.materialId,
				title: item.title,
				courseId: item.courseId,
				type: item.type,
				major: item.major,
				grade: item.grade,
				description: item.description
			}
			this.editVisible = true
		},
		saveEdit() {
			this.saving = true
			const { title, courseId, type, major, grade, description } = this.editForm
			updateMaterial(this.editForm.materialId, { title, courseId, type, major, grade, description })
				.then((res) => {
					if (res.success) {
						this.$message.success('保存成功')
						this.editVisible = false
						this.load(this.currentPage)
					} else {
						this.$message.error(res.message || '保存失败')
					}
				})
				.catch(() => this.$message.error('保存失败'))
				.finally(() => {
					this.saving = false
				})
		},
		toggle(item, action) {
			const call = action === 'offline' ? offlineMaterial : onlineMaterial
			call(item.materialId)
				.then((res) => {
					if (res.success) {
						this.$message.success(action === 'offline' ? '已下架' : '已上架')
						this.load(this.currentPage)
					} else {
						this.$message.error(res.message || '操作失败')
					}
				})
				.catch(() => this.$message.error('操作失败'))
		}
	}
}
</script>

<style scoped>
.user-card {
	display: flex;
	align-items: center;
	gap: 10px;
	background: #f2f6ff;
	border-radius: 14px;
	padding: 14px;
	margin-bottom: 16px;
}
.avatar {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 42px;
	height: 42px;
	border-radius: 50%;
	background: #fff;
	color: #3a7afe;
	font-size: 22px;
}
.user-meta {
	display: flex;
	flex-direction: column;
	line-height: 1.3;
	flex: 1;
}
.user-name {
	font-weight: 700;
	font-size: 15px;
}
.user-count {
	font-size: 13px;
	color: #3a7afe;
	font-weight: 600;
}
.section-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 10px;
}
.section-head h2 {
	margin: 0;
}
.status-select {
	width: 130px;
}
.card {
	padding: 14px 0;
	border-bottom: 1px solid #f5f5f5;
}
.title {
	font-weight: 600;
	font-size: 16px;
	cursor: pointer;
	margin-bottom: 6px;
}
.meta {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
	align-items: center;
	font-size: 13px;
	color: #888;
}
.muted {
	color: #999;
	font-size: 12px;
}
.ops {
	margin-top: 8px;
	display: flex;
	gap: 8px;
}
.wide {
	width: 100%;
}
</style>
