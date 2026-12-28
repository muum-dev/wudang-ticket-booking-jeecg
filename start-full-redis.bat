@echo off
rem Start local Redis 6379 for the full JeecgBoot project
cd /d "%~dp0wds-local\redis"
redis-server.exe redis.windows.conf --port 6379
