@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."

where java >nul 2>nul
if errorlevel 1 (
    echo Java 21 was not found on PATH. Install a JDK and configure PATH.
    pause
    exit /b 1
)

if not exist "%PROJECT_ROOT%\services\admissions-service\target\admissions-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\services\assessment-service\target\assessment-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\services\placement-fee-service\target\placement-fee-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\services\transport-service\target\transport-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\services\academic-service\target\academic-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\services\progress-service\target\progress-service-0.1.0-SNAPSHOT.jar" goto :missing_jars
if not exist "%PROJECT_ROOT%\gateway\target\api-gateway-0.1.0-SNAPSHOT.jar" goto :missing_jars

start "Admissions Service" "%~dp0run-admissions-service.bat"
start "Assessment Service" "%~dp0run-assessment-service.bat"
start "Placement and Fee Service" "%~dp0run-placement-fee-service.bat"
start "Transport Service" "%~dp0run-transport-service.bat"
start "Academic Service" "%~dp0run-academic-service.bat"
start "Progress Service" "%~dp0run-progress-service.bat"
start "API Gateway" "%~dp0run-api-gateway.bat"
start "Frontend Static Server" "%~dp0run-frontend.bat"

echo All service and frontend consoles were started.
echo Wait for startup to finish, then open http://localhost:5500.
echo Keep the service windows open while using the application.
pause
exit /b 0

:missing_jars
echo One or more service JARs are missing. Run scripts\build-jars.bat first.
pause
exit /b 1
