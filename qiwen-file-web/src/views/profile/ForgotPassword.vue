<template>
	<div class="auth-page">
		<h2>找回密码</h2>
		<el-form label-width="80px" @submit.prevent>
			<el-form-item label="邮箱">
				<el-input v-model="form.email" placeholder="填写账号绑定的邮箱" />
			</el-form-item>
			<el-form-item label="验证码">
				<div class="code-row">
					<el-input v-model="form.code" placeholder="6 位验证码" />
					<el-button :disabled="countdown > 0" @click="sendCode">{{ countdown > 0 ? countdown + 's' : '发送验证码' }}</el-button>
				</div>
			</el-form-item>
			<el-form-item label="新密码">
				<el-input v-model="form.newPassword" type="password" placeholder="6-20 位" />
			</el-form-item>
			<el-form-item label="确认密码">
				<el-input v-model="form.confirm" type="password" />
			</el-form-item>
			<el-form-item>
				<el-button type="primary" :loading="loading" @click="submit">重置密码</el-button>
				<router-link to="/login" class="link">返回登录</router-link>
			</el-form-item>
		</el-form>
		<el-alert v-if="demoCode" :title="'演示模式验证码：' + demoCode" type="info" :closable="false" />
	</div>
</template>

<script>
import { sendEmailCode, resetPassword } from '@/request/profile.js'

export default {
	name: 'ForgotPassword',
	data() {
		return {
			form: { email: '', code: '', newPassword: '', confirm: '' },
			loading: false,
			countdown: 0,
			timer: null,
			demoCode: ''
		}
	},
	beforeUnmount() {
		if (this.timer) clearInterval(this.timer)
	},
	methods: {
		sendCode() {
			if (!/^[\w.+-]+@[\w-]+(\.[\w-]+)+$/.test(this.form.email)) {
				this.$message.warning('请输入正确的邮箱')
				return
			}
			sendEmailCode({ email: this.form.email, scene: 'reset' })
				.then((res) => {
					if (res.success) {
						this.$message.success('验证码已发送')
						this.demoCode = res.data && res.data.demoCode ? res.data.demoCode : ''
						this.countdown = 60
						this.timer = setInterval(() => {
							this.countdown -= 1
							if (this.countdown <= 0) clearInterval(this.timer)
						}, 1000)
					} else {
						this.$message.error(res.message || '发送失败')
					}
				})
				.catch(() => this.$message.error('发送失败'))
		},
		submit() {
			if (!this.form.email || !this.form.code) {
				this.$message.warning('请填写邮箱和验证码')
				return
			}
			if (this.form.newPassword.length < 6 || this.form.newPassword.length > 20) {
				this.$message.warning('密码长度 6-20 位')
				return
			}
			if (this.form.newPassword !== this.form.confirm) {
				this.$message.warning('两次输入的密码不一致')
				return
			}
			this.loading = true
			resetPassword({ email: this.form.email, code: this.form.code, newPassword: this.form.newPassword })
				.then((res) => {
					if (res.success) {
						this.$message.success('密码已重置，请重新登录')
						this.$router.push('/login')
					} else {
						this.$message.error(res.message || '重置失败')
					}
				})
				.catch(() => this.$message.error('重置失败'))
				.finally(() => {
					this.loading = false
				})
		}
	}
}
</script>

<style scoped>
.auth-page {
	max-width: 460px;
	margin: 40px auto;
	padding: 16px;
}
.code-row {
	display: flex;
	gap: 8px;
	width: 100%;
}
.link {
	margin-left: 12px;
	color: #409eff;
	font-size: 14px;
}
</style>
