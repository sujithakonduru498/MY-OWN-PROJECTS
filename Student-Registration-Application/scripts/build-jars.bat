@echo off
setlocal
set "PROJECT_ROOT=%~dp0.."

where mvn >nul 2>nul
if errorlevel 1 (
    echo Maven was not found on PATH. Install Maven 3.9+ or add it to PATH.
    pause
    exit /b 1
)

pushd "%PROJECT_ROOT%" || exit /b 1
call mvn clean package
if errorlevel 1 (
    echo Build failed. Review the Maven output above.
    popd
    pause
    exit /b 1
)

echo.
echo JAR build completed. Service JARs are under each module's target folder.
popd
exit /b 0
