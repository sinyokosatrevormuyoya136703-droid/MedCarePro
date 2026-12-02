@echo off
setlocal

set "JAVA_CMD=java"
where java >nul 2>&1
if %ERRORLEVEL% neq 0 (
    if exist "%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe" (
        set "JAVA_CMD=%~dp0..\jdk\jdk-21.0.13+9\bin\java.exe"
    )
)

cd /d "%~dp0"
"%JAVA_CMD%" -cp "bin;lib\*" com.medcare.test.SystemTest
pause
