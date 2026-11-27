@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out
javac --release 17 -encoding UTF-8 -d out src\Main.java src\Assembler.java
if errorlevel 1 exit /b 1

if "%~1"=="test" goto test
java -cp out Main %*
exit /b %errorlevel%

:test
java -cp out Main tests\spec.csv out\program.bin --test > out\actual.txt
if errorlevel 1 exit /b 1
fc.exe /L /N tests\expected.txt out\actual.txt
if errorlevel 1 exit /b 1
echo Stage 1 tests passed.