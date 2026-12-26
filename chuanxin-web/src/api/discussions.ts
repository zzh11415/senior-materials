import { del, get, post } from "./http";
import type {
  DiscussionQuery,
  IdResult,
  PageResult,
  PostCommentPayload,
  PostCreatePayload,
  PostDetailVO,
  PostVO,
} from "@/types/api";

/* ============================================================
   讨论区（接口契约 §6）
   游客可读；登录可发帖/跟帖；作者或管理员可删帖（软删除）
   ============================================================ */

export function fetchDiscussions(
  query: DiscussionQuery = {},
): Promise<PageResult<PostVO>> {
  return get<PageResult<PostVO>>("/discussions", { ...query });
}

export function fetchDiscussion(id: number): Promise<PostDetailVO> {
  return get<PostDetailVO>(`/discussions/${id}`);
}

export function createDiscussion(
  payload: PostCreatePayload,
): Promise<IdResult> {
  return post<IdResult>("/discussions", payload);
}

export function commentDiscussion(
  id: number,
  payload: PostCommentPayload,
): Promise<IdResult> {
  return post<IdResult>(`/discussions/${id}/comments`, payload);
}

export function deleteDiscussion(id: number): Promise<void> {
  return del<never>(`/discussions/${id}`).then(() => undefined);
}
