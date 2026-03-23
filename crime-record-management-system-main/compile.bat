@echo off
echo ============================================
echo   CRMS - Compiling Project...
echo ============================================

:: Set paths
set LIB=lib\mysql-connector-j-8.3.0.jar
set OUT=build

:: Clean and create build directory
if exist %OUT% rmdir /s /q %OUT%
mkdir %OUT%

:: Compile backend sources
echo [1/2] Compiling Backend...
javac -cp "%LIB%" -d %OUT% backend\src\backend\*.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Backend compilation failed!
    pause
    exit /b 1
)
echo [OK] Backend compiled.

:: Compile frontend sources (depends on backend)
echo [2/2] Compiling Frontend...
javac -cp "%LIB%;%OUT%" -d %OUT% frontend\src\frontend\*.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Frontend compilation failed!
    pause
    exit /b 1
)
echo [OK] Frontend compiled.

echo ============================================
echo   Compilation Successful!
echo ============================================
