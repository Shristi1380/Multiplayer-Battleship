@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
  echo.
  echo Compilation failed. Check that a JDK is installed and on PATH.
  pause
  exit /b 1
)
java -cp out battleship.MainFrame
