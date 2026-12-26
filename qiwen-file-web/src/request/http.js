import axios from 'axios'
import globalConfig from '@/config/index.js'
import common from '@/libs/globalFunction/common.js'
import router from '@/router/router'
import { ElMessageBox, ElMessage } from 'element-plus'

// 登录提醒
const loginTip = function () {
	ElMessageBox.alert('您尚未登录，请先登录', '操作提示', {
		confirmButtonText: '确定',
		callback: () => {
			router.push({
				path: '/login',
				query: { Rurl: router.currentRoute.value.fullPath } //  将当前页面的url传递给login页面进行操作
			})
		}
	})
}

// 请求超时时间
axios.defaults.timeout = 10000 * 5

// 请求基础 URL
axios.defaults.baseURL = globalConfig.baseContext

// POST 请求头
axios.defaults.headers.post['Content-Type'] =
	'application/x-www-form-urlencoded'

// 请求携带cookie
axios.defaults.withCredentials = true

// 请求拦截器
axios.interceptors.request.use(
	(config) => {
		const token = common.getCookies(globalConfig.tokenKeyName)
		if (token) {
			config.headers['token'] = token
		}
		return config
	},
	(error) => {
		console.log(error)
		return Promise.reject(error)
	}
)

// 响应拦截器
axios.interceptors.response.use(
	(response) => {
		if (response.status === 200) {
			return Promise.resolve(response)
		}
	},
	// 服务器状态码不是200的情况
	(error) => {
		if (error.response && error.response.status) {
			console.log(error.response)
			switch (error.response.status) {
				case 404:
					ElMessage.warning('接口不存在，请刷新重试或联系管理员')
					break
				case 401:
					loginTip()
					break
				case 500:
					ElMessage.error('服务异常，请稍后刷新重试或联系管理员')
					break
				case 502:
					ElMessage.error('服务异常，请稍后刷新重试或联系管理员')
					break
				default:
					ElMessage.warning(
						(error.response.data && error.response.data.message) ||
							'请求失败，请稍后重试'
					)
					return Promise.reject(error.response)
			}
			return Promise.reject(error.response)
		}
		ElMessage.error('网络异常，请检查网络连接或后端服务是否启动')
		return Promise.reject(error)
	}
)

/**
 * 封装 get方法 对应 GET 请求
 * @param {string} url 请求url
 * @param {object} params 查询参数
 * @returns {Promise}
 */
export function get(url, params) {
	return new Promise((resolve, reject) => {
		axios
			.get(url, {
				params: params
			})
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err && err.data ? err.data : err)
			})
	})
}
/**
 * 封装 post 方法，对应 POST 请求
 * @param {string} url 请求url
 * @param {object} data 请求体
 * @param {boolean | undefined} info 请求体是否为 FormData 格式
 * @returns {Promise}
 */
export function post(url, data = {}, info) {
	return new Promise((resolve, reject) => {
		let newData = data
		if (info) {
			//  转formData格式
			newData = new FormData()
			for (let i in data) {
				newData.append(i, data[i])
			}
		}
		axios
			.post(url, newData, info ? undefined : { headers: { 'Content-Type': 'application/json' } })
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err && err.data ? err.data : err)
			})
	})
}

/**
 * 封装 put 方法，对应 PUT 请求
 * @param {string} url 请求url
 * @param {object} params 请求体
 * @returns {Promise}
 */
export function put(url, params = {}) {
	return new Promise((resolve, reject) => {
		axios.put(url, params).then(
			(res) => {
				resolve(res.data)
			},
			(err) => {
				reject(err && err.data ? err.data : err)
			}
		)
	})
}

/**
 * 封装 axiosDelete 方法，对应 DELETE 请求
 * @param {string} url 请求url
 * @param {object} params 请求体
 * @returns {Promise}
 */
export function axiosDelete(url, params = {}) {
	return new Promise((resolve, reject) => {
		axios
			.delete(url, params)
			.then((res) => {
				resolve(res.data)
			})
			.catch((err) => {
				reject(err && err.data ? err.data : err)
			})
	})
}
