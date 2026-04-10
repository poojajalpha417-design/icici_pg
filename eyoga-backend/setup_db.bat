@echo off
REM ============================================================
REM eYoga Database Setup
REM Usage: setup_db.bat YOUR_MYSQL_PASSWORD
REM ============================================================
set MYSQL=C:\Program Files\MySQL\MySQL Server 9.6\bin\mysql.exe
set PASS=%1

if "%PASS%"=="" (
    echo ERROR: Please provide your MySQL password as argument
    echo Usage: setup_db.bat 24681357
    exit /b 1
)

echo [1/3] Testing MySQL connection...
"%MYSQL%" -u root -p%PASS% -e "SELECT VERSION();" 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Could not connect to MySQL. Check your password.
    exit /b 1
)

echo [2/3] Running schema.sql...
"%MYSQL%" -u root -p%PASS% < "sql\schema.sql" 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: schema.sql failed.
    exit /b 1
)

echo [3/3] Running data.sql...
"%MYSQL%" -u root -p%PASS% < "sql\data.sql" 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: data.sql failed.
    exit /b 1
)

echo.
echo SUCCESS: Database eyoga_db created with portal and plans seed data.
echo You can now update application.yml with password: %PASS%
