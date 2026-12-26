import { get, post, postLogin } from "./http";
import type {
  EmailCodePayload,
  EmailCodeResult,
  RegisterPayload,
  ResetPasswordPayload,
  UserVO,
} from "@/types/api";

/* ============================================================
   认证域（接口契约 §2）
   ============================================================ */

/** 当前登录用户；匿名返回 null（不触发跳登录） */
export async function fetchMe(): Promise<UserVO | null> {
  try {
    return await get<UserVO>("/me");
  } catch (err) {
    if (
      err &&
      typeof err === "object" &&
      "code" in err &&
      (err as { code: number }).code === 401
    ) {
      return null;
    }
    throw err;
  }
}

/**
 * 登录：POST /login（表单，必须带 Accept: application/json）
 * 成功只返回 {"code":0,"message":"登录成功"}，用户信息需再调 fetchMe()
 */
export function login(username: string, password: string): Promise<void> {
  return postLogin<never>({ username, password }).then(() => undefined);
}

/** 退出登录：POST /api/auth/logout */
export function logout(): Promise<void> {
  return post<never>("/auth/logout").then(() => undefined);
}

/** 发送邮箱验证码：scene = register | reset；开发模式返回 data.devCode */
export function sendEmailCode(
  payload: EmailCodePayload,
): Promise<EmailCodeResult> {
  return post<EmailCodeResult>("/auth/email-code", payload);
}

/** 注册 */
export function register(payload: RegisterPayload): Promise<void> {
  return post<never>("/auth/register", payload).then(() => undefined);
}

/** 重置密码 */
export function resetPassword(payload: ResetPasswordPayload): Promise<void> {
  return post<never>("/auth/reset-password", payload).then(() => undefined);
}
