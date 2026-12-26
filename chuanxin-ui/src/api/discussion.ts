import { getData, postData } from './http'
import type { DiscussionVO, PageResult, ReplyVO } from '../types'

/** 讨论列表 */
export const fetchDiscussions = (params: { page?: number; size?: number; keyword?: string } = {}) =>
  getData<PageResult<DiscussionVO>>('/discussions', params)

/** 讨论详情 */
export const fetchDiscussion = (id: number | string) =>
  getData<DiscussionVO>(`/discussions/${id}`)

/** 某条讨论的回复 */
export const fetchReplies = (id: number | string) =>
  getData<ReplyVO[]>(`/discussions/${id}/replies`)

/** 发新讨论 */
export const createDiscussion = (payload: { title: string; content: string; courseId?: number | null; tags?: string[] }) =>
  postData<DiscussionVO>('/discussions', payload)

/** 回复讨论 */
export const createReply = (id: number | string, content: string) =>
  postData<ReplyVO>(`/discussions/${id}/replies`, { content })
