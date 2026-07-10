@echo off
echo Compiling Employee Management System...
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -cp lib\mysql-connector-j.jar -sourcepath src src\com\employeemgmt\Main.java src\com\employeemgmt\AppNavigator.java src\com\employeemgmt\Bootstrap.java src\com\employeemgmt\model\*.java src\com\employeemgmt\database\*.java src\com\employeemgmt\ui\*.java src\com\employeemgmt\ui\event\*.java
if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
) else (
    echo Compilation failed.
    exit /b 1
)