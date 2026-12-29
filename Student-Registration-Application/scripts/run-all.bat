@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."

where java >nul 2>nul
if errorlevel 1 (
    echo Java 21 was not found on PATH. Install a JDK and configure PATH.
    pause
    exit /b 1
)

where wt.exe >nul 2>nul
if errorlevel 1 (
    echo Windows Terminal was not found on PATH. Install Windows Terminal to launch services in tabs.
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
if not exist "%PROJECT_ROOT%\services\auth-user-service\target\auth-user-service-0.1.0-SNAPSHOT.jar" goto :missing_jars

wt.exe new-tab --title "Auth/User Service" cmd.exe /k call "%~dp0run-auth-user-service.bat"
wt.exe -w 0 new-tab --title "Admissions Service" cmd.exe /k call "%~dp0run-admissions-service.bat"
wt.exe -w 0 new-tab --title "Assessment Service" cmd.exe /k call "%~dp0run-assessment-service.bat"
wt.exe -w 0 new-tab --title "Placement and Fee Service" cmd.exe /k call "%~dp0run-placement-fee-service.bat"
wt.exe -w 0 new-tab --title "Transport Service" cmd.exe /k call "%~dp0run-transport-service.bat"
wt.exe -w 0 new-tab --title "Academic Service" cmd.exe /k call "%~dp0run-academic-service.bat"
wt.exe -w 0 new-tab --title "Progress Service" cmd.exe /k call "%~dp0run-progress-service.bat"
wt.exe -w 0 new-tab --title "API Gateway" cmd.exe /k call "%~dp0run-api-gateway.bat"
wt.exe -w 0 new-tab --title "Frontend Static Server" cmd.exe /k call "%~dp0run-frontend.bat"

echo All service and frontend tabs were opened in Windows Terminal.
echo Wait for startup to finish, then open http://localhost:5500.
echo Keep the service tabs open while using the application.
pause
exit /b 0

:missing_jars
echo One or more service JARs are missing. Run scripts\build-jars.bat first.
pause
exit /b 1
