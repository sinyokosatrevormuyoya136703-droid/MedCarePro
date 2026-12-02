@echo off
setlocal

set "JAVA_CMD=java"
where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    if exist "%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe" (
        set "JAVA_CMD=%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe"
    ) else (
        echo [ERROR] Java Runtime not found!
        pause
        exit /b 1
    )
)

echo Starting MedCare Pro Web Portal on http://localhost:8080 ...
cd /d "%~dp0"
start "" http://localhost:8080
"%JAVA_CMD%" -cp "bin;lib\*" com.medcare.web.WebServer
pause
