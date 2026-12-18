@echo off
cd /d "%~dp0"
if not exist "launcher\JudycraftLauncher.jar" (
  echo Launcher bulunamadi: launcher\JudycraftLauncher.jar
  pause
  exit /b 1
)
start "" "%~dp0tools\jdk-25.0.5.1+2\bin\javaw.exe" -jar "%~dp0launcher\JudycraftLauncher.jar"
