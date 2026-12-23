@echo off
setlocal EnableDelayedExpansion
title UniPlace - Campus Placement Management Portal
cd /d "%~dp0"

set "PORT=8080"
set "URL=http://localhost:%PORT%"
set "JAR=target\campus-placement-portal-1.0.0.jar"
set "PID_FILE=server.pid"
set "LOG_DIR=logs"
set "LOG_FILE=%LOG_DIR%\server.log"

echo ============================================================================
echo   UNIPLACE - CAMPUS PLACEMENT MANAGEMENT PORTAL
echo   Local Offline Server Launcher
echo ============================================================================
echo.

:: Check if already running on port 8080
powershell -NoProfile -Command "try { $c = New-Object Net.Sockets.TcpClient('127.0.0.1', %PORT%); $c.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if not errorlevel 1 (
    echo [INFO] Portal is already running on %URL%
    echo [INFO] Opening default browser...
    start "" "%URL%"
    exit /b 0
)

:: Check Java
where java >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java 21 is not installed or not in PATH.
    echo Please run setup.bat or install Eclipse Temurin JDK 21.
    pause
    exit /b 1
)

:: Best-effort check for MySQL80 service
sc query MySQL80 >nul 2>&1
if not errorlevel 1 (
    sc query MySQL80 | findstr /i "RUNNING" >nul 2>&1
    if errorlevel 1 (
        echo [INFO] Attempting to start MySQL80 service...
        net start MySQL80 >nul 2>&1
    )
)

:: Ensure log & upload directories exist
if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"
if not exist "uploads\resumes" mkdir "uploads\resumes"

:: Choose standalone JAR (preferred for offline PC transfer) or Maven fallback
if exist "%JAR%" (
    echo [INFO] Starting standalone server from %JAR% ...
    powershell -NoProfile -Command ^
        "$p = Start-Process -FilePath 'java' -ArgumentList '-jar','%JAR%' -WorkingDirectory '%CD%' -RedirectStandardOutput '%LOG_FILE%' -RedirectStandardError '%LOG_DIR%\server-err.log' -WindowStyle Minimized -PassThru; Set-Content -Path '%PID_FILE%' -Value $p.Id"
) else (
    set "MVN_CMD="
    where mvn >nul 2>&1
    if not errorlevel 1 (
        set "MVN_CMD=mvn"
    ) else (
        for /r "%USERPROFILE%\.m2\wrapper\dists" %%f in (mvn.cmd) do (
            if not defined MVN_CMD set "MVN_CMD=%%f"
        )
    )
    if not defined MVN_CMD (
        echo [ERROR] Neither %JAR% nor Maven was found.
        echo Please run setup.bat first to build the application.
        pause
        exit /b 1
    )
    echo [INFO] Starting server via Maven ^("!MVN_CMD!"^) ...
    powershell -NoProfile -Command ^
        "$p = Start-Process -FilePath 'cmd.exe' -ArgumentList '/c','\"!MVN_CMD!\" spring-boot:run -o' -WorkingDirectory '%CD%' -RedirectStandardOutput '%LOG_FILE%' -RedirectStandardError '%LOG_DIR%\server-err.log' -WindowStyle Minimized -PassThru; Set-Content -Path '%PID_FILE%' -Value $p.Id"
)

echo [INFO] Waiting for server to initialize at %URL% ...
set "READY=0"
for /l %%t in (1,1,45) do (
    if "!READY!"=="0" (
        powershell -NoProfile -Command "try { $r = Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 -Uri '%URL%/api/public/summary'; if ($r.StatusCode -eq 200) { exit 0 } else { exit 1 } } catch { exit 1 }" >nul 2>&1
        if not errorlevel 1 (
            set "READY=1"
        ) else (
            timeout /t 1 /nobreak >nul
            <nul set /p=.
        )
    )
)
echo.

if "!READY!"=="1" (
    echo.
    echo ============================================================================
    echo   [SUCCESS] UniPlace is now running!
    echo   URL: %URL%
    echo.
    echo   Demo Login Accounts:
    echo     Admin      ^(/admin/login^)      : admin      / admin123
    echo     Student    ^(/student/login^)    : student    / student123
    echo     Recruiter  ^(/recruiter/login^)  : recruiter  / recruiter123
    echo     Officer    ^(/officer/login^)    : officer    / officer123
    echo.
    echo   To stop safely, double-click STOP.bat
    echo ============================================================================
    echo.
    start "" "%URL%"
    exit /b 0
) else (
    echo.
    echo [ERROR] Server did not become ready within 45 seconds.
    echo This is usually caused by MySQL being stopped or an incorrect MySQL password.
    echo Run setup.bat to configure your MySQL password, or inspect %LOG_FILE%
    echo.
    if exist "%LOG_FILE%" (
        echo --- Last 20 lines of %LOG_FILE% ---
        powershell -NoProfile -Command "Get-Content '%LOG_FILE%' -Tail 20"
    )
    if exist "%LOG_DIR%\server-err.log" (
        echo --- Last 10 lines of %LOG_DIR%\server-err.log ---
        powershell -NoProfile -Command "Get-Content '%LOG_DIR%\server-err.log' -Tail 10"
    )
    echo.
    pause
    exit /b 1
)
