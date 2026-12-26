import http, { deleteData, getData, postData } from './http'
import type { MaterialForm, MaterialQuery, MaterialVO, PageResult, Result } from '../types'

/** 资料列表（分页 + 关键词 / 课程 / 类型筛选） */
export const fetchMaterials = (query: MaterialQuery = {}) =>
  getData<PageResult<MaterialVO>>('/materials', query)

/** 资料详情 */
export const fetchMaterial = (id: number | string) =>
  getData<MaterialVO>(`/materials/${id}`)

/** 下载计数 +1，返回文件地址 */
export const downloadMaterial = (id: number | string) =>
  postData<{ url: string }>(`/materials/${id}/download`)

/** 上传资料（multipart：表单字段 + 文件） */
export async function uploadMaterial(form: MaterialForm, file: File): Promise<MaterialVO> {
  const body = new FormData()
  body.append('title', form.title)
  body.append('description', form.description)
  if (form.courseId != null) body.append('courseId', String(form.courseId))
  body.append('type', form.type)
  form.tags.forEach((tag) => body.append('tags', tag))
  body.append('file', file)
  const resp = await http.post<Result<MaterialVO>>('/materials', body, { timeout: 60000 })
  return resp.data.data as MaterialVO
}

/** 我的上传 */
export const fetchMyMaterials = (page = 1, size = 10) =>
  getData<PageResult<MaterialVO>>('/materials/mine', { page, size })

/** 删除自己的资料 */
export const deleteMaterial = (id: number | string) => deleteData<null>(`/materials/${id}`)
