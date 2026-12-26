import { checkUserLoginInfo } from '_r/user.js' //引入axios封装
import common from '@/libs/globalFunction/common.js'
import globalConfig from '@/config/index.js'

export default {
	state: {
		isLogin: false, //  用户登录状态
		userInfoObj: {} //  用户信息
	},
	mutations: {
		/**
		 * 保存登录状态
		 * @param {object} state Vuex 的 state 对象
		 * @param {boolean} data 登录状态
		 */
		changeIsLogin(state, data) {
			state.isLogin = data
		},
		/**
		 * 保存用户信息
		 * @param {object} state Vuex 的 state 对象
		 * @param {boolean} data 用户信息
		 */
		changeUserInfoObj(state, data) {
			state.userInfoObj = Object.assign({}, state.userInfoObj, data)
		}
	},
	actions: {
		/**
		 * 获取用户信息
		 */
		getUserInfo(context) {
			// 未登录（没有 token）时不请求接口，避免后端返回 500
			const token = common.getCookies(globalConfig.tokenKeyName)
			if (!token) {
				context.commit('changeIsLogin', false)
				return Promise.resolve()
			}
			return checkUserLoginInfo().then((res) => {
				if (res.success) {
					// 改变登录状态
					context.commit('changeIsLogin', res.success)
					// 保存用户信息
					context.commit('changeUserInfoObj', res.data)
				} else {
					context.commit('changeIsLogin', res.success)
				}
			})
		}
	}
}
