@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

echo ============================================
echo   BIKERENT - Smart Motorcycle Rental Startup
echo ============================================

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java 17+ is required but not found in PATH.
    pause
    exit /b 1
)

if "%PORT%"=="" set PORT=8080
set JAR_PATH=target\bikerent-1.0.0.jar

if "%~1"=="--rebuild" (
    echo [INFO] Rebuilding application with Maven Wrapper...
    call mvnw.cmd clean package -DskipTests
    if errorlevel 1 (
        echo [ERROR] Build failed.
        pause
        exit /b 1
    )
) else if not exist "%JAR_PATH%" (
    echo [INFO] Packaged JAR not found. Building with Maven Wrapper...
    call mvnw.cmd package -DskipTests
    if errorlevel 1 (
        echo [ERROR] Build failed.
        pause
        exit /b 1
    )
)

echo [INFO] Starting BIKERENT on http://localhost:%PORT% ...
start "" cmd /c "timeout /t 4 >nul && start http://localhost:%PORT%"
java -jar "%JAR_PATH%"
endlocal
