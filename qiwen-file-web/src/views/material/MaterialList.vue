<template>
	<div class="material-list">
		<!-- 快捷入口（仿笔袋首页图标宫格） -->
		<section class="quick-grid">
			<div v-for="item in visibleQuickEntries" :key="item.label" class="quick-item" @click="handleQuick(item)">
				<span class="quick-icon">{{ item.icon }}</span>
				<span class="quick-label">{{ item.label }}</span>
			</div>
		</section>

		<!-- 学期 Tab（仿笔袋的「热门 / 中学 / 大学」） -->
		<section class="semester-tabs">
			<span
				v-for="tab in semesterTabs"
				:key="tab.value"
				class="semester-tab"
				:class="{ active: semester === tab.value }"
				@click="semester = tab.value"
				>{{ tab.label }}</span
			>
		</section>

		<!-- 筛选条（仿笔袋的「年级 / 学科 / 排序」） -->
		<section class="filter-bar">
			<el-select v-model="query.courseId" class="filter-item" placeholder="课程" clearable>
				<el-option-group v-for="group in visibleCourseGroups" :key="group.semester" :label="group.semester">
					<el-option v-for="course in group.courses" :key="course.courseId" :label="course.courseName" :value="course.courseId" />
				</el-option-group>
			</el-select>
			<el-select v-model="query.type" class="filter-item" placeholder="类型" clearable>
				<el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
			</el-select>
			<el-select v-model="query.sort" class="filter-item">
				<el-option label="最新" value="new" />
				<el-option label="最热" value="hot" />
			</el-select>
			<el-input
				v-model="query.keyword"
				class="search-input"
				placeholder="搜索资料标题或描述"
				clearable
				@keyup.enter="loadList(1)"
			/>
			<el-button type="primary" class="search-btn" @click="loadList(1)">搜索</el-button>
		</section>

		<!-- 热门资料 -->
		<section v-if="hotList.length" class="hot-strip">
			<div class="hot-head">
				<span class="hot-title">🔥 热门资料</span>
				<span class="muted">近 7 天下载</span>
			</div>
			<div class="hot-list">
				<div v-for="(item, index) in hotList" :key="item.materialId" class="hot-item" @click="goDetail(item.materialId)">
					<span class="hot-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
					<span class="hot-name">{{ item.title }}</span>
					<span class="muted">{{ item.weekDownloads }}</span>
				</div>
			</div>
		</section>

		<!-- 资料流（仿笔袋的动态流卡片） -->
		<section class="feed">
			<article v-for="item in list" :key="item.materialId" class="feed-card" @click="goDetail(item.materialId)">
				<header class="feed-head">
					<span class="avatar small"><i class="el-icon-user"></i></span>
					<div class="feed-user">
						<span class="feed-name">{{ item.uploaderName }}</span>
						<span class="feed-time">{{ item.createTime }}</span>
					</div>
					<span class="file-ext">.{{ item.extendName }}</span>
				</header>
				<h3 class="feed-title">{{ item.title }}</h3>
				<div class="feed-tags">
					<span class="tag">{{ item.courseName }}</span>
					<span class="tag">{{ item.typeName }}</span>
					<span v-if="item.major" class="tag">{{ item.major }}</span>
					<span v-if="item.grade" class="tag">{{ item.grade }}</span>
				</div>
				<footer class="feed-foot" @click.stop>
					<span class="op" @click="handleDownload(item)"><i class="el-icon-download"></i> {{ item.downloadCount }}</span>
					<span class="op" @click="handleThanks(item)"><i class="el-icon-star-on"></i> {{ item.thanksCount }}</span>
					<span class="op" @click="handleComment(item)"><i class="el-icon-chat-dot-round"></i> {{ item.commentCount }}</span>
					<span class="op" @click="handleShare(item)"><i class="el-icon-share"></i> 分享</span>
				</footer>
			</article>
			<el-empty v-if="!loading && !list.length" description="暂无资料" />
		</section>

		<el-pagination
			v-if="total > query.pageCount"
			background
			layout="prev, pager, next, total"
			:current-page="query.currentPage"
			:page-size="query.pageCount"
			:total="total"
			@current-change="loadList"
		/>
	</div>
