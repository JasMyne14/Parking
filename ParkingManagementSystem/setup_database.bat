@echo off
REM SQLite Database Setup Script for Windows

echo ======================================
echo  SQLite Database Setup
echo ======================================
echo.

set DB_FILE=parking_management.db
set SCHEMA_FILE=database\schema_sqlite.sql

REM Check if schema file exists
if not exist "%SCHEMA_FILE%" (
    echo ERROR: Schema file not found: %SCHEMA_FILE%
    pause
    exit /b 1
)

REM Remove old database if exists
if exist "%DB_FILE%" (
    echo Removing old database...
    del "%DB_FILE%"
)

echo Creating new SQLite database: %DB_FILE%
echo.

REM Create database and run schema
sqlite3 %DB_FILE% < %SCHEMA_FILE%

if %ERRORLEVEL% EQU 0 (
    echo Success! Database created successfully!
    echo Success! 50 parking spots inserted
    echo.
    echo Database file: %DB_FILE%
    echo.
    echo Setup complete! You can now run the application.
) else (
    echo Failed! Database setup failed!
)

echo.
pause
