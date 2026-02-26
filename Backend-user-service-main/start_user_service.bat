@echo off
SET PATH=C:\Program Files\apache-maven-3.9.12\bin;%PATH%
cd /d "C:\Users\DELL\OneDrive\Desktop\E-com\backend-main\backend-main\user-service"
echo ============================================
echo Starting User Service
echo ============================================
echo.
echo Wait for: "Started UserServiceApplication"
echo.
mvn spring-boot:run
pause
