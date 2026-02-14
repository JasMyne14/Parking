@echo off
REM Parking Management System - Compilation Script for SQLite

echo ======================================
echo  Parking Management System - Compile (SQLite)
echo ======================================
echo.

REM Step 1: Check for SQLite JDBC Driver
if not exist "lib\sqlite-jdbc-*.jar" (
    echo ERROR: SQLite JDBC Driver JAR not found in lib\ folder!
    echo Please download the latest sqlite-jdbc JAR from Maven Central
    echo and place it in the lib\ folder.
    echo.
    pause
    exit /b 1
)

echo Step 2: Cleaning old class files...
del /s /q src\*.class 2>nul

echo Step 3: Compiling Java files...
cd src

REM Compile using the wildcard for any sqlite-jdbc version in the lib folder
REM This matches your group division: models, vehicles, payment, database, and gui
javac -cp "..\lib\*;." models\*.java vehicles\*.java payment\*.java database\*.java gui\*.java

if %ERRORLEVEL% EQU 0 (
    echo Success! Compilation successful!
    echo.
    echo To run the application, execute run.bat
    echo.
) else (
    echo Failed! Compilation failed with error code %ERRORLEVEL%.
    echo Please check your syntax and imports.
    echo.
)

cd ..
pause
