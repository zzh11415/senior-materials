<template>
	<div class="admin-layout">
		<aside class="sidebar">
			<div class="brand">传薪管理端</div>
			<nav class="menu">
				<router-link to="/admin" exact-active-class="active">数据概览</router-link>
				<router-link to="/admin/materials" active-class="active">资料审核</router-link>
				<router-link to="/admin/courses" active-class="active">课程维护</router-link>
				<router-link to="/">返回前台</router-link>
			</nav>
		</aside>
		<div class="body">
			<header class="header">
				<span>管理员：{{ username }}</span>
				<a class="link" @click="handleLogout">退出</a>
			</header>
			<main class="content">
				<router-view />
			</main>
		</div>
	</div>
</template>

<script>
export default {
	name: 'AdminLayout',
	computed: {
		username() {
			return this.$store.state.user.userInfoObj.username || ''
		}
	},
	methods: {
		handleLogout() {
			this.$common.removeCookies(this.$config.tokenKeyName)
			this.$store.commit('changeIsLogin', false)
			this.$store.commit('changeUserInfoObj', { username: '', roleId: null })
			this.$router.push('/login')
		}
	}
}
</script>

<style scoped>
.admin-layout {
	display: flex;
	min-height: 100vh;
}
.sidebar {
	width: 180px;
	border-right: 1px solid #eee;
	padding: 12px;
	flex-shrink: 0;
}
.brand {
	font-weight: bold;
	margin-bottom: 16px;
}
.menu {
	display: flex;
	flex-direction: column;
	gap: 10px;
}
.menu a {
	color: #555;
	text-decoration: none;
	font-size: 14px;
}
.menu a.active {
	color: #409eff;
	font-weight: bold;
}
.body {
	flex: 1;
	min-width: 0;
}
.header {
	display: flex;
	justify-content: flex-end;
	gap: 12px;
	padding: 10px 16px;
	border-bottom: 1px solid #eee;
	font-size: 14px;
}
.link {
	color: #409eff;
	cursor: pointer;
}
.content {
	padding: 16px;
}
</style>
