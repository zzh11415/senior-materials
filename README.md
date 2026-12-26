传薪（ChuanXin）毕业项目公开资料库

包含传薪前后端、奇问文件共享两套子项目的源码、SQL 与文档。
所有敏感信息（数据库密码、JWT 密钥、内网 IP、真实邮箱/手机号）已替换为占位符，可直接公开。

目录结构
====

    chuanxin/             传薪后端：Spring Boot + MySQL + Redis
    chuanxin-ui/          传薪管理后台：Vue 3 + TypeScript
    chuanxin-web/         传薪用户端前端：Vue 3 + Vite
    qiwen-file/           奇问文件共享后端：Spring Boot（OnlyOffice 文档服务）
    qiwen-file-web/       奇问文件共享前端：React
    sql/                  数据库脚本（chuanxin-full-dump.sql 为完整导出示例）
    docs/                 项目文档（需求、接口设计、测试用例、Bug 记录）

传薪快速开始
====

1. 执行 sql/chuanxin.sql 与 sql/chuanxin-extension.sql 建库 chuanxin
2. 修改 chuanxin/src/main/resources/application-dev.yml 中的数据库密码
   （示例值 change-me 需替换为本地 MySQL 密码）
3. cd chuanxin && mvn spring-boot:run  （默认 8080）
4. cd chuanxin-web && npm install && npm run dev

默认管理员账号 admin，初始密码见 application-dev.yml 的 init-password（首次启动自动创建）。

脱敏说明
====

- 配置与脚本中的真实密码 → change-me / change-me-jwt-secret
- 内网 IP 192.168.1.6 → localhost
- 真实邮箱/手机号 → example.com / NULL
- 已剔除：node_modules、target、dist、运行时日志、上传文件、测试截图/证据目录
