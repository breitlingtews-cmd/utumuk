# 优勘-V3.0

**源代码公开。个人学习、教学和非营利研究可以免费使用。企业内部使用、对外服务、销售或二次分发属于商用。贾维斯账号累计实际付费超过人民币 5 万元的，自动取得优勘商业使用许可；其他商用须另行书面授权。协议全文见根目录 `LICENSE.txt`。**

这不是 MIT / Apache / GPL。前端目录里的 `utum-uk-ui/LICENSE` 只覆盖若依（RuoYi）原始 MIT 组件，不代表优勘业务代码可以免费商用。

版权所有：武汉优土优木科技有限公司  

官方地址：www.utum.cn  
官方电话：027-59764518  
官方手机：15107180820  
官方邮箱：utum@utum.cn

## 优勘（勘察数字化平台）介绍

优勘-勘察数字化平台，本产品旨在利用数字化技术，同时响应国家数字化转型政策，实现勘察行业全生命周期数字化协同管理，优化勘察行业生产方式，提高生产力，让工程勘察更高效、更规范，更真实。数据一次录入，永久保存，随时调用，提升数据价值。本产品分为外业采集 APP 和 Web 端平台。外业采集 APP 服务于勘察外业现场数据采集及现场管理。Web 端平台服务于企业勘察项目全生命周期的数字化管理。

优勘采用 Vue3 + Spring Boot 前后端分离架构，数据库使用 PostgreSQL 并集成 PostGIS 插件用于空间数据存储与分析。平台基于[若依框架前后端分离版](https://ruoyi.vip/)搭建，包含系统管理、系统监控、系统工具。在此基础上提供企业地图、项目管理、钻孔全流程编录、内业出图、理正数据对接，以及独立外业采集 App。

开源 3.0 基于最新内部代码裁剪，去掉土工实验室、三维地质、企业微信授权登录和短信验证。登录方式为管理员账号密码（可用户名或手机号）+ 图形验证码，再在系统管理中创建账号。

## 在线体验

www.utumdev.cn:2462（注册体验）

默认账号：`admin`  
默认密码：`admin123`

## 单机版一键使用（推荐，无需开发经验）

本机只需要安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/)，然后：

- **Windows**：双击 `一键启动.bat`
- **macOS / Linux**：`chmod +x uk && ./uk start`

第一次约 10～20 分钟。完成后浏览器打开 `http://127.0.0.1/`，账号 `admin` / `admin123`。

停止：Windows 双击 `一键停止.bat`，其他系统 `./uk stop`。

更细的步骤见 `使用说明.txt`。

## 仓库结构

| 目录 | 说明 |
|------|------|
| `utum-uk/` | Java 后端 |
| `utum-uk-ui/` | Web 前端 |
| `utum-uk-app/` | 移动端（uni-app） |
| `images/` | 功能截图 |
| `docker/` | Nginx + PostGIS + Redis + Java 编排 |
| `LICENSE.txt` | 开源使用协议 |
| `utum-uk/sql/` | 数据库脚本 |

已有库从完整内部版升级时，执行 `utum-uk/sql/opensource3.0_cleanup.sql` 清理已裁剪模块的菜单。

## 技术栈

| 端 | 技术 |
|------|------|
| 后端 | Java 8 / 17，Spring Boot 2.5，Spring Security + JWT，MyBatis-Plus，PostgreSQL + PostGIS，Redis |
| Web | Vue 3，Vite，Element Plus，Pinia，OpenLayers |
| App | uni-app Vue3，Leaflet，离线 SQLite |

## 功能模块介绍

### 登录与系统

- 管理员账密登录（用户名或手机号），图形验证码；登录后在用户管理中创建账号
- 用户、部门、岗位、角色、菜单、字典、参数、通知公告
- 操作日志、登录日志、在线用户、定时任务、代码生成、服务监控、缓存监控

### 企业与项目（Web 首页）

