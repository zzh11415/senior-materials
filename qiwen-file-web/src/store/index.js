import { createStore } from 'vuex'

import user from './module/user' // 用户模块

export default createStore({
	getters: {
		// 登录状态
		isLogin: (state) => state.user.isLogin,
		// 用户名
		username: (state) => state.user.userInfoObj.username,
		// 用户ID
		userId: (state) => state.user.userInfoObj.userId,
		// 角色：1 管理员，2 学生
		roleId: (state) => state.user.userInfoObj.roleId
	},
	modules: {
		user
	}
})
