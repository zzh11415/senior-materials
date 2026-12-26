<template>
	<div class="audit">
		<h2>资料审核</h2>
		<div class="toolbar">
			<el-input v-model="keyword" class="search" placeholder="按标题/描述搜索" clearable @keyup.enter="load(1)" />
			<el-select v-model="status" class="status" placeholder="全部状态" clearable @change="load(1)">
				<el-option label="上架中" :value="0" />
				<el-option label="已下架" :value="1" />
			</el-select>
			<el-button type="primary" @click="load(1)">查询</el-button>
		</div>

		<el-table :data="list" border>
			<el-table-column prop="title" label="标题" min-width="160" />
			<el-table-column prop="courseName" label="课程" width="120" />
			<el-table-column prop="typeName" label="类型" width="80" />
			<el-table-column prop="uploaderName" label="上传者" width="100" />
			<el-table-column prop="downloadCount" label="下载" width="70" />
			<el-table-column prop="createTime" label="上传时间" width="160" />
			<el-table-column label="状态" width="90">
				<template #default="{ row }">
					<el-tag :type="row.status === 0 ? 'success' : 'info'">{{ row.status === 0 ? '上架中' : '已下架' }}</el-tag>
				</template>
			</el-table-column>
			<el-table-column prop="offlineReason" label="下架原因" width="140" />
			<el-table-column label="操作" width="150">
				<template #default="{ row }">
					<el-button v-if="row.status === 0" size="small" type="danger" @click="takedown(row)">下架</el-button>
					<el-button v-else size="small" @click="restore(row)">恢复上架</el-button>
				</template>
			</el-table-column>
		</el-table>

		<el-pagination
			v-if="total > pageCount"
			background
			layout="prev, pager, next, total"
			:current-page="currentPage"
			:page-size="pageCount"
			:total="total"
			@current-change="load"
		/>
	</div>
</template>

<script>
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminMaterials, auditMaterial } from '@/request/material.js'

export default {
	name: 'AdminMaterialAudit',
	data() {
		return { list: [], total: 0, currentPage: 1, pageCount: 10, keyword: '', status: null }
	},
	created() {
		this.load(1)
	},
	methods: {
		load(page) {
			this.currentPage = page || 1
			getAdminMaterials({
				keyword: this.keyword,
				status: this.status,
				currentPage: this.currentPage,
				pageCount: this.pageCount
			})
				.then((res) => {
					if (res.success) {
						this.list = res.dataList || []
						this.total = res.total || 0
					}
				})
				.catch(() => ElMessage.error('加载失败'))
		},
		takedown(row) {
			ElMessageBox.prompt('请输入下架原因', '下架资料：' + row.title, {
				confirmButtonText: '确定下架',
				cancelButtonText: '取消',
				inputPattern: /\S+/,
				inputErrorMessage: '原因不能为空'
			})
				.then(({ value }) => {
					return auditMaterial({ materialId: row.materialId, status: 1, reason: value })
				})
				.then((res) => {
					if (res.success) {
						ElMessage.success('已下架')
						this.load(this.currentPage)
					} else {
						ElMessage.error(res.message || '操作失败')
					}
				})
				.catch(() => {})
		},
		restore(row) {
			auditMaterial({ materialId: row.materialId, status: 0 })
				.then((res) => {
					if (res.success) {
						ElMessage.success('已恢复')
						this.load(this.currentPage)
					} else {
						ElMessage.error(res.message || '操作失败')
					}
				})
				.catch(() => ElMessage.error('操作失败'))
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
.search {
	width: 220px;
}
.status {
	width: 140px;
}
</style>
