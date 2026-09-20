# Docker 部署

开源 3.0 使用仓库根目录这套编排：Nginx + PostgreSQL/PostGIS + Redis + Java。

不包含三维场景、LibreOffice、华为云文档预览等内部组件。

## 准备

1. 前端打包后把 `utum-uk-ui/dist` 内容拷到 `docker/nginx/dist/`
2. 后端打包后把 `utum-uk/utum-admin/target/utum-admin.jar` 拷到 `docker/jar/`
3. 导入 `utum-uk/sql/utum_template.sql` 和 `data.sql`（或按 README 初始化库）
4. 按环境修改 `utum-uk/utum-admin` 的数据源、Redis，以及 `compose.yaml` 里的数据库密码

## 启动

```bash
cd docker
docker compose -f compose.yaml up -d
```

浏览器访问服务器 IP，默认账号 `admin` / `admin123`。
