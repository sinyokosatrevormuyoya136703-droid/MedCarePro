@echo off
setlocal enabledelayedexpansion

echo ====================================================================
echo       MedCare Pro - AJT Mini Project Compiler & Builder
echo ====================================================================

rem 1. Locate JDK (System PATH or Local Portable JDK)
set "JAVAC_CMD=javac"
where javac >nul 2>&1
if %ERRORLEVEL% neq 0 (
    if exist "%~dp0..\jdk\jdk-21.0.13+9\bin\javac.exe" (
        set "JAVAC_CMD=%~dp0..\jdk\jdk-21.0.13+9\bin\javac.exe"
        set "JAR_CMD=%~dp0..\jdk\jdk-21.0.13+9\bin\jar.exe"
    ) else (
        echo [ERROR] JDK compiler (javac) not found.
        echo Please ensure JDK 17 or 21 is installed.
        pause
        exit /b 1
    )
) else (
    set "JAR_CMD=jar"
)

echo [INFO] Using Java Compiler: %JAVAC_CMD%

rem 2. Prepare bin directory
if exist "%~dp0bin" rmdir /s /q "%~dp0bin"
mkdir "%~dp0bin"

rem 3. Copy resource files (properties, SQL, web assets)
xcopy /s /e /y /q "%~dp0resources\*" "%~dp0bin\" >nul

rem 4. Prepare source files list
dir /s /b "%~dp0src\*.java" > "%~dp0sources.txt"

rem 5. Build Classpath
set "CP=%~dp0lib\sqlite-jdbc-3.45.1.0.jar;%~dp0lib\mysql-connector-j-8.3.0.jar;%~dp0lib\flatlaf-3.4.1.jar;%~dp0lib\slf4j-api-2.0.12.jar;%~dp0lib\slf4j-simple-2.0.12.jar"

echo [INFO] Compiling Java source files...
"%JAVAC_CMD%" -encoding UTF-8 -cp "%CP%" -d "%~dp0bin" @"%~dp0sources.txt"

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed!
    del "%~dp0sources.txt" 2>nul
    pause
    exit /b %ERRORLEVEL%
)

del "%~dp0sources.txt" 2>nul
echo [SUCCESS] Compilation completed successfully!

rem 6. Package into Runnable JAR
echo [INFO] Packaging MedCarePro.jar...
cd /d "%~dp0bin"
"%JAR_CMD%" cfm "%~dp0MedCarePro.jar" "%~dp0manifest.txt" *
cd /d "%~dp0"

echo ====================================================================
echo  BUILD COMPLETE! You can now launch MedCare Pro using: run.bat
echo ====================================================================
pause
