@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."
set "FRONTEND_DIR=%PROJECT_ROOT%\FrontEnd"
set "JWEBSERVER="

where jwebserver >nul 2>nul
if not errorlevel 1 set "JWEBSERVER=jwebserver"
if not defined JWEBSERVER if defined JAVA_HOME set "JWEBSERVER=%JAVA_HOME%\bin\jwebserver.exe"

if not defined JWEBSERVER (
    echo jwebserver was not found. Use JDK 21 and add its bin folder to PATH or set JAVA_HOME.
    pause
    exit /b 1
)
if not exist "%FRONTEND_DIR%\index.html" (
    echo Frontend files were not found at "%FRONTEND_DIR%".
    pause
    exit /b 1
)

echo Serving the frontend at http://localhost:5500
"%JWEBSERVER%" -p 5500 -d "%FRONTEND_DIR%"
