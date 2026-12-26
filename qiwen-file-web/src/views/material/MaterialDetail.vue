<template>
	<div v-if="detail" class="detail">
		<button class="back" @click="$router.back()">‹ 返回</button>

		<header class="author-row">
			<span class="avatar"><i class="el-icon-user"></i></span>
			<div class="author-meta">
				<span class="author-name">{{ detail.uploaderName }}</span>
				<span class="muted">{{ detail.createTime }} · {{ fileSizeText }}</span>
			</div>
			<span class="file-ext">.{{ detail.extendName }}</span>
		</header>

		<h1 class="title">{{ detail.title }}</h1>
		<div class="tags">
			<span class="tag">{{ detail.courseName }}</span>
			<span class="tag">{{ detail.typeName }}</span>
			<span v-if="detail.major" class="tag">{{ detail.major }}</span>
			<span v-if="detail.grade" class="tag">{{ detail.grade }}</span>
		</div>
		<div class="counts">
			<span><i class="el-icon-download"></i> {{ detail.downloadCount }}</span>
			<span><i class="el-icon-star-on"></i> {{ detail.thanksCount }}</span>
			<span><i class="el-icon-chat-dot-round"></i> {{ detail.commentCount }}</span>
			<span class="file-name">{{ detail.fileName }}</span>
		</div>

		<el-alert
			v-if="detail.status === 1"
			class="alert"
			type="warning"
			:closable="false"
			title="该资料已被下架"
			:description="detail.offlineReason || ''"
		/>

		<p class="desc">{{ detail.description || '（无描述）' }}</p>

		<div class="actions">
			<el-button class="action-btn" type="primary" :disabled="detail.status === 1" @click="handleDownload">下载文件</el-button>
			<el-button class="action-btn" :type="detail.thanksed ? 'success' : 'default'" :disabled="detail.thanksed" @click="handleThanks">
				{{ detail.thanksed ? '已感谢' : '感谢' }}
			</el-button>
		</div>

		<section class="card preview">
			<h3>文件预览</h3>
			<div v-if="previewType === 'image'"><img :src="previewSrc" class="preview-img" alt="preview" /></div>
			<div v-else-if="previewType === 'pdf'"><iframe :src="previewSrc" class="preview-frame"></iframe></div>
			<div v-else-if="previewType === 'text'"><pre class="preview-text">{{ previewText }}</pre></div>
			<div v-else-if="previewType === 'video'"><video :src="previewSrc" controls class="preview-media"></video></div>
			<div v-else-if="previewType === 'audio'"><audio :src="previewSrc" controls></audio></div>
			<div v-else class="muted">该文件类型暂不支持在线预览，请下载后查看。</div>
		</section>

		<section class="card comments">
			<h3>评论（{{ detail.commentCount }}）</h3>
			<div v-for="thread in commentThreads" :key="thread.commentId" class="comment">
				<div class="comment-head">
					<b>{{ thread.userName }}</b>
					<span class="muted">{{ thread.createTime }}</span>
				</div>
				<div>{{ thread.content }}</div>
				<el-button v-if="canReply" link type="primary" @click="replyTo = thread.commentId">回复</el-button>
				<div v-for="child in thread.children" :key="child.commentId" class="comment reply">
					<div class="comment-head">
						<b>{{ child.userName }}</b>
						<span class="muted">{{ child.createTime }}</span>
					</div>
					<div>{{ child.content }}</div>
				</div>
			</div>
			<el-empty v-if="!comments.length" description="还没有评论" />

			<div class="comment-form">
				<el-input v-model="commentText" type="textarea" :rows="2" :placeholder="replyTo ? '回复该评论' : '说点什么…'" />
				<div class="comment-actions">
					<el-button type="primary" @click="submitComment">{{ replyTo ? '提交回复' : '发表评论' }}</el-button>
					<el-button v-if="replyTo" @click="replyTo = null">取消回复</el-button>
				</div>
			</div>
		</section>
	</div>
</template>

<script>
import {
	getComments,
	addComment,
	getMaterialDetail,
	thankMaterial,
	previewUrl
} from '@/request/material.js'

const IMAGE_EXT = ['png', 'jpg', 'jpeg', 'gif', 'webp', 'bmp', 'svg']
const TEXT_EXT = ['txt', 'md', 'java', 'js', 'css', 'json', 'xml', 'html', 'sql']
const VIDEO_EXT = ['mp4', 'webm']
const AUDIO_EXT = ['mp3', 'wav', 'flac']

