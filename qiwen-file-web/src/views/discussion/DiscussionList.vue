<template>
	<div class="discussion">
		<div class="head">
			<h2>公共讨论空间</h2>
			<el-button type="primary" @click="openCreate">发帖</el-button>
		</div>

		<div class="search">
			<el-input v-model="keyword" placeholder="搜索帖子标题或内容" clearable @keyup.enter="load(1)" />
			<el-button @click="load(1)">搜索</el-button>
		</div>

		<div class="post-list">
			<article v-for="post in list" :key="post.postId" class="post-card" @click="$router.push('/discussion/' + post.postId)">
				<header class="post-head">
					<span class="avatar"><i class="el-icon-user"></i></span>
					<span class="post-user">{{ post.userName }}</span>
					<span class="post-time">{{ post.createTime }}</span>
				</header>
				<h3 class="post-title">{{ post.title }}</h3>
				<p class="post-content">{{ post.content }}</p>
				<footer class="post-foot"><i class="el-icon-chat-dot-round"></i> {{ post.commentCount }}</footer>
			</article>
			<el-empty v-if="!loading && !list.length" description="还没有帖子，来发第一帖吧" />
		</div>

		<el-pagination
			v-if="total > pageCount"
			background
			layout="prev, pager, next, total"
			:current-page="currentPage"
			:page-size="pageCount"
			:total="total"
			@current-change="load"
		/>

		<el-dialog v-model="createVisible" title="发布新帖" width="480px">
			<el-form label-position="top">
				<el-form-item label="标题"><el-input v-model="form.title" maxlength="100" show-word-limit /></el-form-item>
				<el-form-item label="内容">
					<el-input v-model="form.content" type="textarea" :rows="5" maxlength="2000" show-word-limit />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="createVisible = false">取消</el-button>
				<el-button type="primary" :loading="submitting" @click="submit">发布</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script>
import { getPostList, createPost } from '@/request/discussion.js'

export default {
	name: 'DiscussionList',
	data() {
		return {
			list: [],
			total: 0,
			currentPage: 1,
			pageCount: 10,
			keyword: '',
			loading: false,
			createVisible: false,
			submitting: false,
			form: { title: '', content: '' }
		}
	},
	created() {
		this.load(1)
	},
	methods: {
		load(page) {
			this.currentPage = page || 1
			this.loading = true
			getPostList({ keyword: this.keyword, currentPage: this.currentPage, pageCount: this.pageCount })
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
		openCreate() {
			if (!this.$store.getters.isLogin) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			this.form = { title: '', content: '' }
			this.createVisible = true
		},
		submit() {
			if (!this.form.title.trim() || !this.form.content.trim()) {
				this.$message.warning('标题和内容不能为空')
				return
			}
			this.submitting = true
			createPost(this.form)
				.then((res) => {
					if (res.success) {
						this.$message.success('发布成功')
						this.createVisible = false
						this.load(1)
					} else {
						this.$message.error(res.message || '发布失败')
					}
				})
				.catch(() => this.$message.error('发布失败'))
				.finally(() => {
					this.submitting = false
				})
		}
	}
}
</script>

<style scoped>
.head {
	display: flex;
	align-items: center;
	justify-content: space-between;
}
.search {
	display: flex;
	gap: 8px;
	margin: 10px 0 6px;
}
.post-card {
	padding: 14px 0;
	border-bottom: 1px solid #f5f5f5;
	cursor: pointer;
}
.post-head {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 6px;
	font-size: 13px;
}
.avatar {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 28px;
	height: 28px;
	border-radius: 50%;
	background: #eef3ff;
	color: #3a7afe;
	font-size: 15px;
}
.post-user {
	font-weight: 600;
}
.post-time {
	color: #999;
}
.post-title {
	margin: 0 0 4px;
	font-size: 16px;
}
.post-content {
	margin: 0 0 6px;
	color: #555;
	font-size: 14px;
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}
.post-foot {
	font-size: 13px;
	color: #888;
}
</style>
