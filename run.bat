@echo off
rem Compiles everything and starts SDAMS. Needs a JDK (javac) 17 or newer.
rem The data files are read from the data folder next to src.
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt
  exit /b 1
)
del sources.txt
java -cp out sdams.Main
