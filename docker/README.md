# 单机版 Docker 部署

不需要本机安装 JDK、Maven、Node。只需 Docker Desktop。

Windows 用户请直接双击仓库根目录的 `一键启动.bat`。
macOS / Linux 执行 `./uk start`。

详见根目录 `使用说明.txt`。

## 手动命令

```bash
docker compose -f docker/compose.yaml up -d --build
docker compose -f docker/compose.yaml down
docker compose -f docker/compose.yaml logs -f
```

首次启动会：

1. 构建前端、后端镜像
2. 启动 PostgreSQL/PostGIS、Redis
3. 自动导入 `utum_template.sql` 和 `data.sql`
4. 在 80 端口提供网页

请在首次部署后自行设置管理员密码，文档不附带默认口令。
