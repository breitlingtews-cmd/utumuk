@echo off
chcp 65001 >nul
cd /d %~dp0
echo ========================================
echo   启动 utum-uk-ui 前端开发服务器
echo ========================================
echo.

call npm run dev

pause
