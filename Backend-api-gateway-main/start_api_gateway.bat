@echo off
SET PATH=C:\Program Files\apache-maven-3.9.12\bin;%PATH%
cd /d "C:\Users\DELL\OneDrive\Desktop\E-com\backend-main\backend-main\api-gateway"
echo ============================================
echo Starting API Gateway
echo ============================================
echo.
echo Wait for: "Started ApiGatewayApplication"
echo.
mvn spring-boot:run
pause
