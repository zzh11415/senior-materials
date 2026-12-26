# 传薪（ChuanXin）毕业项目资料库

包含两套子项目的源码、SQL 与文档（已脱敏，可直接公开）：

## 目录结构

| 目录 | 说明 |
|------|------|
| `chuanxin/` | 传薪后端：Spring Boot + MySQL + Redis，资料分享平台 |
| `chuanxin-ui/` | 传薪管理后台：Vue 3 + TypeScript |
| `chuanxin-web/` | 传薪用户端前端：Vue 3 + Vite |
| `qiwen-file/` | 奇问文件共享：Spring Boot 后端（JFreePDF/OnlyOffice 文档服务） |
| `qiwen-file-web/` | 奇问文件共享前端：React |
| `sql/` | 数据库建表与数据脚本（`chuanxin-full-dump.sql` 为完整导出示例） |
| `docs/` | 项目文档：需求说明、接口设计、测试用例表、Bug 记录等 |

## 快速开始（传薪）

1. 执行 `sql/chuanxin.sql` 与 `sql/chuanxin-extension.sql` 建库（`chuanxin`）
2. 配置 `chuanxin/src/main/resources/application-dev.yml` 中的数据库密码（示例中为 `change-me`，请替换为本地 MySQL 密码）
3. `cd chuanxin && mvn spring-boot:run` 启动后端（默认 8080）
4. `cd chuanxin-web && npm install && npm run dev` 启动前端

默认管理员账号 `admin`，初始密码见 `application-dev.yml` 的 `init-password`（首次启动自动创建）。

## 脱敏说明

- 所有示例脚本/配置中的真实密码、内网 IP、个人信息已替换为占位符（`change-me`、`localhost`、`example.com`）
- SQL 中的用户邮箱/手机号为脱敏后的示例数据
