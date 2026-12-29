@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."

if not exist "%PROJECT_ROOT%\services\auth-user-service\target\auth-user-service-0.1.0-SNAPSHOT.jar" (
    echo auth-user-service JAR is missing. Run scripts\build-jars.bat first.
    pause
    exit /b 1
)

cd /d "%PROJECT_ROOT%"
java -jar "%PROJECT_ROOT%\services\auth-user-service\target\auth-user-service-0.1.0-SNAPSHOT.jar"
pause
