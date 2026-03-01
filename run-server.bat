@echo off
title Waterly Server

echo ========================================
echo   Waterly Server - Starting...
echo ========================================
echo.

set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo [1/2] Java: %JAVA_HOME%
java -version 2>&1 | findstr /i "version"
echo.

cd /d "%~dp0server"

echo [2/2] Starting Spring Boot...
echo.
echo   DB:   Neon PostgreSQL (cloud)
echo   Port: http://localhost:8081
echo   API:  http://localhost:8081/api/
echo.
echo   Tables are created automatically.
echo   Press Ctrl+C to stop.
echo.
echo ========================================
echo.

call gradlew.bat bootRun --console=plain

echo.
echo Server stopped.
pause
