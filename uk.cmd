@echo off
chcp 65001 >nul
cd /d "%~dp0"
if "%1"=="" goto start
if /I "%1"=="start" goto start
if /I "%1"=="stop" goto stop
if /I "%1"=="status" goto status
if /I "%1"=="logs" goto logs
if /I "%1"=="uninstall" goto uninstall
echo 用法: uk.cmd start^|stop^|status^|logs^|uninstall
exit /b 1
:start
call "%~dp0一键启动.bat"
exit /b %errorlevel%
:stop
call "%~dp0一键停止.bat"
exit /b %errorlevel%
:status
docker compose -f docker\compose.yaml ps
exit /b %errorlevel%
:logs
docker compose -f docker\compose.yaml logs -f --tail=200
exit /b %errorlevel%
:uninstall
echo 将删除容器和数据库数据，不可恢复。
set /p ans=确认卸载？输入 yes 继续：
if /I not "%ans%"=="yes" (
  echo 已取消。
  exit /b 0
)
docker compose -f docker\compose.yaml down -v
echo 已卸载。
exit /b 0
