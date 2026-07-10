@echo off
echo Setting up MySQL for remote access from other laptops...
echo.

set MYSQL=C:\xampp\mysql\bin\mysql.exe

if not exist "%MYSQL%" (
    echo ERROR: XAMPP MySQL not found at C:\xampp\mysql\bin\mysql.exe
    pause
    exit /b 1
)

echo [1/3] Granting remote access to database employees_java_swing...
"%MYSQL%" -u root -e "CREATE USER IF NOT EXISTS 'root'@'%%' IDENTIFIED BY ''; GRANT ALL PRIVILEGES ON employees_java_swing.* TO 'root'@'%%'; FLUSH PRIVILEGES;"

echo [2/3] Opening Windows Firewall port 3306...
netsh advfirewall firewall add rule name="MySQL XAMPP Remote" dir=in action=allow protocol=TCP localport=3306 >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo Firewall rule added.
) else (
    echo Could not add firewall rule automatically. Add TCP port 3306 manually in Windows Firewall.
)

echo [3/3] Restarting MySQL...
call C:\xampp\mysql_stop.bat >nul 2>&1
timeout /t 2 /nobreak >nul
call C:\xampp\mysql_start.bat >nul 2>&1

echo.
echo Done! Other laptops should use this in config/database.properties:
echo   db.host=10.1.112.174
echo.
echo Make sure XAMPP MySQL stays running on this laptop.
pause