# 传薪（ChuanXin）Bug 记录表与修复说明

> 记录开发与测试过程中发现的真实缺陷、根因与修复方式。编号 B01 起，按发现顺序排列。
> 「严重程度」：S1 阻断核心流程 / S2 功能错误 / S3 体验或健壮性问题。

## 一、Bug 记录表

| 编号 | 严重程度 | 发现阶段 | 现象 | 根因 | 状态 |
|------|---------|---------|------|------|------|
| B01 | S2 | 后端联调 | 连续 5 次错误密码后，第 6 次仍返回 401 而非 429，账号锁定机制不生效 | ① `DbUserDetailsService` 未调用 `LoginAttemptService.isLocked()`；② `LoginFailureHandler` 只判空 `LockedException`，而异常被 `BadCredentialsException` 包装后未识别 | ✅ 已修复 |
| B02 | S2 | 前后端联调 | 登录页登录成功但拿不到会话，后续请求全部 401 | 前端 mock 时期登录走 `POST /api/login`，真实后端 Spring Security 表单登录固定在根路径 `POST /login`；且请求需 `Accept: application/json` 才返回 JSON 而非 302 重定向 | ✅ 已修复 |
| B03 | S3 | 前后端联调 | `GET /login` 被 Vite 代理吞掉，浏览器看到代理错误而非登录页 | Vite `/login` 代理未区分方法，GET（SPA 路由）也被转发到 8080 | ✅ 已修复 |
| B04 | S2 | 测试 | 冒烟脚本跑到一半大量 401，误报登录态丢失 | 验证码/注册类接口按 IP 限流（1 小时 5/10 次），脚本反复注册触发限流 | ✅ 已定位（非缺陷）：冒烟脚本限速 + 重启后端清零 |
| B05 | S3 | 测试 | 未登录访问受保护接口时 console 出现 401 报错，误判为前端异常 | 前端启动时探测 `GET /api/me` 判断登录态，未登录返回 401 属正常业务语义 | ✅ 已定位（预期行为） |
| B06 | S3 | 测试 | T18 超大文件（>200MB）上传与 T48 下载路径穿越两项用例未实测 | T18 需构造 200MB 文件；T48 的 `fileUrl` 无法经接口写入，只能改库或单测验证 | ⚠️ 待补测（后端已有校验代码：`file.getSize() > maxFileSize` 返回 4005；`LocalFileStorageService.resolve()` 校验 canonical path） |

## 二、修复说明

### B01 登录锁定不生效

**现象**：同一用户名连续输错 5 次密码，第 6 次登录预期返回 `429 {"code":429,"message":"账号已锁定，899 秒后再试"}`，实际仍返回 `401`。

**根因**：
1. `DbUserDetailsService` 加载用户时未查询锁定状态，Spring Security 在认证链早期拿不到「已锁定」信号；
2. 锁定抛出的 `LockedException` 在过滤器链中被包装进认证异常，`LoginFailureHandler.onAuthenticationFailure` 只显式匹配了裸 `LockedException`，解包后才返回 429。

**修复**：
- `DbUserDetailsService` 注入 `LoginAttemptService`，`loadUserByUsername` 中调用 `isLocked(username)`，命中则抛 `LockedException`；
- `LoginFailureHandler` 对 `AuthenticationException` 逐层解包（`getMostSpecificCause`），命中锁定异常时返回 429 与剩余秒数。

**验证**：冒烟脚本 T07 —— 前 5 次 HTTP 401，第 6 次 HTTP 429 且携带剩余锁定秒数，复测通过。

### B02 登录请求打到错误路径

**现象**：真实后端模式下登录返回 302 → 浏览器拿到的是 HTML，会话 Cookie 未建立。

**根因**：mock 插件时期前端统一走 `/api/*` 前缀；Spring Security 表单登录处理器固定监听根路径 `POST /login`，且默认成功后 302 跳转而非 JSON 响应。

**修复**：
- `src/api/http.ts` 新增 `postLogin`：以空 `baseURL` 直发 `POST /login`，`Content-Type: application/x-www-form-urlencoded` + `Accept: application/json`（后端据此返回 JSON）；
- `src/api/auth.ts` 的 `login()` 改用 `postLogin`；
- `vite.config.ts` 为 `/login` 增加代理，`bypass` 中仅放行 POST，GET 留给 SPA 路由（同时解决 B03）。

**验证**：Playwright 实测——请求打到 `POST /login`、获得 `JSESSIONID`、`GET /api/me` 返回 admin 用户、页面跳转成功。

### B03 GET /login 被 Vite 代理吞掉

**现象**：直接访问 `http://127.0.0.1:5173/login` 得到 500/代理错误。

**根因**：`/login` 代理对所有方法生效，把 SPA 的登录页路由请求也转发给了后端。

**修复**：代理 `bypass(req)` 判断 `req.method !== 'POST'` 时返回 `req.url`（交给 SPA），POST 才走代理。

**验证**：GET /login 返回登录页 HTML，POST /login 正确转发至 8080。

### B04 冒烟脚本触发限流（定位为非缺陷）

**现象**：脚本中途注册/验证码接口返回 429。

**结论**：限流（注册 5 次/时、验证码 10 次/时，按 IP 内存计数）按设计工作。冒烟脚本调整节奏，测试后重启后端清零。文档已注明「重启清零」属有意接受的简化。

## 三、遗留事项

- T18 / T48 两个用例待补测（见测试用例表），均为防御性校验，不影响演示。
