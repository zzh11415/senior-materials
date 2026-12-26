import axios, { AxiosError, type AxiosRequestConfig } from "axios";
import type { Result } from "@/types/api";

/* ============================================================
   传薪 · HTTP 客户端
   依据 docs/接口契约.md §1.5 / §9：
   - baseURL '/api'，开发环境由 Vite 代理到后端
   - withCredentials：携带 JSESSIONID
   - CSRF：非 GET 请求自动带 X-XSRF-TOKEN（每次从 document.cookie 现取，
           登录/退出都会换发新 token，绝不缓存）
   - 成功判定：只看 Result.code === 0（不看 HTTP 200）
   - 401：交由 setUnauthorizedHandler 注入的回调处理（清态 + 跳登录）
   ============================================================ */

/** 业务/网络错误：message 一律为后端中文文案，前端直接展示 */
export class ApiError extends Error {
  constructor(
    message: string,
    readonly code: number,
    readonly httpStatus?: number,
  ) {
    super(message);
    this.name = "ApiError";
  }
}

type UnauthorizedHandler = (from: string) => void;
let onUnauthorized: UnauthorizedHandler | null = null;

/** 由 main.ts 注入，避免 http → router 的循环依赖 */
export function setUnauthorizedHandler(fn: UnauthorizedHandler): void {
  onUnauthorized = fn;
}

/** 每次现取 Cookie 中的 CSRF token */
export function getCsrfToken(): string {
  const prefix = "XSRF-TOKEN=";
  const raw = document.cookie ? document.cookie.split("; ") : [];
  for (const item of raw) {
    if (item.startsWith(prefix)) {
      return decodeURIComponent(item.slice(prefix.length));
    }
  }
  return "";
}

const http = axios.create({
  baseURL: "/api",
  timeout: 20000,
  withCredentials: true,
});

http.interceptors.request.use((config) => {
  const method = (config.method || "get").toLowerCase();
  if (method !== "get" && method !== "head" && method !== "options") {
    const token = getCsrfToken();
    if (token) config.headers.set("X-XSRF-TOKEN", token);
  }
  return config;
});

/** 统一解包：成功返回 Result.data（可能为 undefined），失败抛 ApiError */
async function call<T>(config: AxiosRequestConfig): Promise<T> {
  try {
    const resp = await http.request<Result<T>>(config);
    const body = resp.data;
    if (body && typeof body.code === "number") {
      if (body.code === 0) return body.data as T;
      throw new ApiError(body.message || "请求失败", body.code, resp.status);
    }
    // 非 Result 外壳（例如静态资源/二进制）——SAFETY: 该分支只在响应体不带 code 字段时进入，
    // 调用方对这些端点本就按原始类型处理（当前工程内无此类调用）。
    return body as unknown as T;
  } catch (err) {
    if (err instanceof ApiError) throw err;
    const e = err as AxiosError<Result<unknown>>;
    const status = e.response?.status;
    const body = e.response?.data;
    const message = body?.message || e.message || "网络异常";

    if (status === 401) {
      onUnauthorized?.(currentPath());
      throw new ApiError(message || "请先登录", body?.code ?? 401, status);
    }
    if (status === 403) {
      throw new ApiError(
        message || "没有权限执行该操作",
        body?.code ?? 403,
        status,
      );
    }
    if (status === 429) {
      throw new ApiError(
        message || "请求过于频繁，请稍后再试",
        body?.code ?? 429,
        status,
      );
    }
    if (status === 413) {
      throw new ApiError(
        message || "文件超过大小限制",
        body?.code ?? 413,
        status,
      );
    }
    if (status && status >= 500) {
      throw new ApiError(
        "服务器开小差了，请稍后再试",
        body?.code ?? status,
        status,
      );
    }
    if (!e.response) {
      throw new ApiError("网络连接失败，请检查后端是否已启动", -1, undefined);
    }
    throw new ApiError(message, body?.code ?? -1, status);
  }
}

function currentPath(): string {
  return window.location.pathname + window.location.search;
}

/* ---------------- 便捷方法 ---------------- */

export function get<T>(
  url: string,
  params?: Record<string, unknown>,
): Promise<T> {
  return call<T>({ method: "get", url, params });
}

export function post<T>(
  url: string,
  data?: unknown,
  config?: AxiosRequestConfig,
): Promise<T> {
  return call<T>({ method: "post", url, data, ...config });
}

export function put<T>(url: string, data?: unknown): Promise<T> {
  return call<T>({ method: "put", url, data });
}

export function del<T>(
  url: string,
  params?: Record<string, unknown>,
): Promise<T> {
  return call<T>({ method: "delete", url, params });
}

/** 登录（契约 §2.1：POST /login 在根路径，不在 /api 前缀下；表单编码 + Accept: application/json） */
export function postLogin<T>(fields: Record<string, string>): Promise<T> {
  const body = new URLSearchParams(fields);
  return call<T>({
    method: "post",
    url: "/login",
    baseURL: "",
    data: body,
    headers: {
      "Content-Type": "application/x-www-form-urlencoded",
      Accept: "application/json",
    },
  });
}

/** multipart 上传：不手动设置 Content-Type，交给浏览器带 boundary */
export function postMultipart<T>(
  url: string,
  form: FormData,
  onProgress?: (pct: number) => void,
): Promise<T> {
  return call<T>({
    method: "post",
    url,
    data: form,
    timeout: 0,
    // 真实上传进度（XHR upload 事件），没有 total 时按 0 处理，UI 会退回不确定态
    onUploadProgress: onProgress
      ? (e) => {
          const total = e.total ?? 0;
          onProgress(
            total > 0 ? Math.min(100, Math.round((e.loaded / total) * 100)) : 0,
          );
        }
      : undefined,
  });
}

export default http;
