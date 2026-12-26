<template>
	<div class="profile">
		<div class="user-card">
			<div class="avatar-wrap">
				<img v-if="profile.imageUrl" :src="avatarSrc" class="avatar-img" alt="avatar" />
				<span v-else class="avatar"><i class="el-icon-user"></i></span>
				<input ref="avatarInput" type="file" accept="image/*" hidden @change="onAvatarChange" />
				<el-button size="small" :loading="avatarUploading" @click="$refs.avatarInput.click()">更换头像</el-button>
				<span class="muted">jpg / png / gif / webp，最大 10MB</span>
			</div>
			<div class="user-meta">
				<div class="user-name">{{ profile.username }}</div>
				<div class="muted">{{ profile.roleName }} · {{ profile.telephone }}</div>
			</div>
		</div>

		<div class="card">
			<h3>个人信息</h3>
			<el-form label-position="top">
				<el-form-item label="用户名">
					<el-input v-model="form.username" maxlength="20" />
				</el-form-item>
				<el-form-item label="邮箱（用于找回密码）">
					<el-input v-model="form.email" placeholder="example@mail.com" />
				</el-form-item>
				<el-form-item label="手机号">
					<el-input :model-value="profile.telephone" disabled />
				</el-form-item>
				<el-form-item label="注册时间">
					<el-input :model-value="profile.registerTime" disabled />
				</el-form-item>
				<el-button type="primary" :loading="saving" @click="save">保存</el-button>
			</el-form>
		</div>

		<div class="card links">
			<router-link to="/my">我的上传</router-link>
			<router-link to="/discussion">讨论空间</router-link>
			<router-link v-if="isAdmin" to="/admin">管理端</router-link>
			<a @click="handleLogout">退出登录</a>
		</div>
	</div>
</template>

<script>
import { getProfile, updateProfile, uploadAvatar, avatarUrl, logout } from '@/request/profile.js'

const AVATAR_MAX = 10 * 1024 * 1024

export default {
	name: 'Profile',
	data() {
		return {
			profile: {},
			form: { username: '', email: '' },
			saving: false,
			avatarUploading: false,
			avatarTs: Date.now()
		}
	},
	computed: {
		isAdmin() {
			return Number(this.profile.roleId) === 1
		},
		avatarSrc() {
			return this.profile.userId ? avatarUrl(this.profile.userId) + '?t=' + this.avatarTs : ''
		}
	},
	created() {
		this.load()
	},
	methods: {
		load() {
			getProfile()
				.then((res) => {
					if (res.success) {
						this.profile = res.data || {}
						this.form.username = this.profile.username
						this.form.email = this.profile.email || ''
					}
				})
				.catch(() => this.$message.error('加载失败'))
		},
		save() {
			if (!this.form.username.trim()) {
				this.$message.warning('用户名不能为空')
				return
			}
			this.saving = true
			updateProfile(this.form)
				.then((res) => {
					if (res.success) {
						this.$message.success('保存成功')
						this.profile.username = this.form.username
						this.profile.email = this.form.email
						this.$store.commit('changeUserInfoObj', { username: this.form.username })
					} else {
						this.$message.error(res.message || '保存失败')
					}
				})
				.catch(() => this.$message.error('保存失败'))
				.finally(() => {
					this.saving = false
				})
		},
		onAvatarChange(event) {
			const file = event.target.files && event.target.files[0]
			event.target.value = ''
			if (!file) return
			if (!file.type.startsWith('image/')) {
				this.$message.warning('请选择图片文件')
				return
			}
			if (file.size > AVATAR_MAX) {
				this.$message.warning('头像不能超过 10MB')
				return
			}
			this.avatarUploading = true
			uploadAvatar({ file })
				.then((res) => {
					if (res.success) {
						this.$message.success('头像已更新')
						this.profile.imageUrl = res.data.imageUrl
						this.avatarTs = Date.now()
						this.$store.commit('changeUserInfoObj', { imageUrl: res.data.imageUrl })
					} else {
						this.$message.error(res.message || '上传失败')
					}
				})
				.catch(() => this.$message.error('上传失败'))
				.finally(() => {
					this.avatarUploading = false
				})
		},
		handleLogout() {
			logout().catch(() => {})
			this.$common.removeCookies(this.$config.tokenKeyName)
			this.$store.commit('changeIsLogin', false)
			this.$store.commit('changeUserInfoObj', { username: '', roleId: null, imageUrl: null })
			this.$router.push('/')
		}
	}
}
</script>

<style scoped>
.user-card {
	display: flex;
	align-items: center;
	gap: 14px;
	background: #f2f6ff;
	border-radius: 14px;
	padding: 16px;
	margin-bottom: 16px;
}
.avatar-wrap {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 6px;
}
.avatar,
.avatar-img {
	width: 64px;
	height: 64px;
	border-radius: 50%;
	object-fit: cover;
	background: #fff;
	color: #3a7afe;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 30px;
}
.user-meta {
	flex: 1;
}
.user-name {
	font-size: 18px;
	font-weight: 700;
}
.card {
	background: #fafbfc;
	border-radius: 12px;
	padding: 14px;
	margin-bottom: 12px;
}
.card h3 {
	margin: 0 0 10px;
	font-size: 15px;
}
.links {
	display: flex;
	flex-wrap: wrap;
	gap: 16px;
	font-size: 14px;
}
.links a {
	color: #3a7afe;
	cursor: pointer;
}
.muted {
	color: #999;
	font-size: 12px;
}
</style>
