import { get, post, axiosDelete } from './http.js'

// 讨论帖列表（公开）
export const getPostList = (params) => get('/discussion/list', params)
// 帖子详情（公开）
export const getPostDetail = (postId) => get('/discussion/detail/' + postId)
// 发帖
export const createPost = (params) => post('/discussion', params)
// 回复
export const replyPost = (params) => post('/discussion/comment', params)
// 删除帖子（作者或管理员）
export const deletePost = (postId) => axiosDelete('/discussion/' + postId)
