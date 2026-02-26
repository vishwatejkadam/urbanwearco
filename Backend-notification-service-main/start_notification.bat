@echo off
SET PATH=C:\Program Files\apache-maven-3.9.12\bin;%PATH%
cd /d "C:\Users\DELL\OneDrive\Desktop\E-com\backend-main\backend-main\NotificationService"
echo ============================================
echo Starting Notification Service
echo ============================================
echo.
echo If you see Kafka connection errors, that's OK.
echo The service will still start and register with Eureka.
echo.
echo Wait for: "Started NotificationServiceApplication"
echo.
mvn spring-boot:run
pause
