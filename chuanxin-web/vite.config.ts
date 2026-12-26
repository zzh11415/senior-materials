import { defineConfig, loadEnv } from "vite";
import vue from "@vitejs/plugin-vue";
import { mockApi } from "./src/dev/mockApi";

/**
 * 传薪前端构建配置
 * 参考 docs/前端风格规范.md §10
 * - 端口 5173（后端 CORS 已放行 5173 / 5174，携带凭证）
 * - 代理 /api、/uploads、POST /login → 后端（默认 http://localhost:8080，可用 VITE_API_TARGET 覆盖）
 * - 默认接真实后端；离线演示可设 CX_MOCK=1 启用 src/dev/mockApi.ts
 * - 生产由 Nginx 同源反代，前端不再依赖代理
 */
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, ".", "");
  const target = env.VITE_API_TARGET || "http://localhost:8080";
  const useMock = env.CX_MOCK === "1";

  return {
    plugins: [vue(), ...(useMock ? [mockApi()] : [])],
    resolve: {
      // '@' → src（Vite 中以根目录为基准）
      alias: { "@": "/src" },
    },
    server: {
      port: 5173,
      strictPort: false,
      proxy: {
        "/api": { target, changeOrigin: true },
        "/uploads": { target, changeOrigin: true },
        // 契约 §2.1：登录是根路径 POST /login；GET /login 仍是前端路由，交给 SPA
        "/login": {
          target,
          changeOrigin: true,
          bypass(req) {
            if (req.method !== "POST") return req.url || "/";
          },
        },
      },
    },
    build: {
      outDir: "dist",
      assetsInlineLimit: 1024,
      cssCodeSplit: true,
      reportCompressedSize: false,
    },
  };
});