</template>

<script>
import { getCourseList, getHotMaterial, getMaterialList, thankMaterial } from '@/request/material.js'
import { MATERIAL_TYPES } from '@/libs/materialOptions.js'

export default {
	name: 'MaterialList',
	data() {
		return {
			courseTree: [],
			hotList: [],
			list: [],
			total: 0,
			loading: false,
			semester: '',
			query: { keyword: '', courseId: null, type: null, sort: 'new', currentPage: 1, pageCount: 10 },
			typeOptions: MATERIAL_TYPES,
			quickEntries: [
				{ label: '资料库', icon: '📚', to: '/' },
				{ label: '课程库', icon: '🗂️', to: '/courses' },
				{ label: '热门资料', icon: '🔥', action: 'hot' },
				{ label: '我的上传', icon: '📤', to: '/my' },
				{ label: '上传资料', icon: '⬆️', to: '/upload' },
				{ label: '管理端', icon: '⚙️', to: '/admin', adminOnly: true }
			]
		}
	},
	computed: {
		semesters() {
			return this.courseTree.map((group) => group.semester)
		},
		semesterTabs() {
			return [{ label: '全部', value: '' }].concat(this.semesters.map((s) => ({ label: s, value: s })))
		},
		visibleCourseGroups() {
			if (!this.semester) return this.courseTree
			return this.courseTree.filter((group) => group.semester === this.semester)
		},
		isAdmin() {
			return Number(this.$store.state.user.userInfoObj.roleId) === 1
		},
		isLogin() {
			return this.$store.getters.isLogin
		},
		visibleQuickEntries() {
			return this.quickEntries.filter((item) => !item.adminOnly || this.isAdmin)
		}
	},
	watch: {
		semester() {
			this.query.courseId = null
		}
	},
	created() {
		const courseId = this.$route.query.courseId
		if (courseId) {
			this.query.courseId = Number(courseId)
		}
		this.loadCourses()
		this.loadHot()
		this.loadList(1)
	},
	methods: {
		loadCourses() {
			getCourseList()
				.then((res) => {
					if (res.success) {
						this.courseTree = res.dataList || []
					}
				})
				.catch(() => {})
		},
		loadHot() {
			getHotMaterial({ limit: 5 })
				.then((res) => {
					if (res.success) {
						this.hotList = res.dataList || []
					}
				})
				.catch(() => {})
		},
		loadList(page) {
			this.query.currentPage = page || 1
			this.loading = true
			getMaterialList(this.query)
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
		goDetail(materialId) {
			this.$router.push('/material/' + materialId)
		},
		handleQuick(item) {
			if (item.action === 'hot') {
				this.query.sort = 'hot'
				this.loadList(1)
				return
			}
			this.$router.push(item.to)
		},
		async handleDownload(item) {
			const token = this.$common.getCookies(this.$config.tokenKeyName)
			if (!token) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			const res = await fetch(this.$config.baseContext + '/material/download/' + item.materialId, {
				headers: { token }
			})
			const contentType = res.headers.get('content-type') || ''
			if (contentType.includes('application/json')) {
				const data = await res.json()
				this.$message.error(data.message || '下载失败')
				return
			}
			const blob = await res.blob()
			const url = URL.createObjectURL(blob)
			const link = document.createElement('a')
			link.href = url
			link.download = item.fileName || 'download'
			link.click()
			URL.revokeObjectURL(url)
			this.$message.success('下载成功')
			this.loadList(this.query.currentPage)
			this.loadHot()
		},
		handleThanks(item) {
			if (!this.isLogin) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			thankMaterial(item.materialId)
				.then((res) => {
					if (res.success) {
						this.$message.success('感谢成功')
						item.thanksCount = Number(item.thanksCount) + 1
						this.loadHot()
					} else {
						this.$message.warning(res.message || '操作失败')
					}
				})
				.catch(() => this.$message.error('操作失败'))
		},
		handleComment(item) {
			this.goDetail(item.materialId)
		},
		async handleShare(item) {
			const link = location.origin + '/material/' + item.materialId
			try {
				await navigator.clipboard.writeText(link)
				this.$message.success('链接已复制')
			} catch (e) {
				this.$message.info(link)
			}
		}
	}
}
</script>

<style scoped>
.material-list {
	padding-bottom: 10px;
}

/* 快捷入口 */
.quick-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 14px 8px;
	padding: 6px 0 14px;
}
.quick-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 4px;
	cursor: pointer;
}
.quick-icon {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 46px;
	height: 46px;
	border-radius: 14px;
	background: #f5f7fb;
	font-size: 24px;
}
.quick-label {
	font-size: 12px;
	color: #333;
}

