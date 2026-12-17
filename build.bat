@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac --release 11 -encoding UTF-8 -d out src\*.java
if errorlevel 1 exit /b 1
jar cfe CareDesk.jar Main -C out .
if errorlevel 1 exit /b 1
echo Build complete: CareDesk.jar
