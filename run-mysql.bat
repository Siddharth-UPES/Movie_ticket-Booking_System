@echo off
setlocal
cd /d "%~dp0"

set "MVN=.maven\apache-maven-3.9.9\bin\mvn.cmd"
if exist "%MVN%" (
  call "%MVN%" "-Dspring-boot.run.profiles=mysql" spring-boot:run
) else (
  mvn "-Dspring-boot.run.profiles=mysql" spring-boot:run
)
