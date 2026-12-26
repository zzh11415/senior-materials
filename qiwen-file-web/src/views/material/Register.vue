<template>
	<div class="auth-page">
		<h2>注册</h2>
		<el-form label-width="80px" @submit.prevent>
			<el-form-item label="用户名">
				<el-input v-model="form.username" placeholder="请输入用户名" />
			</el-form-item>
			<el-form-item label="手机号">
				<el-input v-model="form.telephone" placeholder="11 位手机号" />
			</el-form-item>
			<el-form-item label="密码">
				<el-input v-model="form.password" type="password" placeholder="6-20 位，不含中文" />
			</el-form-item>
			<el-form-item label="确认密码">
				<el-input v-model="form.password2" type="password" placeholder="再次输入密码" />
			</el-form-item>
			<el-form-item label="角色">
				<el-radio-group v-model="form.roleId">
					<el-radio :value="2">普通学生</el-radio>
					<el-radio :value="1">平台管理员</el-radio>
				</el-radio-group>
			</el-form-item>
			<el-form-item>
				<el-button type="primary" :loading="loading" @click="submit">注册</el-button>
				<router-link to="/login" class="link">已有账号？去登录</router-link>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { addUser } from '_r/user.js'

export default {
	name: 'Register',
	data() {
		return {
			form: { username: '', telephone: '', password: '', password2: '', roleId: 2 },
			loading: false
		}
	},
	methods: {
		submit() {
			if (!this.form.username.trim() || !this.form.telephone || !this.form.password) {
				this.$message.warning('请填写完整信息')
				return
			}
			if (!/^1\d{10}$/.test(this.form.telephone)) {
				this.$message.warning('请输入 11 位手机号')
				return
			}
			if (this.form.password.length < 6 || this.form.password.length > 20) {
				this.$message.warning('密码长度 6-20 位')
				return
			}
			if (this.form.password !== this.form.password2) {
				this.$message.warning('两次输入的密码不一致')
				return
			}
			this.loading = true
			const { password2, ...payload } = this.form
			addUser(payload)
				.then((res) => {
					if (res.success) {
						this.$message.success('注册成功，请登录')
						this.$router.push('/login')
					} else {
						this.$message.error(res.message || '注册失败')
					}
				})
				.catch(() => this.$message.error('注册失败'))
				.finally(() => {
					this.loading = false
				})
		}
	}
}
</script>

<style scoped>
.auth-page {
	max-width: 420px;
	margin: 60px auto;
	padding: 16px;
}
.link {
	margin-left: 12px;
	color: #409eff;
	font-size: 14px;
}
</style>
