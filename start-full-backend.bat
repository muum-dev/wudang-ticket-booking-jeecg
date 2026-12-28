@echo off
rem Start the full JeecgBoot backend (3.9.6) on http://127.0.0.1:8080/jeecg-boot
setlocal
cd /d "%~dp0jeecg-boot"
set "JAR=jeecg-module-system\jeecg-system-start\target\jeecg-system-start-3.9.6.jar"
if not exist "%JAR%" (
  echo [ERROR] "%JAR%" not found.
  echo Build first: mvn -DskipTests clean package -pl jeecg-module-system/jeecg-system-start -am
  pause
  exit /b 1
)
java -jar "%JAR%"
endlocal
