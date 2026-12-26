/* ============================================================
   传薪 · 接口数据结构
   唯一依据：docs/接口契约.md §8（直接复制，不得私自增删字段）
   ============================================================ */

/** 后端统一响应外壳 */
export interface Result<T> {
  code: number;
  message: string;
  data?: T;
  timestamp?: number;
  success?: boolean;
}

/** 分页结果（page 从 1 开始，size 1–50） */
export interface PageResult<T> {
  list: T[];
  total: number;
  page: number;
  size: number;
}

export type Role = "ROLE_USER" | "ROLE_ADMIN";
/** 1 笔记 / 2 真题 / 3 课件 / 4 经验 / 5 其他 */
export type MaterialType = 1 | 2 | 3 | 4 | 5;
/** 0 上架 / 1 已下架 */
export type MaterialStatus = 0 | 1;

/* ---------------- §8.2 VO ---------------- */

export interface UserVO {
  id: number;
  username: string;
  role: Role;
  avatar: string | null;
  email: string | null;
}

export interface ProfileVO {
  id: number;
  username: string;
  email: string | null;
  avatar: string | null;
  role: Role;
  createdAt: string;
}

export interface CourseVO {
  id: number;
  semester: string;
  courseName: string;
}

export interface MaterialVO {
  id: number;
  title: string;
  courseId: number;
  courseName: string | null;
  type: MaterialType;
  typeName: string;
  major: string | null;
  grade: string | null;
  description: string | null;
  fileName: string;
  extendName: string;
  fileSize: number;
  uploaderId: number;
  uploaderName: string | null;
  downloadCount: number;
  thanksCount: number;
  status: MaterialStatus;
  offlineReason: string | null;
  createdAt: string;
}

export interface CommentVO {
  id: number;
  materialId: number;
  userId: number;
  username: string;
  content: string;
  parentId: number | null;
  /** 仅 parentId != null 时有值：被回复的一级评论作者 */
  replyToUsername: string | null;
  createdAt: string;
}

export interface PostVO {
  id: number;
  title: string;
  content: string;
  userId: number;
  username: string;
  commentCount: number;
  createdAt: string;
}

export interface PostCommentVO {
  id: number;
  postId: number;
  userId: number;
  username: string;
  content: string;
  parentId: number | null;
  createdAt: string;
}

export interface PostDetailVO extends PostVO {
  comments: PostCommentVO[];
}

export interface AdminStatsVO {
  userCount: number;
  materialCount: number;
  downloadTotal: number;
  thanksTotal: number;
  courseTop3: Array<{ courseId: number; courseName: string; count: number }>;
  typeDistribution: Array<{ type: number; typeName: string; count: number }>;
}

/* ---------------- 请求参数 ---------------- */

export interface MaterialQuery {
  courseId?: number;
  type?: MaterialType;
  keyword?: string;
  page?: number;
  size?: number;
}

export interface CommentQuery {
  page?: number;
  size?: number;
}

export interface DiscussionQuery {
  keyword?: string;
  page?: number;
  size?: number;
}

export interface AdminMaterialQuery {
  keyword?: string;
  status?: MaterialStatus;
  page?: number;
  size?: number;
}

/** 上传资料（multipart：file + 以下字段） */
export interface MaterialUploadPayload {
  file: File;
  title: string;
  courseId: number;
  type?: MaterialType;
  major?: string;
  grade?: string;
  description?: string;
}

/** 作者修改资料（JSON 局部更新：null/不传 = 不改） */
export interface MaterialUpdatePayload {
  title?: string;
  courseId?: number;
  type?: MaterialType;
  major?: string;
  grade?: string;
  description?: string;
}

export interface RegisterPayload {
  username: string;
  password: string;
  email: string;
  emailCode: string;
}

export interface ResetPasswordPayload {
  email: string;
  code: string;
  newPassword: string;
}

export interface EmailCodePayload {
  email: string;
  scene: "register" | "reset";
}

export interface PostCreatePayload {
  title: string;
  content: string;
}

export interface PostCommentPayload {
  content: string;
  parentId?: number | null;
}

export interface MaterialCommentPayload {
  content: string;
  parentId?: number | null;
}

export interface AuditPayload {
  status: MaterialStatus;
  reason?: string;
}

export interface CoursePayload {
  semester: string;
  courseName: string;
}

/* ---------------- 响应附体 ---------------- */

/** 发送验证码返回（devCode 仅开发模式有值） */
export interface EmailCodeResult {
  devCode: string | null;
}

export interface ThanksResult {
  thanksCount: number;
}

export interface AvatarResult {
  avatar: string;
}

export interface IdResult {
  id: number;
}
