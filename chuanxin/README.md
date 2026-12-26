# 传薪（ChuanXin）学长资料传承库

## 项目简介

传薪是一个面向校园的课程资料传承系统。高年级学生把笔记、真题、课件、经验贴上传到平台，低年级学生可以按课程、类型和关键字检索资料，查看详情并下载，管理员负责资料审核与平台数据查看。

本仓库是系统的后端服务，基于 Spring Boot 3 + Spring Data JPA + Spring Security 6 会话登录 + MySQL 实现，采用前后端分离方式为前端提供 JSON 接口。前端为独立的 Vue 工程（开发服务器默认 5173 端口），通过跨域访问本服务。

## 技术栈

| 分类 | 技术 |
|------|------|
| 语言与运行时 | Java 17 |
| 基础框架 | Spring Boot 3.5.0 |
| 持久层 | Spring Data JPA（Hibernate 6）、JpaSpecificationExecutor |
| 安全 | Spring Security 6（表单登录、会话、Cookie CSRF、BCrypt 密码加密） |
| 数据库 | MySQL 8（mysql-connector-j） |
| 构建工具 | Maven |
| 其他 | Lombok、Bean Validation、Caffeine、Spring Mail、七牛云 Java SDK |

## 目录结构

```
chuanxin/
├─ pom.xml
├─ sql/
│  └─ init.sql                    建库脚本与用户表定义
├─ docs/
│  ├─ 接口契约.md                  前后端对接完整契约（推荐前端以此为准）
│  └─ 测试用例表.md
├─ scripts/
│  └─ api-smoke-test.mjs          接口冒烟测试（真实 HTTP + 会话 + CSRF，约 60 项断言）
└─ src/main/
   ├─ java/com/chuanxin/
   │  ├─ ChuanXinApplication.java 启动类
   │  ├─ common/                 统一响应 Result、错误码 ResultCode、业务异常、全局异常处理
   │  ├─ config/                 安全配置、CORS、静态资源映射、登录处理器、CSRF Cookie 过滤器、数据初始化
   │  ├─ dto/                    请求参数对象（注册、资料修改、审核、评论、讨论、课程、改密、重置密码等）
   │  ├─ entity/                 JPA 实体：users、course、material、download_record、thanks_record、material_comment、post、post_comment
   │  ├─ enums/                  资料类型、资料状态
   │  ├─ repository/             Spring Data JPA 仓库（含聚合统计查询）
   │  ├─ service/                业务服务与文件存储抽象
   │  │  └─ impl/                本地磁盘存储、七牛云存储实现
   │  ├─ util/                   文件校验、内存限流、Web 工具
   │  ├─ vo/                     返回视图对象
   │  └─ web/                    REST 控制器
   └─ resources/
      ├─ application.yml         公共配置
      └─ application-dev.yml     开发环境数据源配置
```

## 环境要求

- JDK 17（开发环境使用 17.0.2）
- Maven 3.6 及以上
- MySQL 8，开发配置使用 3307 端口
- 可选：七牛云账号（对象存储）、SMTP 邮箱（注册邮箱验证码）

## 数据库配置

