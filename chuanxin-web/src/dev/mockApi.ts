/* ============================================================
   开发期 Mock API（仅 vite dev + CX_MOCK=1 生效，默认关闭接真实后端）
   后端未启动时，让前端呈现真实密度与全部状态。
   用 CX_MOCK=1 npm run dev 开启；不设或 CX_MOCK=0 走真实代理。
   ============================================================ */
import type { Plugin, ViteDevServer } from "vite";
import type { IncomingMessage, ServerResponse } from "node:http";
import {
  ADMIN_STATS,
  COMMENTS,
  COURSES,
  MATERIALS,
  ME,
  PENDING,
  POSTS,
  POST_COMMENTS,
} from "./fixtures";
import type { MaterialType, PageResult } from "../types/api";

const ok = (data: unknown) => ({
  code: 0,
  message: "success",
  data,
  timestamp: Date.now(),
});
const fail = (code: number, message: string) => ({
  code,
  message,
  timestamp: Date.now(),
});

function send(res: ServerResponse, body: unknown, status = 200): void {
  res.statusCode = status;
  res.setHeader("Content-Type", "application/json; charset=utf-8");
  res.end(JSON.stringify(body));
}

/** 极简单页 PDF（ASCII 文本，避免字体编码问题） */
function miniPdf(title: string): Buffer {
  const lines = [
    "BT /F1 20 Tf 64 760 Td (Chuanxin material preview) Tj ET",
    "BT /F1 11 Tf 64 736 Td (" +
      title.replace(/[()\\]/g, " ").slice(0, 70) +
      ") Tj ET",
    "0.85 0.85 0.85 RG 1 w 64 720 m 531 720 l S",
    "BT /F1 11 Tf 64 700 Td (This page is a development placeholder.) Tj ET",
  ].join("\n");
  const objs = [
    "<</Type/Catalog/Pages 2 0 R>>",
    "<</Type/Pages/Kids[3 0 R]/Count 1>>",
    "<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]/Resources<</Font<</F1 5 0 R>>>>/Contents 4 0 R>>",
    `<</Length ${lines.length}>>\nstream\n${lines}\nendstream`,
    "<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>",
  ];
  let out = "%PDF-1.4\n";
  const offsets: number[] = [];
  objs.forEach((o, i) => {
    offsets.push(Buffer.byteLength(out, "latin1"));
    out += `${i + 1} 0 obj\n${o}\nendobj\n`;
  });
  const xref = Buffer.byteLength(out, "latin1");
  out += `xref\n0 ${objs.length + 1}\n0000000000 65535 f \n`;
  out += offsets
    .map((o) => `${String(o).padStart(10, "0")} 00000 n \n`)
    .join("");
  out += `trailer\n<</Size ${objs.length + 1}/Root 1 0 R>>\nstartxref\n${xref}\n%%EOF\n`;
  return Buffer.from(out, "latin1");
}

function serveUpload(res: ServerResponse, name: string): void {
  const ext = (name.split(".").pop() || "").toLowerCase();
  if (ext === "pdf") {
    res.statusCode = 200;
    res.setHeader("Content-Type", "application/pdf");
    res.setHeader(
      "Content-Disposition",
      `inline; filename="${encodeURIComponent(name)}"`,
    );
    res.end(miniPdf(name));
    return;
  }
  if (["png", "jpg", "jpeg", "webp", "gif"].includes(ext)) {
    res.statusCode = 200;
    res.setHeader("Content-Type", "image/svg+xml; charset=utf-8");
    res.end(
      `<svg xmlns="http://www.w3.org/2000/svg" width="800" height="1040"><rect width="800" height="1040" fill="#F5F5F7"/><rect x="48" y="48" width="704" height="944" fill="#fff" stroke="#D2D2D7"/><text x="400" y="520" font-family="sans-serif" font-size="28" fill="#1D1D1F" text-anchor="middle">${name.replace(/[<>&]/g, "")}</text></svg>`,
    );
    return;
  }
  res.statusCode = 200;
  res.setHeader("Content-Type", "text/plain; charset=utf-8");
  res.end(
    `${name}\n\n开发期占位内容：该格式不支持在线预览，前端会走下载兜底。\n`,
  );
}

function paginate<T>(all: T[], page: number, size: number): PageResult<T> {
  const p = Math.max(1, page || 1);
  const s = Math.min(50, Math.max(1, size || 10));
  return {
    list: all.slice((p - 1) * s, p * s),
    total: all.length,
    page: p,
    size: s,
  };
}

function filterMaterials(q: URLSearchParams) {
  // 接口契约用 keyword；兼容旧调试参数 q
  const kw = (q.get("keyword") || q.get("q") || "").trim().toLowerCase();
  const type = Number(q.get("type") || 0) as MaterialType | 0;
  const course = Number(q.get("courseId") || q.get("course") || 0);
  const sort = q.get("sort") || "new";
  let list = [...MATERIALS];
  if (kw) {
    list = list.filter(
      (m) =>
        m.title.toLowerCase().includes(kw) ||
        (m.courseName || "").toLowerCase().includes(kw) ||
        (m.description || "").toLowerCase().includes(kw) ||
        (m.uploaderName || "").toLowerCase().includes(kw),
    );
  }
  if (type) list = list.filter((m) => m.type === type);
  if (course) list = list.filter((m) => m.courseId === course);
  if (sort === "download" || sort === "hot")
    list.sort((a, b) => b.downloadCount - a.downloadCount);
  else if (sort === "thanks")
    list.sort((a, b) => b.thanksCount - a.thanksCount);
  else list.sort((a, b) => +new Date(b.createdAt) - +new Date(a.createdAt));
  return list;
}

