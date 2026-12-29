@echo off
cd /d "%~dp0"
call gradlew.bat build
echo.
echo If it says BUILD SUCCESSFUL, your mod is build\libs\practiceclient-1.0.0.jar
pause