开发环境配置在 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/chuanxin?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: change-me
```

数据库名 `chuanxin`，端口 `3307`。可先执行 `sql/init.sql` 完成建库，或手动创建同名数据库。表结构由 JPA 在启动时根据实体自动创建或更新（`spring.jpa.hibernate.ddl-auto=update`，可通过 `JPA_DDL_AUTO` 覆盖）。

## 启动方式

在项目根目录执行：

```powershell
mvn spring-boot:run
```

或先打包再运行：

```powershell
mvn clean package -DskipTests
java -jar target/chuanxin-1.0.0.jar
```

默认激活 `dev` 配置，服务端口为 8080（可通过环境变量 `SERVER_PORT` 覆盖）。其他常用环境变量：

| 变量 | 说明 |
|------|------|
| `SPRING_PROFILES_ACTIVE` | 激活的配置，默认 `dev` |
| `SERVER_PORT` | 服务端口，默认 `8080` |
| `ADMIN_INIT_USERNAME` / `ADMIN_INIT_PASSWORD` | 初始管理员账号与密码 |
| `STORAGE_TYPE` | 文件存储方式：`local`（默认）或 `qiniu` |
| `UPLOAD_PATH` | 本地存储根目录，默认 `./data/upload` |
| `CORS_ALLOWED_ORIGINS` | 允许跨域的来源，逗号分隔 |
| `TRUST_PROXY` | 是否位于可信反向代理之后（`true` 才读取 `X-Forwarded-For`，默认 `false`） |
| `SESSION_COOKIE_SECURE` | 会话 Cookie 是否仅 HTTPS，默认 `false` |

## 默认账号

开发环境默认管理员账号：

- 用户名：`admin`
- 密码：`change-me`

该账号在数据库中不存在管理员时由 `DataInitializer` 自动创建，密码来自 `ADMIN_INIT_PASSWORD`（开发环境在 `application-dev.yml` 中默认为 `change-me`）。生产环境必须通过环境变量覆盖。注册接口创建的账号固定为普通学生角色。

## 接口概览

统一响应格式：

```json
{ "code": 0, "message": "ok", "data": {}, "timestamp": 1700000000000, "success": true }
```

`code` 为 0 表示成功；常见错误码：400 参数错误、401 未登录、403 无权限、404 资源不存在、409 冲突、429 请求过于频繁，业务码如 4001 旧密码错误、4002 用户名已存在、4003 邮箱已注册、4004 验证码错误、4005 文件不合法、4006 重复感谢、4007 邮箱未绑定账号、4008 只能删除自己的帖子、4041 资料不存在、4042 帖子不存在、4044 课程不存在、4045 课程下存在资料。

所有写操作（POST/PUT/DELETE）都需要携带 CSRF 头 `X-XSRF-TOKEN`；登录成功和退出成功后响应会重新下发 `XSRF-TOKEN` Cookie。

> 完整的请求/响应字段、错误码、权限矩阵与 TypeScript 类型见 [`docs/接口契约.md`](docs/接口契约.md)。下表仅为速查。

### 认证与用户

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/login` | 表单登录，参数 `username`（用户名或邮箱）、`password`；带 `Accept: application/json` 时返回 JSON，否则 302 跳转；连续失败 5 次锁定 15 分钟 | 公开 |
| POST | `/api/auth/logout` | 退出登录 | 公开 |
| GET | `/api/me` | 当前登录用户信息 | 已登录 |
| POST | `/api/auth/register` | JSON 注册：`username`、`password`、`email`（选填）、`emailCode`（开启邮箱验证时必填） | 公开 |
| POST | `/api/auth/email-code` | 发送邮箱验证码，`{"email":"...","scene":"register\|reset"}`；开发模式返回 `devCode` | 公开 |
| POST | `/api/auth/reset-password` | 邮箱验证码重置密码：`email`、`code`、`newPassword` | 公开 |

### 个人信息

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/me/profile` | 查看个人资料（含头像 URL、邮箱、角色、注册时间） | 已登录 |
| PUT | `/api/me/profile` | 修改邮箱（不传=不改，空串=清空） | 已登录 |
| POST | `/api/me/avatar` | 上传头像，`multipart/form-data` 字段 `file`，图片 ≤10MB | 已登录 |
| PUT | `/api/me/password` | 修改密码：`oldPassword`、`newPassword`（6–20 位） | 已登录 |
| GET | `/api/me/materials` | 我上传的资料分页，参数 `status`（0/1 可选）、`page`、`size` | 已登录 |

### 课程

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/courses` | 课程列表（按 id 升序，不分页） | 公开 |

### 资料

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/materials` | 分页列表（仅上架），参数 `courseId`、`type`、`keyword`、`page`、`size` | 公开 |
| GET | `/api/materials/{id}` | 资料详情（已下架也可查到元数据） | 公开 |
| GET | `/api/materials/{id}/preview` | 在线预览文件流（已下架被拒） | 公开 |
| POST | `/api/materials` | 上传资料，`multipart/form-data`：`file`、`title`、`courseId`、`type`（默认 5）、`major`、`grade`、`description` | 已登录 |
| PUT | `/api/materials/{id}` | 作者修改资料元数据（标题/课程/类型/专业/年级/描述） | 仅上传者 |
| PUT | `/api/materials/{id}/offline` | 作者下架自己的资料 | 仅上传者 |
| PUT | `/api/materials/{id}/online` | 作者重新上架自己的资料 | 仅上传者 |
| GET | `/api/materials/{id}/download` | 下载文件流，并累计下载次数（防刷） | 已登录 |
| POST | `/api/materials/{id}/thanks` | 感谢资料，返回最新 `thanksCount`；重复感谢 409/4006 | 已登录 |
| GET | `/api/materials/{id}/comments` | 资料评论分页（按时间正序，含 `replyToUsername`） | 公开 |
| POST | `/api/materials/{id}/comments` | 发表评论（`content`，可选 `parentId`）；带 `parentId` 仅上传者可回复 | 已登录 |

资料类型编码：1 笔记、2 真题、3 课件、4 经验、5 其他。资料状态：0 上架、1 已下架。

下载计数规则：同一用户对同一资料同一天只计一次，由 `download_record` 表的唯一索引（用户、资料、日期）保证，重复下载仍会返回文件。

### 讨论区

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/discussions` | 帖子分页，参数 `keyword`、`page`、`size` | 公开 |
| GET | `/api/discussions/{id}` | 帖子详情（含全部回复 `comments`） | 公开 |
| POST | `/api/discussions` | 发帖：`title`（≤100）、`content`（≤2000），返回 `{id}` | 已登录 |
| POST | `/api/discussions/{id}/comments` | 跟帖：`content`（≤1000）、可选 `parentId`，返回 `{id}` | 已登录 |
| DELETE | `/api/discussions/{id}` | 删除帖子（软删除） | 作者或管理员 |

