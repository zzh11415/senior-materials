import { deleteData, getData, postData, putData } from './http'
import type { CourseVO, DashboardStats, MaterialVO, PageResult } from '../types'

/** 后台概览统计 */
export const fetchDashboardStats = () => getData<DashboardStats>('/admin/stats')

/** 待审核资料 */
export const fetchPendingMaterials = (page = 1, size = 10) =>
  getData<PageResult<MaterialVO>>('/admin/materials/pending', { page, size })

/** 审核资料：action = approve / reject */
export const auditMaterial = (id: number, action: 'approve' | 'reject', reason?: string) =>
  postData<null>(`/admin/materials/${id}/audit`, { action, reason })

/** 课程管理 */
export const fetchAdminCourses = () => getData<CourseVO[]>('/admin/courses')

export const createCourse = (payload: { name: string; code?: string; teacher?: string }) =>
  postData<CourseVO>('/admin/courses', payload)

export const updateCourse = (id: number, payload: { name: string; code?: string; teacher?: string }) =>
  putData<CourseVO>(`/admin/courses/${id}`, payload)

export const deleteCourse = (id: number) => deleteData<null>(`/admin/courses/${id}`)
