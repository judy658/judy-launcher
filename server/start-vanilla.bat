@echo off
cd /d "%~dp0"
"..\tools\jdk-25.0.5.1+2\bin\java.exe" -Xmx2G -jar server.jar nogui
pause
