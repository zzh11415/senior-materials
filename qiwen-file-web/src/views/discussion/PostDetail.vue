<template>
	<div v-if="post" class="post-detail">
		<button class="back" @click="$router.back()">‹ 返回</button>

		<header class="post-head">
			<span class="avatar"><i class="el-icon-user"></i></span>
			<div class="post-meta">
				<span class="post-user">{{ post.userName }}</span>
				<span class="muted">{{ post.createTime }}</span>
			</div>
			<el-button v-if="canDelete" size="small" type="danger" @click="handleDelete">删除</el-button>
		</header>

		<h2 class="title">{{ post.title }}</h2>
		<p class="content">{{ post.content }}</p>

		<section class="replies">
			<h3>全部回复（{{ post.commentCount }}）</h3>
			<div v-for="thread in threads" :key="thread.postCommentId" class="reply-item">
				<div class="reply-head">
					<b>{{ thread.userName }}</b>
					<span class="muted">{{ thread.createTime }}</span>
				</div>
				<div class="reply-content">{{ thread.content }}</div>
				<el-button link type="primary" @click="replyTo = thread.postCommentId">回复</el-button>
				<div v-for="child in thread.children" :key="child.postCommentId" class="reply-child">
					<div class="reply-head">
						<b>{{ child.userName }}</b>
						<span class="muted">{{ child.createTime }}</span>
					</div>
					<div class="reply-content">{{ child.content }}</div>
				</div>
			</div>
			<el-empty v-if="!post.comments || !post.comments.length" description="还没有回复" />
		</section>

		<section class="reply-form">
			<el-input v-model="replyContent" type="textarea" :rows="2" :placeholder="replyTo ? '回复该楼…' : '说点什么…'" />
			<div class="reply-actions">
				<el-button type="primary" @click="submitReply">发表回复</el-button>
				<el-button v-if="replyTo" @click="replyTo = null">取消回复</el-button>
			</div>
		</section>
	</div>
</template>

<script>
import { ElMessageBox } from 'element-plus'
import { getPostDetail, replyPost, deletePost } from '@/request/discussion.js'

export default {
	name: 'PostDetail',
	data() {
		return { post: null, replyTo: null, replyContent: '' }
	},
	computed: {
		postId() {
			return this.$route.params.postId
		},
		threads() {
			const comments = (this.post && this.post.comments) || []
			const parents = comments.filter((c) => !c.parentId)
			return parents.map((p) => ({ ...p, children: comments.filter((c) => c.parentId === p.postCommentId) }))
		},
		currentUserId() {
			return this.$store.state.user.userInfoObj.userId
		},
		isAdmin() {
			return Number(this.$store.state.user.userInfoObj.roleId) === 1
		},
		canDelete() {
			return this.post && this.$store.getters.isLogin && (this.post.userId === this.currentUserId || this.isAdmin)
		}
	},
	created() {
		this.load()
	},
	methods: {
		load() {
			getPostDetail(this.postId)
				.then((res) => {
					if (res.success) this.post = res.data
					else this.$message.error(res.message || '帖子不存在')
				})
				.catch(() => this.$message.error('加载失败'))
		},
		submitReply() {
			if (!this.$store.getters.isLogin) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			if (!this.replyContent.trim()) {
				this.$message.warning('请输入内容')
				return
			}
			replyPost({ postId: this.postId, content: this.replyContent.trim(), parentId: this.replyTo })
				.then((res) => {
					if (res.success) {
						this.$message.success('回复成功')
						this.replyContent = ''
						this.replyTo = null
						this.load()
					} else {
						this.$message.error(res.message || '回复失败')
					}
				})
				.catch(() => this.$message.error('回复失败'))
		},
		handleDelete() {
			ElMessageBox.confirm('确定删除这个帖子？', '提示', { type: 'warning' })
				.then(() => deletePost(this.postId))
				.then((res) => {
					if (res.success) {
						this.$message.success('已删除')
						this.$router.replace('/discussion')
					} else {
						this.$message.error(res.message || '删除失败')
					}
				})
				.catch(() => {})
		}
	}
}
</script>

<style scoped>
.back {
	border: none;
	background: none;
	color: #666;
	font-size: 14px;
	padding: 0;
	margin-bottom: 10px;
	cursor: pointer;
}
.post-head {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 10px;
}
.avatar {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 32px;
	height: 32px;
	border-radius: 50%;
	background: #eef3ff;
	color: #3a7afe;
	font-size: 16px;
}
.post-meta {
	display: flex;
	flex-direction: column;
	line-height: 1.25;
	flex: 1;
}
.post-user {
	font-weight: 600;
	font-size: 14px;
}
.muted {
	color: #999;
	font-size: 12px;
}
.title {
	margin: 0 0 8px;
	font-size: 20px;
}
.content {
	white-space: pre-wrap;
	color: #333;
	margin: 0 0 16px;
}
.replies {
	background: #fafbfc;
	border-radius: 12px;
	padding: 12px 14px;
	margin-bottom: 12px;
}
.replies h3 {
	margin: 0 0 8px;
	font-size: 15px;
}
.reply-item {
	padding: 8px 0;
	border-bottom: 1px solid #f0f0f0;
}
.reply-head {
	display: flex;
	gap: 10px;
	align-items: center;
	font-size: 13px;
}
.reply-content {
	margin: 4px 0;
	font-size: 14px;
}
.reply-child {
	margin: 8px 0 0 18px;
	padding-left: 10px;
	border-left: 2px solid #eef3ff;
}
.reply-actions {
	margin-top: 8px;
	display: flex;
	gap: 8px;
}
</style>
