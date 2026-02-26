@echo off
SET PATH=C:\Program Files\apache-maven-3.9.12\bin;%PATH%
cd /d "C:\Users\DELL\OneDrive\Desktop\E-com\backend-main\backend-main\NotificationService"

echo ========================================
echo Rebuilding Notification Service
echo ========================================

echo.
echo Cleaning and building...
mvn clean package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build successful!
echo ========================================
echo.
echo Starting Notification Service on port 8190...
echo.

java -jar target\NotificationService-0.0.1-SNAPSHOT.jar

pause
