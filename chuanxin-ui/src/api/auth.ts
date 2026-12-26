import http, { getData, postData } from './http'
import type { LoginForm, RegisterForm, Result, UserVO } from '../types'

/** 登录（后端返回当前用户；CSRF 头由 http 拦截器统一带上） */
export const login = (form: LoginForm) => postData<UserVO>('/auth/login', form)

/** 注册 */
export const register = (form: RegisterForm) => postData<UserVO>('/auth/register', form)

/** 登出 */
export async function logout(): Promise<void> {
  await http.post('/auth/logout')
}

/** 当前登录用户（未登录时后端返回 401，由调用方 catch 后视为 null） */
export const fetchMe = () => getData<UserVO>('/auth/me')

/** 发送注册邮箱验证码（如后端启用 SMTP） */
export const sendEmailCode = (email: string) =>
  postData<{ devCode: string | null }>('/auth/email-code', { email })

export type { Result }
