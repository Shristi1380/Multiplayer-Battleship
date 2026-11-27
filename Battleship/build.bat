@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 (
  echo Build failed.
  pause
  exit /b 1
)
jar --create --file Battleship.jar --main-class battleship.MainFrame -C out .
echo.
echo Created Battleship.jar
pause
