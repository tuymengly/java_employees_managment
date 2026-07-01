@echo off
if not exist bin\com\employeemgmt\Main.class (
    echo Project not compiled. Running compile.bat first...
    call compile.bat
    if %ERRORLEVEL% NEQ 0 exit /b 1
)
echo Starting Employee Management System...
java -cp "bin;lib\mysql-connector-j.jar" com.employeemgmt.Main