1. 我的主页：项目概览、公告与进入项目
2. 企业地图：项目分布图、钻孔分布图；支持圆/矩形/多边形查询、线缓冲区、KML
3. 企业管理：设备、外包单位、规范文件
4. 项目管理：我的项目、企业项目，新建/修改项目

### 准备阶段

1. 标准地层：地层描述模板配置
2. 标签打印：土样/水样/地层/钻机等标签
3. 钻孔设计：设计孔录入、导入、批量更新，坐标写入 PostGIS
4. 钻孔测量：设计孔坐标与测量数据；支持测量复测

### 外业编录

进入项目后，在钻孔数据中完成全流程记录（静探孔为开孔 / 静探数据 / 终孔）：

1. 钻孔基本信息与孔位地图
2. 开孔：开孔信息、关联钻机
3. 回次记录：每次钻进深度、钻具、描述；回次影像
4. 地层描述：岩性、颜色、硬度等，可选用标准层
5. 取样记录：位置、深度、样品类型
6. 原位试验：标贯、动探等现场试验
7. 地下水：初见/稳定水位
8. 终孔记录
9. 静探数据：单桥/双桥静力触探上传与查看
10. 岩芯照片：按孔、按深度段采集与导出

### 内业与成果

1. 外业调整 / 记录调整：地层合并、拆分、恢复
2. 钻孔柱状图：模板配置与 PDF 导出；房建 / 市政道路 / 地铁样式
3. 钻孔剖面图：选孔绘制，支持图例与 DXF 导出
4. 影像管理：开孔、回次、地层、取样、原位、岩芯、终孔影像
5. 理正 MDB 成果：上传、同步、表格浏览
6. 资料归档：项目文件夹上传、新建、删除、复制、移动、重命名
7. 数据对接：理正 8.5 / 9.0、UKB 导入
8. 打印导出：钻孔数据表、测量表、设计表、标准层表；自定义导出；岩土工程钻探 PDF/Excel；岩芯照片 / 岩芯拼接照片

### 移动端 App

uni-app（Vue3），Tab：首页 / 地图 / 钻孔 / 我的。

1. 账密 + 图形验证码登录；支持离线进入
2. 项目列表、新建项目、项目成员、标准地层、钻机/机组、钻孔设计、影像管理
3. 地图：项目位置、搜孔、本机定位、新增钻孔
4. 钻孔全流程：测量、开孔、回次（含水印影像）、地层（可拆层）、取样、原位、水位、岩芯拍照、终孔、柱状图
5. 水印相机、数据同步、离线 SQLite

相对开源 2.0，3.0 补齐了独立 App、回次影像、岩芯照片、测量复测、标签打印、内业剖面/地层调整、理正 MDB、多业态柱状图等。未包含土工实验室、三维地质、企业微信登录和短信验证。

## 目录结构

```
优勘开源版
├── LICENSE.txt             // 开源使用协议
├── docker                  // Nginx + PostGIS + Redis + Java
├── utum-uk                 // Java 后端
│   ├── utum-admin          // 后台服务入口
│   ├── utum-borehole       // 钻孔模块，用于钻孔编录过程中数据交换
│   ├── utum-common         // 工具类
│   ├── utum-framework      // 框架核心
│   ├── utum-generator      // 代码生成（不用可移除）
│   ├── utum-inside         // 内业（柱状图、剖面、地层调整、MDB 成果）
│   ├── utum-map            // 企业/钻孔地图
│   ├── utum-project        // 项目、人员、钻机、资料归档
│   ├── utum-quartz         // 定时任务（不用可移除）
│   ├── utum-stratum        // 标准地层
│   ├── utum-system         // 系统代码
│   ├── utum-transfer       // 理正导入导出、打印
│   ├── sql                 // 数据库脚本
│   └── docker              // Docker 部署
├── utum-uk-ui              // Web 前端（Vue3 + Vite + Element Plus）
├── utum-uk-app             // 移动端（uni-app）
└── images                  // 功能截图
```

## 使用说明

### 前置环境

