@echo off
title Library Management System
cd /d "%~dp0"

echo ================================
echo  Library Management System
echo  Simpsons Rule - ECCI/ECSI 3205
echo ================================
echo.
echo Starting application...
echo Make sure XAMPP MySQL is running!
echo.

start javaw -cp "out;lib\mysql-connector-j-9.7.0.jar;src\main\resources" com.lms.App

echo LMS launched successfully!
timeout /t 3 >nul
exit
