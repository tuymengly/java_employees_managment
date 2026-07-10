@echo off
echo Creating employees_java_swing database with SHORT sample data (4 employees)...
echo.

set MYSQL=C:\xampp\mysql\bin\mysql.exe

if not exist "%MYSQL%" (
    echo ERROR: XAMPP MySQL not found at C:\xampp\mysql\bin\mysql.exe
    pause
    exit /b 1
)

"%MYSQL%" -u root < database\setup.sql
if %ERRORLEVEL% NEQ 0 (
    echo setup.sql failed.
    pause
    exit /b 1
)

"%MYSQL%" -u root < database\seed_short.sql
if %ERRORLEVEL% NEQ 0 (
    echo seed_short.sql failed.
    pause
    exit /b 1
)

"%MYSQL%" -u root < database\seed_short_attendance.sql
if %ERRORLEVEL% NEQ 0 (
    echo seed_short_attendance.sql failed.
    pause
    exit /b 1
)

echo.
echo Done! Short data loaded:
echo   4 employees
echo   3 days attendance
echo.
echo Login: mengly / mengly123
echo.
pause