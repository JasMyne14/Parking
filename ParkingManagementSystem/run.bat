@echo off
echo ======================================
echo  Parking Management System - Run
echo ======================================
echo.

:: 1. Force the working directory to be the root folder
cd /d "%~dp0"

:: 2. Run the program from the root
:: -cp "lib\*;src" tells Java to look in 'lib' for jars and 'src' for your .class files
echo Starting Parking Management System...
java -cp "lib\*;src" gui.MainWindow

pause