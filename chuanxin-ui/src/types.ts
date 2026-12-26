// ===== 后端统一响应格式 {code, message, data} =====
export interface Result<T> {
  code: number
  message: string
  data: T | null
  timestamp?: number
}

// ===== 分页 =====
export interface PageResult<T> {
  list: T[]
  page: number
  size: number
  total: number
  pages: number
}

// ===== 当前用户 =====
export interface UserVO {
  id: number
  username: string
  nickname?: string | null
  role: string
  avatar?: string | null
  email?: string | null
  bio?: string | null
  createdAt?: string | null
}

// ===== 课程 =====
export interface CourseVO {
  id: number
  name: string
  code?: string | null
  teacher?: string | null
  materialCount?: number
}

// ===== 资料 =====
export type MaterialStatus = 'PENDING' | 'APPROVED' | 'REJECTED'
export type MaterialType = 'NOTE' | 'EXAM' | 'PROJECT' | 'OTHER'

export interface MaterialVO {
  id: number
  title: string
  description: string | null
  courseId: number | null
  courseName: string | null
  type: MaterialType | string
  fileUrl?: string | null
  fileName?: string | null
  fileSize?: number | null
  uploaderName: string
  uploaderId?: number
  downloadCount: number
  status: MaterialStatus
  createdAt: string
  tags?: string[]
}

export interface MaterialQuery {
  page?: number
  size?: number
  keyword?: string
  courseId?: number | null
  type?: string | null
  sort?: 'latest' | 'hot'
}

export interface MaterialForm {
  title: string
  description: string
  courseId: number | null
  type: string
  tags: string[]
}

// ===== 讨论 =====
export interface DiscussionVO {
  id: number
  title: string
  content?: string
  authorName: string
  courseName?: string | null
  replyCount: number
  createdAt: string
  tags?: string[]
}

export interface ReplyVO {
  id: number
  discussionId: number
  authorName: string
  content: string
  createdAt: string
}

// ===== 表单 =====
export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  email?: string
}

export interface ProfileForm {
  nickname: string
  email: string
  bio: string
}

// ===== 管理端统计 =====
export interface DashboardStats {
  materials: number
  pending: number
  discussions: number
  users: number
}
