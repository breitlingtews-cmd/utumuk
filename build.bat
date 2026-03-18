@echo off
cd /d %~dp0
echo Building production...
call npm run build:prod
echo.
if %errorlevel% equ 0 (
    echo Build completed successfully!
) else (
    echo Build failed!
)
pause