```
JDK >= 11（推荐 17）
Maven >= 3.0
Redis（版本不限）
PostgreSQL >= 9.6（推荐 9.6）
PostGIS >= 2.4（推荐 2.4）
Node.js（前端）
天地图开发密钥（地图功能，自行申请后替换代码中的 YOUR_TIANDITU_KEY）
```

### 数据库说明

- 创建服务所需要的数据库，必须包含 PostGIS 插件，并使用 PostGIS 模板创建数据库。
- 运行 `utum-uk/sql` 目录下的数据库文件：先运行 `utum_template.sql` 创建数据库表，再运行 `data.sql` 导入示例数据。

### 后端运行

修改数据库连接，编辑 `utum-uk/utum-admin/src/main/resources/application-dev.yml`：

```yaml
datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driverClassName: org.postgresql.Driver
    druid:
        master:
            url: jdbc:postgresql://127.0.0.1:5432/utum_uk?currentSchema=public
            username: postgres
            password: *******
```

修改 Redis 连接：

```yaml
spring:
    redis:
        host: localhost
        port: 6379
        database: 0
```

开发环境请使用 `dev` profile。在 `utum-uk` 目录执行：

```bash
mvn -Pdev spring-boot:run -pl utum-admin -am
```

后端默认端口 `8080`。

### 前端运行

```bash
cd utum-uk-ui

# 强烈建议不要直接使用 cnpm 安装，可通过指定 registry 解决 npm 安装速度慢的问题
npm install --registry=https://registry.npmmirror.com

# 本地开发
npm run dev
```

修改 `utum-uk-ui/vite.config.js` 中的后端地址：

```js
server: {
  port: 80,
  host: true,
  open: true,
  proxy: {
    '/dev-api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
      rewrite: (p) => p.replace(/^\/dev-api/, '')
    },
    '/profile': {
      target: 'http://127.0.0.1:82/profile/',
      changeOrigin: true,
      rewrite: (p) => p.replace(/^\/profile/, '')
    },
  }
}
```

### 移动端

```bash
cd utum-uk-app
# 使用 HBuilderX 打开本目录，运行到 App / 浏览器
```

接口地址在 `utum-uk-app/config.js` 的 `baseUrl`、`fileUrl`。

### Docker 快速部署

推荐用根目录「单机版一键使用」。开发者也可：

```bash
./uk start
# 或
docker compose -f docker/compose.yaml up -d --build
```

无需本机安装 JDK / Node / Maven，镜像内自动编译并导入数据库。协议见 `LICENSE.txt`。

## 模块截图

### 登录与主页

![](images/注册.png)

![](images/登录.png)

![](images/我的主页.png)

### 项目与企业

![](images/我的项目.png)

![](images/新建项目.png)

![](images/项目地图.png)

![](images/钻孔地图.png)

![](images/规范文件.png)

![](images/新增规范文件.png)

![](images/项目成员.png)

![](images/项目成员添加.png)

![](images/钻机管理.png)

### 标准层与钻孔准备

![](images/标准层列表.png)

![](images/添加标准层.png)

![](images/新增标准层.png)

![](images/钻孔设计列表.png)

![](images/新增钻孔设计.png)

![](images/钻孔设计编辑.png)

![](images/钻孔测量列表.png)

![](images/新增钻孔测量.png)

### 钻孔编录

![](images/钻孔数据.png)

![](images/钻孔数据列表.png)

![](images/钻孔基本信息.png)

![](images/钻孔开孔.png)

![](images/回次记录.png)

![](images/地层描述.png)

![](images/取样记录.png)

![](images/原位试验.png)

![](images/终孔数据.png)

![](images/终孔记录.png)

![](images/地下水列表.png)

![](images/地下水新增.png)

![](images/静探数据.png)

### 内业、影像与导出

![](images/钻孔柱状图.png)

![](images/影像管理.png)

![](images/资料归档.png)

![](images/数据对接.png)

![](images/打印导出excel.png)

![](images/自定义导出.png)

![](images/钻孔数据表导出.png)
