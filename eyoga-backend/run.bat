@echo off
REM ============================================================
REM eYoga Backend — Build and Run
REM Run this AFTER setup_db.bat and updating application.yml
REM ============================================================
echo [1/2] Building project (skipping tests)...
call mvn clean install -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven build failed. Check errors above.
    exit /b 1
)

echo [2/2] Starting Spring Boot server on port 8080...
call mvn spring-boot:run