/* 学期 Tab */
.semester-tabs {
	display: flex;
	gap: 18px;
	overflow-x: auto;
	white-space: nowrap;
	padding: 6px 0 10px;
	border-bottom: 1px solid #f5f5f5;
}
.semester-tab {
	font-size: 16px;
	color: #999;
	cursor: pointer;
	padding-bottom: 4px;
}
.semester-tab.active {
	color: #111;
	font-weight: 700;
	border-bottom: 3px solid #3a7afe;
}

/* 筛选 */
.filter-bar {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	margin: 10px 0;
}
.filter-item {
	width: 110px;
}
.search-input {
	flex: 1;
	min-width: 160px;
}

/* 热门 */
.hot-strip {
	background: #f7f8fa;
	border-radius: 10px;
	padding: 10px 12px;
	margin-bottom: 8px;
}
.hot-head {
	display: flex;
	justify-content: space-between;
	font-size: 13px;
	margin-bottom: 6px;
}
.hot-title {
	font-weight: 600;
}
.hot-list {
	display: flex;
	flex-direction: column;
	gap: 4px;
}
.hot-item {
	display: flex;
	align-items: center;
	gap: 8px;
	font-size: 13px;
	cursor: pointer;
}
.hot-rank {
	width: 18px;
	text-align: center;
	font-weight: 700;
	color: #bbb;
}
.hot-rank.rank-1 {
	color: #ff5a5a;
}
.hot-rank.rank-2 {
	color: #ff9a3c;
}
.hot-rank.rank-3 {
	color: #ffc53d;
}
.hot-name {
	flex: 1;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

/* 资料流 */
.feed-card {
	padding: 14px 0;
	border-bottom: 1px solid #f5f5f5;
	cursor: pointer;
}
.feed-head {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 8px;
}
.avatar {
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 50%;
	background: #eef3ff;
	color: #3a7afe;
}
.avatar.small {
	width: 30px;
	height: 30px;
	font-size: 16px;
}
.feed-user {
	display: flex;
	flex-direction: column;
	line-height: 1.2;
	flex: 1;
}
.feed-name {
	font-weight: 600;
	font-size: 14px;
}
.feed-time {
	font-size: 12px;
	color: #999;
}
.file-ext {
	font-size: 12px;
	color: #3a7afe;
	background: #eef3ff;
	border-radius: 4px;
	padding: 2px 6px;
}
.feed-title {
	font-size: 16px;
	margin: 0 0 6px;
}
.feed-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 6px;
	margin-bottom: 8px;
}
.tag {
	font-size: 12px;
	color: #666;
	background: #f5f5f5;
	border-radius: 4px;
	padding: 2px 6px;
}
.feed-foot {
	display: flex;
	gap: 18px;
	font-size: 13px;
	color: #888;
}
.op {
	cursor: pointer;
}
.op:hover {
	color: #3a7afe;
}
.muted {
	color: #999;
	font-size: 12px;
}

@media (max-width: 600px) {
	.quick-grid {
		grid-template-columns: repeat(4, 1fr);
	}
	.filter-item {
		width: calc(33.33% - 6px);
	}
	.search-input {
		flex: 1 1 100%;
	}
	.search-btn {
		flex: 1;
	}
}
</style>
