import { get, post, put } from './http.js'
import config from '@/config/index.js'

// 个人信息
export const getProfile = () => get('/user/profile')
export const updateProfile = (params) => put('/user/profile', params)
// 头像（FormData）
export const uploadAvatar = (data) => post('/user/avatar', data, true)
export const avatarUrl = (userId) => `${config.baseContext}/user/avatar/${userId}`
// 退出
export const logout = () => post('/user/logout')
// 邮箱验证码 / 找回密码
export const sendEmailCode = (params) => post('/user/email/code', params)
export const resetPassword = (params) => post('/user/resetPassword', params)
