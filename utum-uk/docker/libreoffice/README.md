# Docker LibreOffice集成说明

当前方案是基于 `docker.1ms.run/eclipse-temurin:17-jdk-jammy` 构建一个包含 JDK 17、LibreOffice、中文字体和 LibreOffice profile 的后端运行镜像。业务代码仍使用 JODConverter local 模式调用容器内 `/opt/libreoffice/program/soffice`，不用通过 Docker CLI 临时启动转换容器。

类型6/7曲线PDF的底部人员姓名由后端内嵌的 PaddleOCR PP-OCRv4 ONNX 模型识别，不需要在镜像中额外安装 OCR 命令；OCR失败时导出仍会保留机构图片盖章。

使用 `docker.1ms.run` 作为镜像加速前缀，实际基础镜像对应 `eclipse-temurin:17-jdk-jammy`。

不推荐在业务容器内调用 Docker CLI 动态运行 LibreOffice 容器：需要挂载宿主机 Docker socket，权限、并发、临时文件映射、容器清理和安全边界都会复杂很多。更成熟稳定的做法是把 LibreOffice 烘进后端镜像，或者单独运行一个外部 LibreOffice 服务并通过 JODConverter external 模式连接。

## 自定义镜像构建

构建上下文为当前目录：

```bash
cd docker/libreoffice
docker build -t utum-admin-libreoffice:17-lo26.2 .
```

默认 apt 源为阿里云 Ubuntu 源：

```text
http://mirrors.aliyun.com/ubuntu/
```

如需指定其他源：

```bash
docker build --build-arg APT_MIRROR=https://mirrors.tuna.tsinghua.edu.cn/ubuntu/ -t utum-admin-libreoffice:17-lo26.2 .
```

通过 compose 构建时：

```bash
docker compose -p template -f gdr.yaml build --build-arg APT_MIRROR=https://mirrors.tuna.tsinghua.edu.cn/ubuntu/ java_app
```

构建时会使用：

```text
LibreOffice_26.2.4_Linux_x86-64_deb.tar.gz
fonts/
config/
scripts/docker-entrypoint.sh
```

构建完成后，`docker-compose.yml` 的 `java_app` 使用：

```yaml
image: utum-admin-libreoffice:17-lo26.2
```

启动：

```bash
docker compose -p template -f gdr.yaml up -d java_app
```

查看日志：

```bash
docker logs -f template-java_app-1
```

正常会看到：

```text
[libreoffice-runtime] LibreOffice 26.2...
```

## 镜像内路径

```text
/opt/libreoffice
/opt/libreoffice-profile
/usr/local/share/fonts/utum
/app/utum-admin.jar
/home/utum/uploadPath
```

应用启动时通过 compose 覆盖：

```text
-Doffice.pdf.manager-type=local
-Doffice.pdf.office-home=/opt/libreoffice
-Doffice.pdf.template-profile-dir=/opt/libreoffice-profile
```

这样 jar 内原有 Windows 默认配置不需要修改。

## 旧挂载安装方案

下面内容是之前“运行时挂载安装包再安装”的方案记录；现在不作为推荐部署方式。

## 服务器目录结构

在部署服务器准备：

```text
/home/application/docker_libreoffice/
  install/
    LibreOffice_26.2.4_Linux_x86-64_deb.tar.gz
    # 或者提前解压为：
    # LibreOffice_26.2.4_Linux_x86-64_deb/
    #   DEBS/
    #     *.deb
    deps/
      *.deb                  # 可选：离线依赖包
  scripts/
    install-libreoffice.sh
  runtime/                   # 自动生成，持久化LibreOffice运行目录
  config/
    user/                    # JODConverter模板用户配置目录
    configure-font-substitution.py
  fonts/
    *.ttf / *.ttc / *.otf    # 宋体、黑体、仿宋、楷体等模板实际使用字体
  libs/
    *.so*                    # 可选：基础镜像缺少的LibreOffice运行依赖库
```

将本目录下的 `scripts/install-libreoffice.sh` 复制到服务器：

```bash
mkdir -p /home/application/docker_libreoffice/{install,scripts,runtime,config,fonts,libs}
cp docker/libreoffice/scripts/install-libreoffice.sh /home/application/docker_libreoffice/scripts/
chmod +x /home/application/docker_libreoffice/scripts/install-libreoffice.sh
cp -r docker/libreoffice/config/* /home/application/docker_libreoffice/config/
```

## LibreOffice安装包

将实际安装包放到安装目录即可，当前使用：

```text
/home/application/docker_libreoffice/install/LibreOffice_26.2.4_Linux_x86-64_deb.tar.gz
```

脚本会自动解压该 tar.gz 并继续提取 deb 内容。也可以提前手动解压，只要保证容器内能找到：

```text
/opt/utum-libreoffice/install/LibreOffice_26.2.4_Linux_x86-64_deb/DEBS/*.deb
```

脚本会把 deb 内容解压到：

```text
/opt/libreoffice-runtime/root
```

并创建：

```text
/opt/libreoffice-runtime/current -> /opt/libreoffice-runtime/root/opt/libreoffice*
```

应用通过环境变量读取：

```text
OFFICE_PDF_OFFICE_HOME=/opt/libreoffice-runtime/current
OFFICE_PDF_TEMPLATE_PROFILE_DIR=/opt/libreoffice-profile
```

## 字体

将模板中使用的中文字体放入：

```text
/home/application/docker_libreoffice/fonts
```

常见需要：宋体、黑体、仿宋、楷体、微软雅黑。容器启动时会执行 `fc-cache`。

## 离线依赖

默认脚本会用 `apt-get` 安装 LibreOffice 运行依赖。如果服务器不能访问 apt 源，可以把依赖 deb 放到：

```text
/home/application/docker_libreoffice/install/deps
```

并在 `docker-compose.yml` 的 `java_app.environment` 中增加：

```yaml
LO_INSTALL_APT_DEPS: "false"
```

这种情况下要确保 `deps` 中已经包含 LibreOffice 所需系统库。

## 缺少运行依赖库

如果启动日志出现类似：

```text
error while loading shared libraries: libXinerama.so.1
```

说明当前 Java 基础镜像缺少 LibreOffice 运行依赖。可以把缺少的 `.so` 文件放到：

```text
/home/application/docker_libreoffice/libs
```

容器会映射到：

```text
/opt/utum-libreoffice/libs
```

并通过 `LD_LIBRARY_PATH` 优先加载。

## 外部LibreOffice模式

如果 LibreOffice 与 `openjdk:17-jdk` 容器的 glibc 不兼容，例如出现：

```text
GLIBC_2.34 not found
```

不要复制 `libc.so.6`、`libm.so.6` 到 `libs`。应改为外部 LibreOffice 模式，后台容器只连接外部已启动的 `soffice`：

```yaml
OFFICE_PDF_MANAGER_TYPE: external
OFFICE_PDF_HOST_NAME: 172.28.0.1
LO_INIT_ENABLED: "false"
```

外部 LibreOffice 需要用 socket 方式启动并监听 `2002` 端口。
