@echo off
chcp 65001 >nul
set MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe
set DB=medicinal_plant_db
set USER=root
set PASS=74521*zzr

echo Importing data...
"%MYSQL_BIN%" -u %USER% -p%PASS% %DB% < "C:\Users\23816\medicinal-plant-system\docs\full_data.sql"
if %ERRORLEVEL% EQU 0 (
    echo Import completed successfully!
) else (
    echo Import failed with error code: %ERRORLEVEL%
)
pause
