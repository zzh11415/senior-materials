import { del, get, post, put } from "./http";
import type {
  AdminMaterialQuery,
  AdminStatsVO,
  AuditPayload,
  CoursePayload,
  IdResult,
  MaterialStatus,
  PageResult,
  MaterialVO,
} from "@/types/api";

/* ============================================================
   管理端（接口契约 §7，全部需 ROLE_ADMIN）
   ============================================================ */

/** 统计看板 */
export function fetchAdminStats(): Promise<AdminStatsVO> {
  return get<AdminStatsVO>("/admin/stats");
}

/** 管理端资料列表（含已下架与 offlineReason） */
export function fetchAdminMaterials(
  query: AdminMaterialQuery = {},
): Promise<PageResult<MaterialVO>> {
  return get<PageResult<MaterialVO>>("/admin/materials", { ...query });
}

/** 审核：status=0 恢复上架 / status=1 下架（reason 必填 1–255） */
export function auditMaterial(
  id: number,
  payload: AuditPayload,
): Promise<void> {
  return put<never>(`/admin/materials/${id}/audit`, payload).then(
    () => undefined,
  );
}

/** 新增课程 */
export function createCourse(payload: CoursePayload): Promise<IdResult> {
  return post<IdResult>("/admin/courses", payload);
}

/** 修改课程 */
export function updateCourse(
  id: number,
  payload: CoursePayload,
): Promise<void> {
  return put<never>(`/admin/courses/${id}`, payload).then(() => undefined);
}

/** 删除课程（课程下有资料 → 409/4045） */
export function deleteCourse(id: number): Promise<void> {
  return del<never>(`/admin/courses/${id}`).then(() => undefined);
}

/** 便于列表筛选的下架状态值 */
export const OFFLINE: MaterialStatus = 1;
export const ONLINE: MaterialStatus = 0;
