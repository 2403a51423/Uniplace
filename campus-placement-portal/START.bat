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
set "ERR_FILE=%LOG_DIR%\server-err.log"

echo ============================================================================
echo   UNIPLACE - CAMPUS PLACEMENT MANAGEMENT PORTAL
echo   Local Server Launcher (%URL%)
echo ============================================================================
echo.

:: 1. Check if already running and healthy on port 8080
curl.exe -fsS --max-time 2 "%URL%/api/public/summary" >nul 2>&1
if not errorlevel 1 (
    echo [OK] Campus Placement Management Portal is already running at %URL%
    echo [INFO] Opening default browser...
    start "" "%URL%"
    exit /b 0
)

:: 2. Check Java availability
echo [1/5] Checking Java installation...
where java >nul 2>&1
if errorlevel 1 (
    echo   [ERROR] Java is not installed or not in PATH.
    echo   Please install Java 21 LTS ^(Eclipse Temurin JDK 21^) and restart.
    echo.
    pause
    exit /b 1
)
for /f "tokens=*" %%i in ('java -version 2^>^&1 ^| findstr /i "version"') do echo   [OK] %%i

:: 3. Check MySQL availability and local DB configuration
echo [2/5] Checking MySQL database availability...
sc query MySQL80 >nul 2>&1
if not errorlevel 1 (
    sc query MySQL80 | findstr /i "RUNNING" >nul 2>&1
    if errorlevel 1 (
        echo   [INFO] Attempting to start MySQL80 service...
        net start MySQL80 >nul 2>&1
    )
)
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul 2>&1
if errorlevel 1 (
    echo   [ERROR] MySQL is NOT listening on localhost:3306.
    echo   Start MySQL80 in Windows Services ^(services.msc^) and try again.
    echo.
    pause
    exit /b 1
)
echo   [OK] MySQL is running on localhost:3306.

if not exist "application-local.properties" (
    if not defined DB_PASSWORD (
        echo   [WARN] application-local.properties not found and DB_PASSWORD is not set.
        echo   Run setup.bat once to save your local MySQL credentials securely.
    ) else (
        echo   [OK] Using DB_PASSWORD from environment.
    )
) else (
    echo   [OK] Found local database configuration: application-local.properties
)

:: 4. Build with Maven if JAR does not exist
echo [3/5] Checking Maven build and executable JAR...
set "MVN_CMD="
where mvn >nul 2>&1
if not errorlevel 1 (
    set "MVN_CMD=mvn"
) else (
    for /r "%USERPROFILE%\.m2\wrapper\dists" %%f in (mvn.cmd) do (
        if not defined MVN_CMD set "MVN_CMD=%%f"
    )
)

if not exist "%JAR%" (
    if not defined MVN_CMD (
        echo   [ERROR] Neither %JAR% nor Maven was found.
        echo   Please install Apache Maven or run setup.bat.
        echo.
        pause
        exit /b 1
    )
    echo   [INFO] Building application with Maven...
    call "!MVN_CMD!" package -DskipTests -o -B
    if errorlevel 1 (
        echo   [INFO] Offline build failed, retrying with online dependency resolution...
        call "!MVN_CMD!" package -DskipTests -B
        if errorlevel 1 (
            echo   [ERROR] Maven build failed. Please inspect errors above.
            echo.
            pause
            exit /b 1
        )
    )
    echo   [OK] Build succeeded: %JAR%
) else (
    echo   [OK] Standalone JAR ready: %JAR%
)

:: 5. Ensure port 8080 is free, then start Spring Boot
echo [4/5] Starting Spring Boot server on %URL% ...
netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul 2>&1
if not errorlevel 1 (
    echo   [ERROR] Port %PORT% is already in use by another process that is not responding.
    echo   Run STOP.bat to clear any old server instance, then run START.bat again.
    echo.
    pause
    exit /b 1
)

if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"
if not exist "uploads\resumes" mkdir "uploads\resumes"
del /q "%LOG_FILE%" "%ERR_FILE%" "%PID_FILE%" >nul 2>&1

start "UniPlace Server" /min cmd /c "java -jar %JAR% > %LOG_FILE% 2> %ERR_FILE%"

:: 6. Wait until application actually responds HTTP 200 on both API and Home page
echo [5/5] Waiting for server readiness ^(max 60 seconds^)...
set "READY=0"
for /l %%t in (1,1,60) do (
    if "!READY!"=="0" (
        curl.exe -fsS --max-time 2 "%URL%/api/public/summary" >nul 2>&1
        if not errorlevel 1 (
            curl.exe -fsS --max-time 2 "%URL%/" >nul 2>&1
            if not errorlevel 1 (
                set "READY=1"
            )
        )
        if "!READY!"=="0" (
            ping -n 2 127.0.0.1 >nul
            <nul set /p=.
        )
    )
)
echo.

if "!READY!"=="1" (
    for /f "tokens=5" %%p in ('netstat -ano ^| findstr ":%PORT% " ^| findstr "LISTENING"') do (
        echo %%p>"%PID_FILE%"
    )
    echo.
    echo ============================================================================
    echo   [SUCCESS] UniPlace is running and verified!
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
    echo [ERROR] Server did not become ready at %URL% within 60 seconds.
    echo Common causes:
    echo   - Wrong MySQL password ^(run setup.bat to configure application-local.properties^)
    echo   - Port %PORT% already occupied ^(run STOP.bat first^)
    echo   - Missing database privileges or MySQL service stopped
    echo.
    if exist "%LOG_FILE%" (
        echo --- Last 25 lines of %LOG_FILE% ---
        powershell -NoProfile -Command "Get-Content '%LOG_FILE%' -Tail 25"
    )
    if exist "%ERR_FILE%" (
        echo --- Last 10 lines of %ERR_FILE% ---
        powershell -NoProfile -Command "Get-Content '%ERR_FILE%' -Tail 10"
    )
    echo.
    pause
    exit /b 1
)
