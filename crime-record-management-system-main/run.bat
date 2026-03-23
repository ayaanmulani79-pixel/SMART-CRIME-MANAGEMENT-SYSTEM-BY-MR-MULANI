@echo off
echo ============================================
echo   CRMS - Crime Record Management System
echo   Starting Application...
echo ============================================

:: Set paths
set LIB=lib\mysql-connector-j-8.3.0.jar
set OUT=build

:: Check if compiled
if not exist %OUT%\frontend\CRMSApp.class (
    echo [INFO] Project not compiled. Compiling first...
    call compile.bat
)

:: Run the application
echo [INFO] Launching CRMS...
java -cp "%LIB%;%OUT%" frontend.CRMSApp

pause
