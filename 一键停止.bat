@echo off
chcp 65001 >nul
cd /d "%~dp0"
title 优勘开源 3.0 停止
echo 正在停止优勘...
docker compose -f docker\compose.yaml down
echo 已停止。数据仍保存在本机 Docker 卷中，下次一键启动可继续使用。
pause