export default {
	name: 'MaterialDetail',
	data() {
		return {
			detail: null,
			comments: [],
			commentText: '',
			replyTo: null,
			previewText: ''
		}
	},
	computed: {
		materialId() {
			return this.$route.params.materialId
		},
		previewSrc() {
			return previewUrl(this.materialId)
		},
		previewType() {
			const ext = (this.detail?.extendName || '').toLowerCase()
			if (IMAGE_EXT.includes(ext)) return 'image'
			if (ext === 'pdf') return 'pdf'
			if (TEXT_EXT.includes(ext)) return 'text'
			if (VIDEO_EXT.includes(ext)) return 'video'
			if (AUDIO_EXT.includes(ext)) return 'audio'
			return 'other'
		},
		fileSizeText() {
			const size = Number(this.detail?.fileSize || 0)
			if (size < 1024) return size + ' B'
			if (size < 1024 * 1024) return (size / 1024).toFixed(1) + ' KB'
			return (size / 1024 / 1024).toFixed(1) + ' MB'
		},
		isLogin() {
			return this.$store.getters.isLogin
		},
		currentUserId() {
			return this.$store.state.user.userInfoObj.userId
		},
		commentThreads() {
			const parents = this.comments.filter((item) => !item.parentId)
			return parents.map((parent) => ({
				...parent,
				children: this.comments.filter((item) => item.parentId === parent.commentId)
			}))
		},
		canReply() {
			return this.isLogin && this.detail && this.detail.uploaderId === this.currentUserId
		}
	},
	watch: {
		previewType: {
			immediate: true,
			handler(type) {
				if (type === 'text') {
					fetch(this.previewSrc)
						.then((res) => res.text())
						.then((text) => {
							this.previewText = text
						})
						.catch(() => {
							this.previewText = '预览加载失败'
						})
				}
			}
		}
	},
	created() {
		this.loadDetail()
		this.loadComments()
	},
	methods: {
		loadDetail() {
			getMaterialDetail(this.materialId)
				.then((res) => {
					if (res.success) {
						this.detail = res.data
					}
				})
				.catch(() => this.$message.error('加载失败'))
		},
		loadComments() {
			getComments(this.materialId, { currentPage: 1, pageCount: 100 })
				.then((res) => {
					if (res.success) {
						this.comments = res.dataList || []
					}
				})
				.catch(() => {})
		},
		async handleDownload() {
			const token = this.$common.getCookies(this.$config.tokenKeyName)
			if (!token) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			const res = await fetch(this.$config.baseContext + '/material/download/' + this.materialId, {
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
			link.download = this.detail.fileName || 'download'
			link.click()
			URL.revokeObjectURL(url)
			this.loadDetail()
		},
		handleThanks() {
			if (!this.isLogin) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			thankMaterial(this.materialId)
				.then((res) => {
					if (res.success) {
						this.$message.success('感谢成功')
						this.loadDetail()
					} else {
						this.$message.warning(res.message || '操作失败')
					}
				})
				.catch(() => this.$message.error('操作失败'))
		},
		submitComment() {
			if (!this.isLogin) {
				this.$message.warning('请先登录')
				this.$router.push({ path: '/login', query: { Rurl: this.$route.fullPath } })
				return
			}
			if (!this.commentText.trim()) {
				this.$message.warning('请输入内容')
				return
			}
			addComment({ materialId: this.materialId, content: this.commentText.trim(), parentId: this.replyTo })
				.then((res) => {
					if (res.success) {
						this.$message.success('发布成功')
						this.commentText = ''
						this.replyTo = null
						this.loadComments()
						this.loadDetail()
					} else {
						this.$message.warning(res.message || '发布失败')
					}
				})
				.catch(() => this.$message.error('发布失败'))
		}
	}
}
</script>

<style scoped>
.detail {
	padding-bottom: 12px;
}
.back {
	border: none;
	background: none;
	color: #666;
	font-size: 14px;
	padding: 0;
	margin-bottom: 10px;
	cursor: pointer;
}
.author-row {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-bottom: 10px;
}
.avatar {
	display: flex;
	align-items: center;
	justify-content: center;
	width: 34px;
	height: 34px;
	border-radius: 50%;
	background: #eef3ff;
	color: #3a7afe;
	font-size: 18px;
}
.author-meta {
	display: flex;
	flex-direction: column;
	line-height: 1.25;
	flex: 1;
}
.author-name {
	font-weight: 600;
	font-size: 14px;
}
.file-ext {
	font-size: 12px;
	color: #3a7afe;
	background: #eef3ff;
	border-radius: 4px;
	padding: 2px 6px;
}
.title {
	font-size: 22px;
	margin: 0 0 8px;
}
.tags {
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
.counts {
	display: flex;
	flex-wrap: wrap;
	gap: 16px;
	align-items: center;
	font-size: 13px;
	color: #888;
	margin-bottom: 8px;
}
.file-name {
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	max-width: 100%;
}
.muted {
	color: #999;
	font-size: 12px;
}
.alert {
	margin: 10px 0;
}
.desc {
	margin: 10px 0;
	white-space: pre-wrap;
	color: #333;
}
.actions {
	display: flex;
	gap: 10px;
	margin-bottom: 14px;
}
.action-btn {
	flex: 1;
}
.card {
	border-radius: 12px;
	background: #fafbfc;
	padding: 12px 14px;
	margin-bottom: 12px;
}
.card h3 {
	margin: 0 0 10px;
	font-size: 15px;
}
.preview-img {
	max-width: 100%;
	border-radius: 8px;
}
.preview-frame {
	width: 100%;
	height: 480px;
	border: 1px solid #eee;
	border-radius: 8px;
	background: #fff;
}
.preview-text {
	background: #fff;
	border-radius: 8px;
	padding: 10px;
	max-height: 360px;
	overflow: auto;
	white-space: pre-wrap;
	margin: 0;
}
.preview-media {
	max-width: 100%;
}
.comment {
	border-bottom: 1px solid #f0f0f0;
	padding: 8px 0;
}
.comment.reply {
	margin-left: 18px;
	padding-left: 10px;
	border-left: 2px solid #eef3ff;
	border-bottom: none;
}
.comment-head {
	display: flex;
	gap: 10px;
	font-size: 13px;
	margin-bottom: 4px;
}
.comment-form {
	margin-top: 12px;
}
.comment-actions {
	margin-top: 8px;
	display: flex;
	gap: 8px;
}
</style>
