import { get, postMultipart, put } from "./http";
import type { AvatarResult, ProfileVO } from "@/types/api";

/* ============================================================
   个人中心（接口契约 §4）
   ============================================================ */

/** 个人资料 GET /api/me/profile */
export function fetchProfile(): Promise<ProfileVO> {
  return get<ProfileVO>("/me/profile");
}

/** 修改邮箱 PUT /api/me/profile */
export function updateProfile(email: string): Promise<void> {
  return put<never>("/me/profile", { email }).then(() => undefined);
}

/** 上传头像 POST /api/me/avatar（multipart 字段名 file，≤10MB，jpg/jpeg/png/gif/webp/bmp） */
export function uploadAvatar(file: File): Promise<AvatarResult> {
  const form = new FormData();
  form.append("file", file);
  return postMultipart<AvatarResult>("/me/avatar", form);
}

/** 修改密码 PUT /api/me/password */
export function changePassword(
  oldPassword: string,
  newPassword: string,
): Promise<void> {
  return put<never>("/me/password", { oldPassword, newPassword }).then(
    () => undefined,
  );
}
