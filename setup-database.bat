@echo off
echo Creating employees_java_swing database with staff + staff_details tables...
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

"%MYSQL%" -u root < database\staff_details_setup.sql
if %ERRORLEVEL% NEQ 0 (
    echo staff_details_setup.sql failed.
    pause
    exit /b 1
)

"%MYSQL%" -u root < database\seed_cv_staff.sql
if %ERRORLEVEL% NEQ 0 (
    echo seed_cv_staff.sql failed.
    pause
    exit /b 1
)

"%MYSQL%" -u root < database\seed_attendance.sql
if %ERRORLEVEL% NEQ 0 (
    echo seed_attendance.sql failed.
    pause
    exit /b 1
)

echo.
echo Done! Open phpMyAdmin:
echo   http://localhost/phpmyadmin/index.php?route=/database/structure^&db=employees_java_swing
echo.
echo Tables:
echo   staff         - basic employee list (one row per employee)
echo   staff_details - full profile for each employee (linked by staff_id)
echo.
pause