@echo off
setlocal
cd /d "%~dp0"

if not defined PORT set "PORT=8080"

netstat -ano | findstr ":%PORT% " | findstr "LISTENING" >nul
if not errorlevel 1 (
  echo.
  echo Port %PORT% is already in use.
  echo An application may already be running at http://localhost:%PORT%/.
  echo Stop the existing server with Ctrl+C, or set a different PORT.
  echo Example: set PORT=9090 ^& run.bat
  exit /b 1
)

set "MVN=.maven\apache-maven-3.9.9\bin\mvn.cmd"
if exist "%MVN%" (
  call "%MVN%" "-Dspring-boot.run.profiles=h2" spring-boot:run
) else (
  mvn "-Dspring-boot.run.profiles=h2" spring-boot:run
)
