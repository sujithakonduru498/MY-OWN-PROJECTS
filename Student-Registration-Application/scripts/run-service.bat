@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."
set "JAR_RELATIVE_PATH=%~1"
set "SERVICE_NAME=%~2"

if not defined JAR_RELATIVE_PATH (
    echo No JAR path was supplied to the service launcher.
    pause
    exit /b 1
)

set "JAR_PATH=%PROJECT_ROOT%\%JAR_RELATIVE_PATH%"
if not exist "%JAR_PATH%" (
    echo JAR not found: "%JAR_PATH%"
    echo Run scripts\build-jars.bat first.
    pause
    exit /b 1
)

where java >nul 2>nul
if errorlevel 1 (
    echo Java 21 was not found on PATH. Install a JDK and configure PATH.
    pause
    exit /b 1
)

pushd "%PROJECT_ROOT%" || exit /b 1
echo Starting %SERVICE_NAME%...
java -jar "%JAR_PATH%"
set "EXIT_CODE=%ERRORLEVEL%"
popd
exit /b %EXIT_CODE%
