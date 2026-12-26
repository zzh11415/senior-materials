import axios, { type AxiosInstance, type AxiosResponse } from 'axios'
import router from '../router'
import type { Result } from '../types'

/**
 * HTTP 客户端
 * - baseURL 固定 /api（开发环境由 Vite proxy 转发到后端）
 * - withCredentials：携带 Session Cookie
 * - CSRF：自动从 XSRF-TOKEN Cookie 读取并放到 X-XSRF-TOKEN 请求头
 * - 统一错误处理：401 跳登录 / 429 限流提示 / 业务码非成功码抛错
 */

/** 读取 Cookie（CSRF token 在 XSRF-TOKEN 里） */
function getCookie(name: string): string {
  const match = document.cookie.match(new RegExp('(^| )' + name + '=([^;]*)'))
  return match ? decodeURIComponent(match[2]) : ''
}

/** 后端成功码约定：Result 类用 0，少数接口硬编码 200/201，均视为成功 */
function isOkCode(code: number): boolean {
  return code === 0 || code === 200 || code === 201
}

/** /auth/me 是登录态探测接口：未登录属于正常状态，不应触发跳登录页 */
function isAuthProbe(url?: string): boolean {
  return !!url && url.includes('/auth/me')
}

const http: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
})

// 请求拦截：非幂等请求强制带 CSRF 头（Cookie 没有时的兜底）
http.interceptors.request.use((config) => {
  const method = (config.method || 'get').toLowerCase()
  if (['post', 'put', 'delete', 'patch'].includes(method)) {
    const token = getCookie('XSRF-TOKEN')
    if (token && !config.headers?.['X-XSRF-TOKEN']) {
      config.headers['X-XSRF-TOKEN'] = token
    }
    config.headers['X-Requested-With'] = 'XMLHttpRequest'
  }
  return config
})

// 响应拦截：统一解包 Result<T> / 集中错误处理
http.interceptors.response.use(
  (resp: AxiosResponse<Result<unknown>>) => {
    const body = resp.data
    if (body && typeof body.code === 'number') {
      if (body.code === 401 && !isAuthProbe(resp.config?.url)) {
        const current = window.location.pathname + window.location.search
        if (!current.startsWith('/login')) {
          router.push('/login?redirect=' + encodeURIComponent(current))
        }
        return Promise.reject(new Error(body.message || '请先登录'))
      }
      if (!isOkCode(body.code)) {
        return Promise.reject(new Error(body.message || '请求失败'))
      }
    }
    return resp
  },
  (error) => {
    const status = error.response?.status
    const serverMsg = error.response?.data?.message
    if (status === 401) {
      if (!isAuthProbe(error.config?.url)) {
        router.push('/login')
      }
    } else if (status === 403) {
      error.message = serverMsg || '没有权限执行该操作'
    } else if (status === 429) {
      error.message = serverMsg || '请求过于频繁，请稍后再试'
    } else if (status === 413) {
      error.message = serverMsg || '文件太大，请压缩后再上传'
    } else if (serverMsg) {
      error.message = serverMsg
    } else if (status && status >= 500) {
      error.message = '服务器开小差了，请稍后再试'
    } else if (!error.response) {
      error.message = '网络连接失败'
    }
    return Promise.reject(error)
  },
)

/** 便捷方法：直接返回 Result.data */
export async function getData<T>(url: string, params?: object): Promise<T> {
  const resp = await http.get<Result<T>>(url, { params })
  return resp.data.data as T
}

export async function postData<T>(url: string, data?: object): Promise<T> {
  const resp = await http.post<Result<T>>(url, data)
  return resp.data.data as T
}

export async function putData<T>(url: string, data?: object): Promise<T> {
  const resp = await http.put<Result<T>>(url, data)
  return resp.data.data as T
}

export async function deleteData<T>(url: string): Promise<T> {
  const resp = await http.delete<Result<T>>(url)
  return resp.data.data as T
}

/** 登出（后端清除 Session） */
export async function logout(): Promise<void> {
  await http.post('/auth/logout')
}

export default http
