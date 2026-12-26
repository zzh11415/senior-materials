<template>
	<div class="student-layout">
		<header class="topbar">
			<router-link to="/" class="logo">传薪</router-link>
			<nav class="nav">
				<router-link to="/">资料库</router-link>
				<router-link to="/courses">课程库</router-link>
				<router-link to="/discussion">讨论空间</router-link>
				<router-link to="/upload">上传资料</router-link>
				<router-link to="/my">我的上传</router-link>
				<router-link v-if="isAdmin" to="/admin">管理端</router-link>
			</nav>
			<div class="user-area">
				<img v-if="avatarSrc" :src="avatarSrc" class="avatar avatar-img" alt="avatar" />
				<span v-else class="avatar"><i class="el-icon-user"></i></span>
				<template v-if="isLogin">
					<div class="user-meta">
						<span class="username">{{ username }}</span>
						<span class="user-sub">和同学一起传承资料</span>
					</div>
					<a class="link" @click="handleLogout">退出</a>
				</template>
				<template v-else>
					<div class="user-meta">
						<router-link class="username" to="/login">登录传薪</router-link>
						<span class="user-sub">和同学一起交流学习</span>
					</div>
					<router-link class="link" to="/register">注册</router-link>
				</template>
			</div>
		</header>

		<main class="main">
			<router-view />
		</main>

		<!-- 手机端底部 Tab（仿笔袋：中间上传按钮） -->
		<nav class="tabbar">
			<router-link to="/" exact-active-class="tab-active" class="tab">
				<span class="tab-icon el-icon-folder-opened"></span>
				<span class="tab-label">资料库</span>
			</router-link>
			<router-link to="/discussion" active-class="tab-active" class="tab">
				<span class="tab-icon el-icon-chat-dot-round"></span>
				<span class="tab-label">讨论</span>
			</router-link>
			<router-link to="/upload" active-class="tab-active" class="tab tab-fab">
				<span class="fab-icon">+</span>
			</router-link>
			<router-link to="/courses" active-class="tab-active" class="tab">
				<span class="tab-icon el-icon-notebook-2"></span>
				<span class="tab-label">课程库</span>
			</router-link>
			<router-link to="/profile" active-class="tab-active" class="tab">
				<span class="tab-icon el-icon-user"></span>
				<span class="tab-label">我的</span>
			</router-link>
		</nav>
	</div>
</template>

<script>
export default {
	name: 'StudentLayout',
	computed: {
		isLogin() {
			return this.$store.getters.isLogin
		},
		username() {
			return this.$store.state.user.userInfoObj.username || ''
		},
		isAdmin() {
			return Number(this.$store.state.user.userInfoObj.roleId) === 1
		},
		avatarSrc() {
			const user = this.$store.state.user.userInfoObj
			return user.userId && user.imageUrl ? this.$config.baseContext + '/user/avatar/' + user.userId : ''
		}
	},
	methods: {
		handleLogout() {
			this.$common.removeCookies(this.$config.tokenKeyName)
			this.$store.commit('changeIsLogin', false)
			this.$store.commit('changeUserInfoObj', { username: '', roleId: null })
			this.$router.push('/')
		}
	}
}
</script>

<style scoped>
.student-layout {
	min-height: 100vh;
	background: #fff;
	color: #111;
}
.topbar {
	position: sticky;
	top: 0;
	z-index: 5;
	display: flex;
	align-items: center;
	gap: 16px;
	padding: 12px 20px;
	background: #fff;
	border-bottom: 1px solid #f2f2f2;
}
.logo {
	font-weight: 800;
	font-size: 18px;
	color: #111;
	text-decoration: none;
}
.nav {
	display: flex;
	gap: 16px;
	flex: 1;
}
.nav a {
	color: #555;
	font-size: 14px;
	text-decoration: none;
}
.nav a.router-link-active {
	color: #3a7afe;
	font-weight: 600;
}
.user-area {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-left: auto;
}
.avatar {
	width: 34px;
	height: 34px;
	border-radius: 50%;
	background: #eef3ff;
	color: #3a7afe;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 18px;
}
.avatar-img {
	object-fit: cover;
}
.user-meta {
	display: flex;
	flex-direction: column;
	line-height: 1.25;
}
.username {
	font-weight: 600;
	font-size: 14px;
	color: #111;
	text-decoration: none;
}
.user-sub {
	font-size: 12px;
	color: #999;
}
.link {
	color: #3a7afe;
	font-size: 13px;
	cursor: pointer;
	text-decoration: none;
}
.main {
	max-width: 960px;
	margin: 0 auto;
	padding: 16px 20px;
}
.tabbar {
	display: none;
}

@media (max-width: 600px) {
	.topbar {
		padding: 10px 12px;
		gap: 8px;
	}
	.nav {
		display: none;
	}
	.user-sub {
		display: none;
	}
	.main {
		padding: 10px 12px 78px;
	}
	.tabbar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 10;
		display: flex;
		align-items: center;
		justify-content: space-around;
		padding: 4px 0 6px;
		background: #fff;
		border-top: 1px solid #f0f0f0;
	}
	.tab {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 2px;
		min-width: 44px;
		color: #999;
		font-size: 11px;
		text-decoration: none;
	}
	.tab-active {
		color: #111;
	}
	.tab-icon {
		font-size: 20px;
	}
	.tab-fab {
		transform: translateY(-12px);
	}
	.fab-icon {
		display: flex;
		align-items: center;
		justify-content: center;
		width: 46px;
		height: 46px;
		border-radius: 50%;
		background: #111;
		color: #fff;
		font-size: 24px;
		line-height: 1;
	}
}
</style>
