@echo off
rem Start the full JeecgBoot project: MySQL(3307) -> Redis(6379) -> Backend(8080) -> Frontend(3100)
setlocal
cd /d "%~dp0"
echo [1/4] Starting MySQL on 127.0.0.1:3307 ...
start "WDS MySQL 3307" cmd /k "%~dp0wds-local\start-mysql.bat"
timeout /t 4 /nobreak >nul
echo [2/4] Starting Redis on 127.0.0.1:6379 ...
start "WDS Redis 6379" cmd /k "%~dp0start-full-redis.bat"
timeout /t 2 /nobreak >nul
echo [3/4] Starting JeecgBoot backend on http://127.0.0.1:8080/jeecg-boot ...
start "JeecgBoot Backend 8080" cmd /k "%~dp0start-full-backend.bat"
timeout /t 18 /nobreak >nul
echo [4/4] Starting JeecgBoot frontend on http://127.0.0.1:3100 ...
start "JeecgBoot Frontend 3100" cmd /k "%~dp0start-full-frontend.bat"
echo.
echo MySQL   : 127.0.0.1:3307  db=jeecg-boot  root / see WDS_DB_PASSWORD
echo Redis   : 127.0.0.1:6379
echo Backend : http://127.0.0.1:8080/jeecg-boot
echo Frontend: http://127.0.0.1:3100  (admin / 123456)
endlocal
