@echo off
SET PATH=C:\Program Files\apache-maven-3.9.12\bin;%PATH%
cd /d "C:\Users\DELL\OneDrive\Desktop\E-com\backend-main\backend-main\eureka-server\eureka-server"
echo Starting Eureka Server...
echo Maven Path: C:\Program Files\apache-maven-3.9.12\bin
echo.
mvn spring-boot:run
pause
