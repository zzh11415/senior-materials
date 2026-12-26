# 传薪 · chuanxin-ui

传薪平台的学长学姐资料库前端骨架，技术栈：

- Vue 3 + TypeScript
- Vite
- Tailwind CSS v4（只使用布局原子，颜色走 `src/style.css` 的设计变量）
- Pinia
- Vue Router 4
- Axios
- lucide-vue-next（图标，禁止 emoji 当图标）

## 启动

```bash
npm install
npm run dev     # http://localhost:5174
npm run build   # vue-tsc -b && vite build
npm run preview
```

开发环境下 `/api`、`/uploads` 会由 Vite 代理到 `http://localhost:8080`，
可通过 `.env.local` 里的 `API_TARGET=http://localhost:xxxx` 修改。

## 演示账号（假登录）

当前没有接后端，`src/stores/user.ts` 里是占位登录：

- 用户名 `admin` + 任意密码 → 管理员，可进入 `/admin`
- 其他用户名 + 任意密码 → 学生

## 目录

```
src/
├── api/          # axios 封装：http.ts + auth/material/course/discussion/profile/admin
├── components/   # PageHeader 等通用组件
├── composables/  # useTheme（明暗主题）
├── data/         # mock.ts 假数据
├── router/       # 路由表 + requiresAuth / requiresAdmin 守卫
├── stores/       # Pinia user store
├── styles/       # tailwind.css 接入层
├── views/        # 学生端页面
│   └── admin/    # 管理端 AdminLayout + 子页面
├── App.vue
├── main.ts
├── style.css     # 设计变量 + 全局组件样式
└── types.ts
```