### 管理端（`/api/admin/**`，需 `ROLE_ADMIN`）

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | `/api/admin/stats` | 统计看板：用户数、资料数、下载总数、感谢总数、课程 Top3、类型分布（全部数据库聚合） | 管理员 |
| GET | `/api/admin/materials` | 资料管理分页，参数 `keyword`、`status`、`page`、`size`（含已下架） | 管理员 |
| PUT | `/api/admin/materials/{id}/audit` | 审核：`{"status":0\|1,"reason":"..."}`，下架必填原因 | 管理员 |
| POST | `/api/admin/courses` | 新增课程：`semester`、`courseName`，返回 `{id}` | 管理员 |
| PUT | `/api/admin/courses/{id}` | 修改课程 | 管理员 |
| DELETE | `/api/admin/courses/{id}` | 删除课程（有资料时 409/4045） | 管理员 |

## 接口冒烟测试

后端启动后（库中至少有一门课程），在项目根目录执行：

```powershell
node scripts/api-smoke-test.mjs
# 自定义地址：$env:BASE_URL = "http://127.0.0.1:8080"
```

脚本会真实走一遍注册/登录/CSRF、上传/预览/下载防刷、感谢、评论与作者回复、个人信息与头像、作者下架/上架、管理员审核与统计、课程增删、讨论区发帖跟帖删除、权限边界（401/403）等场景，输出 `PASS/FAIL` 与汇总。注意它会在库中留下测试数据，且注册/验证码接口有每 IP 限流（重启后端可清零）。

## 开发说明

### 会话登录与 CSRF

系统使用 Spring Security 表单登录，登录状态保存在 `JSESSIONID` 会话中（默认有效期 7 天），CSRF Token 通过 `XSRF-TOKEN` Cookie 下发。前端调用要点：

1. 先发起任意 GET 请求（如 `/api/courses`），服务端会写入 `XSRF-TOKEN` Cookie。
2. 所有 POST/PUT/DELETE 请求从 Cookie 读取 Token，放入请求头 `X-XSRF-TOKEN`。
3. 登录成功后 CSRF Token 会轮换，需要重新读取 Cookie 后再继续请求。
4. 前后端分离时请求需携带 Cookie（axios 的 `withCredentials: true`）。

示例：

```js
// 1. 获取 CSRF Cookie
await axios.get('/api/courses', { withCredentials: true })
const csrf = decodeURIComponent(document.cookie.match(/XSRF-TOKEN=([^;]+)/)[1])

// 2. 登录（表单参数）
await axios.post('/login', new URLSearchParams({ username, password }), {
  withCredentials: true,
  headers: { 'X-XSRF-TOKEN': csrf, Accept: 'application/json' }
})
```

未登录访问受保护接口返回 HTTP 401，无权限返回 HTTP 403，均为 JSON。

### 文件存储：local 与 qiniu 切换

文件存储通过 `FileStorageService` 抽象，按配置选择实现：

- `chuanxin.storage.type=local`（默认，`LocalFileStorageService`）：文件保存到 `${chuanxin.upload-path}/{业务目录}/yyyyMM/uuid.ext`，数据库只保存相对路径。本地文件通过 `/uploads/**` 映射直接访问，下载时由后端读取文件流返回。
- `chuanxin.storage.type=qiniu`（`QiniuFileStorageService`）：文件上传到七牛云，数据库保存对象 key，读取时生成私有下载地址。

切换方式：

```powershell
# 本地存储（默认）
$env:STORAGE_TYPE = "local"

# 七牛云存储
$env:STORAGE_TYPE = "qiniu"
$env:QINIU_ACCESS_KEY = "..."
$env:QINIU_SECRET_KEY = "..."
$env:QINIU_BUCKET = "..."
$env:QINIU_DOMAIN = "..."
$env:QINIU_REGION = "z0"
```

数据库只保存文件路径或 key，不保存文件本体，便于更换存储介质。

### 上传限制

- 单文件上限 200MB（`chuanxin.max-file-size`，multipart 请求上限 210MB）。
- 禁止上传可执行或脚本类型：`exe`、`bat`、`cmd`、`sh`、`js`、`jsp`、`php`、`dll`、`msi`、`com`、`scr`、`vbs`、`jar`、`war`。
- 头像图片另有 10MB 上限与图片扩展名限制（当前版本暂无头像接口）。
- 文件名由服务端重命名为 UUID，避免覆盖与路径注入；本地存储读取时会校验路径是否位于上传根目录内。

### 跨域

开发环境默认允许 `http://localhost:5173` 与 `http://127.0.0.1:5173`，可通过 `CORS_ALLOWED_ORIGINS` 修改。允许携带 Cookie（`allowCredentials=true`），因此前端来源必须与配置一致。

## AI 使用说明

本项目在开发与文档整理过程中使用了 AI 辅助（OpenCode 编程代理），辅助内容包括代码草稿生成、配置整理、接口设计讨论与文档初稿。提交的代码与文档均经过人工审核。具体使用范围和占比以结题报告中的标注为准。
