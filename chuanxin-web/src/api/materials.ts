import { get, post, postMultipart, put } from "./http";
import type {
  CommentQuery,
  CommentVO,
  IdResult,
  MaterialCommentPayload,
  MaterialQuery,
  MaterialUploadPayload,
  MaterialUpdatePayload,
  MaterialVO,
  PageResult,
  ThanksResult,
} from "@/types/api";

/* ============================================================
   资料域（接口契约 §5）
   公开列表只含 status=0；上传成功即上架，由管理员事后审核下架
   ============================================================ */

/** 资料列表（分页 + 筛选） */
export function fetchMaterials(
  query: MaterialQuery = {},
): Promise<PageResult<MaterialVO>> {
  return get<PageResult<MaterialVO>>("/materials", { ...query });
}

/** 资料详情 */
export function fetchMaterial(id: number): Promise<MaterialVO> {
  return get<MaterialVO>(`/materials/${id}`);
}

/** 创新功能 C02 热门榜：按「下载 + 2×感谢」热度加权的上架资料 Top N */
export function fetchHotMaterials(limit = 10): Promise<MaterialVO[]> {
  return get<MaterialVO[]>("/materials/hot", { limit });
}

/** 上传资料（multipart：file + title + courseId + type/major/grade/description） */
export function uploadMaterial(
  payload: MaterialUploadPayload,
  onProgress?: (pct: number) => void,
): Promise<IdResult> {
  const form = new FormData();
  form.append("file", payload.file);
  form.append("title", payload.title);
  form.append("courseId", String(payload.courseId));
  if (payload.type) form.append("type", String(payload.type));
  if (payload.major) form.append("major", payload.major);
  if (payload.grade) form.append("grade", payload.grade);
  if (payload.description) form.append("description", payload.description);
  return postMultipart<IdResult>("/materials", form, onProgress);
}

/** 作者修改资料元数据（不能换文件、不改上下架状态） */
export function updateMaterial(
  id: number,
  payload: MaterialUpdatePayload,
): Promise<void> {
  return put<never>(`/materials/${id}`, payload).then(() => undefined);
}

/** 作者下架 */
export function offlineMaterial(id: number): Promise<void> {
  return put<never>(`/materials/${id}/offline`).then(() => undefined);
}

/** 作者重新上架 */
export function onlineMaterial(id: number): Promise<void> {
  return put<never>(`/materials/${id}/online`).then(() => undefined);
}

/** 感谢资料（同一用户仅 1 次；重复 → 409/4006） */
export function thanksMaterial(id: number): Promise<ThanksResult> {
  return post<ThanksResult>(`/materials/${id}/thanks`);
}

/** 资料评论（时间正序） */
export function fetchMaterialComments(
  id: number,
  query: CommentQuery = {},
): Promise<PageResult<CommentVO>> {
  return get<PageResult<CommentVO>>(`/materials/${id}/comments`, { ...query });
}

/** 发表评论 / 作者回复（带 parentId 的回复仅资料上传者可发） */
export function postMaterialComment(
  id: number,
  payload: MaterialCommentPayload,
): Promise<IdResult> {
  return post<IdResult>(`/materials/${id}/comments`, payload);
}

/* ---------------- 直链（不经 axios） ---------------- */

/** 预览：iframe / img 直接用（未上架或无文件时后端返回 403/404 JSON） */
export function previewUrl(id: number): string {
  return `/api/materials/${id}/preview`;
}

/** 下载：同源 <a> 直连，浏览器带 Cookie */
export function downloadUrl(id: number): string {
  return `/api/materials/${id}/download`;
}

/** 我的上传（作者视角，含已下架） */
export function fetchMyMaterials(
  status: 0 | 1 | undefined,
  page = 1,
  size = 20,
): Promise<PageResult<MaterialVO>> {
  return get<PageResult<MaterialVO>>("/me/materials", { status, page, size });
}
