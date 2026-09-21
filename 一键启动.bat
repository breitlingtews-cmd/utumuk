@echo off
chcp 65001 >nul
cd /d "%~dp0"
title 优勘开源 3.0 单机版
echo.
echo  ==========================================
echo    优勘开源 3.0  单机版一键启动
echo  ==========================================
echo.
where docker >nul 2>&1
if errorlevel 1 (
  echo [错误] 未检测到 Docker。
  echo 请先安装 Docker Desktop：
  echo https://www.docker.com/products/docker-desktop/
  echo 安装完成后重新双击本文件。
  echo.
  pause
  exit /b 1
)
docker info >nul 2>&1
if errorlevel 1 (
  echo [错误] Docker 已安装但未运行，请先打开 Docker Desktop，等它就绪后再试。
  echo.
  pause
  exit /b 1
)
echo 正在启动，首次会自动构建，大约 10～20 分钟，请保持网络畅通...
echo.
docker compose -f docker\compose.yaml up -d --build
if errorlevel 1 (
  echo.
  echo [错误] 启动失败，请把上面的报错截图发给我们。
  pause
  exit /b 1
)
echo.
echo 正在等待系统就绪...
set PORT=%UK_WEB_PORT%
if "%PORT%"=="" set PORT=80
set /a n=0
:wait
set /a n+=1
if %n% GTR 90 goto openanyway
curl -fsS "http://127.0.0.1:%PORT%/prod-api/captchaImage" >nul 2>&1
if errorlevel 1 (
  timeout /t 3 /nobreak >nul
  goto wait
)
:openanyway
if "%PORT%"=="80" (
  start "" http://127.0.0.1/
) else (
  start "" http://127.0.0.1:%PORT%/
)
echo.
echo  已启动。浏览器打开后使用：
echo    账号  admin
echo    密码  admin123
echo.
echo  停止请双击「一键停止.bat」
echo.
pause
