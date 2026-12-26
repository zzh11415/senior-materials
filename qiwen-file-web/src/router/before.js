import router from '@/router/router'
import store from '@/store/index.js'

// 全局前置守卫：登录校验 + 管理员角色校验
router.beforeEach((to, from, next) => {
	const requiresAuth = to.matched.some((m) => m.meta.requireAuth)
	const requiresAdmin = to.matched.some((m) => m.meta.requireAdmin)

	if (to.meta.title) {
		document.title = `${to.meta.title} - 传薪`
	}

	if (requiresAuth || requiresAdmin) {
		store.dispatch('getUserInfo').then(() => {
			if (!store.getters.isLogin) {
				next({ path: '/login', query: { Rurl: to.fullPath } })
			} else if (requiresAdmin && Number(store.state.user.userInfoObj.roleId) !== 1) {
				next('/')
			} else {
				next()
			}
		})
	} else {
		next()
		// 顺带刷新登录状态，用于顶部栏显示
		store.dispatch('getUserInfo')
	}
})
