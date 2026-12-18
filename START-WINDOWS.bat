@echo off
setlocal
title Esports Tournament Management System
cd /d "%~dp0"

echo ================================================
echo   Esports Tournament Management System
echo ================================================
echo.

where java >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java is not installed or is not added to PATH.
  echo Install JDK 25, then restart this window.
  echo Download: https://adoptium.net/
  pause
  exit /b 1
)

where mvn >nul 2>nul
if errorlevel 1 (
  echo ERROR: Apache Maven is not installed or is not added to PATH.
  echo Install Maven, add its bin folder to PATH, then restart this window.
  echo Download: https://maven.apache.org/download.cgi
  pause
  exit /b 1
)

echo Checking Java version (this project needs JDK 25, same as BusMate)...
java -version
echo.
echo Starting application. The first run may take a few minutes
echo because Maven downloads the required libraries.
echo When you see "Started EsportsApplication", open http://localhost:8080
echo.
call mvn clean spring-boot:run
if errorlevel 1 (
  echo.
  echo The application could not start. Read the error shown above.
)
echo.
pause
