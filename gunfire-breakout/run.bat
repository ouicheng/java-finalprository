@echo off
setlocal
cd /d "%~dp0"

if not exist build\GunfireBreakout.jar (
    call build.bat
    if errorlevel 1 exit /b 1
)

java -jar build\GunfireBreakout.jar
