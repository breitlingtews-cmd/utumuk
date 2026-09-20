@echo off
setlocal EnableExtensions

set "PROJECT_ROOT=%~dp0"
cd /d "%PROJECT_ROOT%" || (
    echo Project root not found: %PROJECT_ROOT%
    call :pause_if_needed
    exit /b 1
)

call :ensure_system_path
call :resolve_maven
if errorlevel 1 (
    call :pause_if_needed
    exit /b 1
)

echo ========================================
echo   Building utum-uk (Profile: prod)
echo ========================================
echo.

rem Old services may run from utum-admin\target or project root.
rem Stop them before mvn clean / jar move to avoid locked files.
call :stop_utum_admin_processes

call "%MAVEN_CMD%" clean package -Pprod -DskipTests
if errorlevel 1 (
    echo.
    echo Build failed!
    call :pause_if_needed
    exit /b 1
)

echo.
echo Moving JAR to project root...
set "ROOT_JAR=%PROJECT_ROOT%utum-admin.jar"
set "SOURCE_JAR=%PROJECT_ROOT%utum-admin\target\utum-admin.jar"
set "SOURCE_ORIGINAL_JAR=%PROJECT_ROOT%utum-admin\target\utum-admin.jar.original"

rem Check once more in case the old service was restarted during packaging.
call :stop_utum_admin_processes

if exist "%ROOT_JAR%" (
    del /F "%ROOT_JAR%" >nul 2>&1
)

if not exist "%SOURCE_JAR%" (
    echo ========================================
    echo   JAR not found: %SOURCE_JAR%
    echo ========================================
    call :pause_if_needed
    exit /b 1
)

move /Y "%SOURCE_JAR%" "%ROOT_JAR%" >nul
if errorlevel 1 (
    echo ========================================
    echo   JAR move failed! File may be locked.
    echo   Source JAR is at: %SOURCE_JAR%
    echo ========================================
    call :pause_if_needed
    exit /b 1
)

if exist "%SOURCE_ORIGINAL_JAR%" (
    del /F "%SOURCE_ORIGINAL_JAR%" >nul 2>&1
)

echo.
echo ========================================
echo   Build completed successfully!
echo   JAR: %ROOT_JAR%
echo ========================================
call :pause_if_needed
exit /b 0

:ensure_system_path
if not defined SystemRoot set "SystemRoot=C:\Windows"
set "PATH=%SystemRoot%\System32;%SystemRoot%;%SystemRoot%\System32\Wbem;%SystemRoot%\System32\WindowsPowerShell\v1.0;%PATH%"
exit /b 0

:resolve_maven
set "MAVEN_CMD="
set "DEFAULT_MAVEN=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.8.6-bin\1ks0nkde5v1pk9vtc31i9d0lcd\apache-maven-3.8.6\bin\mvn.cmd"

if exist "%DEFAULT_MAVEN%" (
    set "MAVEN_CMD=%DEFAULT_MAVEN%"
    goto :maven_ready
)

if exist "%PROJECT_ROOT%mvnw.cmd" (
    set "MAVEN_CMD=%PROJECT_ROOT%mvnw.cmd"
    goto :maven_ready
)

if defined MAVEN_HOME (
    if exist "%MAVEN_HOME%\bin\mvn.cmd" (
        set "MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd"
        goto :maven_ready
    )
)

for /f "delims=" %%m in ('dir /b /s "%USERPROFILE%\.m2\wrapper\dists\apache-maven-*-bin\*\apache-maven-*\bin\mvn.cmd" 2^>nul') do (
    set "MAVEN_CMD=%%m"
    goto :maven_ready
)

where mvn.cmd >nul 2>&1
if not errorlevel 1 (
    set "MAVEN_CMD=mvn.cmd"
    goto :maven_ready
)

where mvn.bat >nul 2>&1
if not errorlevel 1 (
    set "MAVEN_CMD=mvn.bat"
    goto :maven_ready
)

where mvn.exe >nul 2>&1
if not errorlevel 1 (
    set "MAVEN_CMD=mvn.exe"
    goto :maven_ready
)

echo Maven not found.
echo Please check Maven installation or MAVEN_HOME.
exit /b 1

:maven_ready
echo Using Maven: %MAVEN_CMD%
exit /b 0

:stop_utum_admin_processes
echo Checking running utum-admin process...
set "POWERSHELL_EXE=%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe"
if not exist "%POWERSHELL_EXE%" (
    echo PowerShell not found, skip process cleanup.
    exit /b 0
)
"%POWERSHELL_EXE%" -NoProfile -ExecutionPolicy Bypass -Command "Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -like '*utum-admin*' -and $_.ProcessId -ne $PID } | ForEach-Object { Write-Host 'Found running process PID:' $_.ProcessId 'stopping it...'; Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }"
exit /b 0

:pause_if_needed
if not defined NO_PAUSE pause
exit /b 0
