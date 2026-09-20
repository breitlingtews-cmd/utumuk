@echo off
chcp 65001 >nul
cd /d %~dp0
echo ========================================
echo   启动 utum-uk 后端服务
echo ========================================
echo.

REM 优先查找根目录JAR，其次查找target目录
set "JAR_FILE=%~dp0utum-admin.jar"
if not exist "%JAR_FILE%" (
    set "JAR_FILE=%~dp0utum-admin\target\utum-admin.jar"
)

if not exist "%JAR_FILE%" (
    echo [错误] 未找到 utum-admin.jar
    echo 请先执行 build.bat 构建项目
    echo.
    pause
    exit /b 1
)

REM 检查是否已有实例在运行
for /f "tokens=2" %%a in ('wmic process where "commandline like '%%utum-admin%%'" get processid 2^>nul ^| findstr /r "[0-9]"') do (
    echo [警告] 检测到已运行的实例 PID: %%a，正在停止...
    taskkill /PID %%a /F >nul 2>&1
    timeout /t 2 /nobreak >nul
)

echo 正在启动 %JAR_FILE% ...
echo.

java -jar "%JAR_FILE%" --spring.profiles.active=dev

pause
