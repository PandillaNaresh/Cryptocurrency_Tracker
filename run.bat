@echo off
echo ===================================================
echo  Starting Cryptocurrency Tracker (All-in-One)...
echo  No MySQL setup or separate frontend server needed!
echo ===================================================
echo.

cd /d "%~dp0backend"

REM If JAR is already built, run it directly (fast start!)
if exist "target\crypto-tracker-backend-1.0.0.jar" (
    echo Opening http://localhost:8080 in your browser...
    start "" cmd /c "timeout /t 4 >nul && start http://localhost:8080"
    java -jar "target\crypto-tracker-backend-1.0.0.jar"
    goto :end
)

REM Otherwise build and run with Maven
where mvn >nul 2>nul
if %errorlevel%==0 (
    echo Building and starting with Maven...
    start "" cmd /c "timeout /t 12 >nul && start http://localhost:8080"
    mvn spring-boot:run
) else (
    echo Maven (mvn) not found in PATH.
    echo Open the "backend" folder in Eclipse (Run As -^> Spring Boot App)
    echo or install Maven, then double-click run.bat again.
    pause
)

:end
