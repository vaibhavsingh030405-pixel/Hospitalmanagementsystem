@echo off
cd /d "%~dp0"
java -jar CareDesk.jar %*
if errorlevel 1 pause
