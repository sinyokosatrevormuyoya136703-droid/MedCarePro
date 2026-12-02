@echo off
setlocal

rem Locate Java runtime
set "JAVA_CMD=java"
where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    if exist "%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe" (
        set "JAVA_CMD=%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe"
    ) else (
        echo [ERROR] Java Runtime not found!
        echo Please ensure Java 17+ is installed or located in ../jdk
        pause
        exit /b 1
    )
)

echo Starting MedCare Pro Healthcare System...
cd /d "%~dp0"
"%JAVA_CMD%" -jar MedCarePro.jar

if %ERRORLEVEL% neq 0 (
    echo.
    echo Application stopped or encountered an issue.
    pause
)
