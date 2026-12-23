@echo off
setlocal EnableDelayedExpansion
title UniPlace - Stopping Server
cd /d "%~dp0"

set "PORT=8080"
set "PID_FILE=server.pid"
set "STOPPED=0"

echo ============================================================================
echo   STOPPING UNIPLACE - CAMPUS PLACEMENT MANAGEMENT PORTAL
echo ============================================================================
echo.

if exist "%PID_FILE%" (
    set /p SERVER_PID=<"%PID_FILE%"
    if defined SERVER_PID (
        echo [INFO] Stopping server process tree ^(PID: !SERVER_PID!^)...
        taskkill /PID !SERVER_PID! /T /F >nul 2>&1
        if not errorlevel 1 (
            echo [OK] Server process !SERVER_PID! stopped safely.
            set "STOPPED=1"
        )
    )
    del /q "%PID_FILE%" >nul 2>&1
)

:: Safety check: stop any stray Java process still holding port 8080
for /f "tokens=*" %%p in ('powershell -NoProfile -Command "$c = Get-NetTCPConnection -LocalPort %PORT% -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty OwningProcess; if ($c) { $p = Get-Process -Id $c -ErrorAction SilentlyContinue; if ($p -and $p.ProcessName -like 'java*') { Write-Output $c } }"') do (
    echo [INFO] Stopping Java process listening on port %PORT% ^(PID: %%p^)...
    taskkill /PID %%p /T /F >nul 2>&1
    set "STOPPED=1"
)

if "!STOPPED!"=="1" (
    echo.
    echo [OK] Campus Placement Management Portal has been stopped safely.
) else (
    echo [INFO] No running server instance was found on port %PORT%.
)
echo.
ping -n 3 127.0.0.1 >nul
exit /b 0
