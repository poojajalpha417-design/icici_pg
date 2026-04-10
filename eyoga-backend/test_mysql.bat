@echo off
set MYSQL=C:\Program Files\MySQL\MySQL Server 9.6\bin\mysql.exe
"%MYSQL%" -u root -e "SELECT VERSION();" 2>&1
