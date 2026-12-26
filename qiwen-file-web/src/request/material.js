import { get, post, put, axiosDelete } from './http.js'
import globalConfig from '@/config/index.js'

// ---------------- 课程
export const getCourseList = () => get('/course/list')

// ---------------- 资料
export const getMaterialList = (params) => get('/material/list', params)
export const getHotMaterial = (params) => get('/material/hot', params)
export const getMaterialDetail = (materialId) => get('/material/detail/' + materialId)
export const getComments = (materialId, params) => get('/material/comments/' + materialId, params)
export const addComment = (params) => post('/material/comment', params)
export const thankMaterial = (materialId) => post('/material/thanks/' + materialId)
export const getMyMaterials = (params) => get('/material/my', params)
export const updateMaterial = (materialId, params) => put('/material/' + materialId, params)
export const offlineMaterial = (materialId) => put('/material/' + materialId + '/offline')
export const onlineMaterial = (materialId) => put('/material/' + materialId + '/online')
export const uploadMaterial = (data) => post('/material/upload', data, true)
export const previewUrl = (materialId) =>
	`${globalConfig.baseContext}/material/preview/${materialId}`

// ---------------- 管理端
export const getAdminMaterials = (params) => get('/admin/material/list', params)
export const auditMaterial = (params) => put('/admin/material/audit', params)
export const getStats = () => get('/admin/stats')
export const createCourse = (params) => post('/admin/course', params)
export const updateCourse = (courseId, params) => put('/admin/course/' + courseId, params)
export const deleteCourse = (courseId) => axiosDelete('/admin/course/' + courseId)
