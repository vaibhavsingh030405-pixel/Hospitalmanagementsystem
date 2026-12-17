@echo off
cd /d "%~dp0"
if not exist test-out mkdir test-out
javac --release 11 -encoding UTF-8 -d test-out src\*.java tests\*.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp test-out HospitalServiceTest
if errorlevel 1 exit /b 1
