@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [ERROR] JDK not found. Please install JDK 17 or newer.
    exit /b 1
)

if exist out rmdir /s /q out
mkdir out

(for /r "src\main\java" %%F in (*.java) do (
    set "SOURCE=%%~fF"
    set "SOURCE=!SOURCE:\=/!"
    echo "!SOURCE!"
)) > "out\sources.txt"

javac --release 17 -encoding UTF-8 -d out @out\sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)
del "out\sources.txt" >nul 2>nul

if exist build rmdir /s /q build
mkdir build
jar --create --file build\GunfireBreakout.jar --main-class com.gunfire.Main -C out .
if errorlevel 1 (
    echo [ERROR] Failed to create the jar file.
    exit /b 1
)

echo Build complete: build\GunfireBreakout.jar
exit /b 0