async function handle(
  req: IncomingMessage,
  res: ServerResponse,
  next: () => void,
): Promise<void> {
  const url = new URL(req.url || "/", "http://dev.local");
  const path = url.pathname;
  const q = url.searchParams;
  const method = (req.method || "GET").toUpperCase();
  const login = (req.headers.cookie || "").includes("CX_SESSION=");
  // 契约 §2.1 的登录是根路径 POST /login；/api/* 为其余接口
  const isApi =
    path.startsWith("/api/") || (method === "POST" && path === "/login");
  if (!isApi) return next();

  const id = (prefix: string) =>
    Number(path.slice(prefix.length).replace(/^\//, "").split("/")[0]);
  const num = (k: string, d: number) => Number(q.get(k) || d);

  /* ---------- 会话 ---------- */
  if (method === "POST" && (path === "/login" || path === "/api/login")) {
    res.statusCode = 200;
    res.setHeader("Set-Cookie", [
      "CX_SESSION=1; Path=/",
      "XSRF-TOKEN=mock-csrf; Path=/",
    ]);
    return void send(res, ok(null));
  }
  if (method === "POST" && path === "/api/auth/logout") {
    res.statusCode = 200;
    res.setHeader("Set-Cookie", "CX_SESSION=; Path=/; Max-Age=0");
    return void send(res, ok(null));
  }
  if (path === "/api/me") {
    if (!login) return void send(res, fail(401, "请先登录"), 401);
    return void send(res, ok(ME));
  }
  if (path === "/api/me/profile") {
    if (!login) return void send(res, fail(401, "请先登录"), 401);
    return void send(res, ok({ ...ME, createdAt: "2023-09-01T08:00:00.000Z" }));
  }
  if (path === "/api/me/materials") {
    const status = q.get("status");
    let mine = MATERIALS.filter((m) => m.uploaderId === ME.id);
    if (status === "0" || status === "1")
      mine = mine.filter((m) => String(m.status) === status);
    return void send(res, ok(paginate(mine, num("page", 1), num("size", 10))));
  }

  /* ---------- 资料 ---------- */
  if (path === "/api/materials" && method === "GET") {
    return void send(
      res,
      ok(paginate(filterMaterials(q), num("page", 1), num("size", 10))),
    );
  }
  if (path.startsWith("/api/materials/")) {
    const mid = id("/api/materials");
    const m = MATERIALS.find((x) => x.id === mid);
    if (path.endsWith("/comments")) {
      return void send(res, ok(COMMENTS.filter((c) => c.materialId === mid)));
    }
    if (path.endsWith("/download")) {
      if (m) m.downloadCount += 1;
      return void send(
        res,
        ok({ url: `/uploads/${m?.fileName || "file.pdf"}` }),
      );
    }
    if (path.endsWith("/thanks")) {
      if (m) m.thanksCount += 1;
      return void send(res, ok({ thanksCount: m?.thanksCount ?? 0 }));
    }
    if (path.endsWith("/offline") || path.endsWith("/online")) {
      return void send(res, ok(null));
    }
    if (m) return void send(res, ok(m));
    return void send(res, fail(404, "资料不存在"), 404);
  }
  if (method === "POST" && path === "/api/materials") {
    return void send(res, ok({ id: 9001 }));
  }

  /* ---------- 课程 / 讨论 ---------- */
  if (path === "/api/courses") return void send(res, ok(COURSES));
  if (path === "/api/discussions" && method === "GET") {
    return void send(res, ok(paginate(POSTS, num("page", 1), num("size", 10))));
  }
  if (path.startsWith("/api/discussions/")) {
    const pid = id("/api/discussions");
    const p = POSTS.find((x) => x.id === pid);
    if (path.endsWith("/comments"))
      return void send(res, ok(POST_COMMENTS[pid] ?? []));
    if (p) return void send(res, ok(p));
    return void send(res, fail(404, "帖子不存在"), 404);
  }

  /* ---------- 管理端 ---------- */
  if (path === "/api/admin/stats") return void send(res, ok(ADMIN_STATS));
  if (path === "/api/admin/materials") {
    return void send(
      res,
      ok(paginate(PENDING, num("page", 1), num("size", 10))),
    );
  }

  /* ---------- 其余写操作：一律成功 ---------- */
  if (method !== "GET") return void send(res, ok(null));
  return void send(res, fail(404, `mock 未覆盖：${path}`), 404);
}

export function mockApi(): Plugin {
  return {
    name: "chuanxin-mock-api",
    apply: "serve",
    configureServer(server: ViteDevServer) {
      // /uploads：预览与下载的占位资源
      server.middlewares.use((req, res, next) => {
        if ((req.url || "").startsWith("/uploads/")) {
          serveUpload(
            res,
            decodeURIComponent((req.url || "").split("/").pop() || "file"),
          );
          return;
        }
        next();
      });
      // /api：必须在 proxy 之前拦下
      server.middlewares.use((req, res, next) => {
        handle(req, res, next).catch((e: Error) =>
          send(res, fail(500, e.message), 500),
        );
      });
    },
  };
}
