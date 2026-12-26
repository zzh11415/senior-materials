<template>
	<div class="auth-page">
		<h2>登录</h2>
		<el-form label-width="70px" @submit.prevent>
			<el-form-item label="手机号">
				<el-input v-model="form.telephone" placeholder="请输入手机号" />
			</el-form-item>
			<el-form-item label="密码">
				<el-input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="submit" />
			</el-form-item>
			<el-form-item>
				<el-button type="primary" :loading="loading" @click="submit">登录</el-button>
				<router-link to="/register" class="link">没有账号？去注册</router-link>
				<router-link to="/forgot-password" class="link">忘记密码？</router-link>
			</el-form-item>
		</el-form>
	</div>
</template>

<script>
import { login } from '_r/user.js'
import common from '@/libs/globalFunction/common.js'
import config from '@/config/index.js'

export default {
	name: 'Login',
	data() {
		return {
			form: { telephone: '', password: '' },
			loading: false
		}
	},
	methods: {
		submit() {
			if (!this.form.telephone || !this.form.password) {
				this.$message.warning('请输入手机号和密码')
				return
			}
			this.loading = true
			login(this.form)
				.then((res) => {
					if (res.success) {
						common.setCookies(config.tokenKeyName, res.data.token)
						this.$store.commit('changeIsLogin', true)
						this.$store.commit('changeUserInfoObj', res.data)
						const rurl = this.$route.query.Rurl
						if (rurl) {
							this.$router.replace(rurl)
						} else if (Number(res.data.roleId) === 1) {
							this.$router.replace('/admin')
						} else {
							this.$router.replace('/')
						}
					} else {
						this.$message.error(res.message || '登录失败')
					}
				})
				.catch(() => this.$message.error('登录失败'))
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
