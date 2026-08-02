@echo off
rem ============================================
rem  一键启动：先启动 MySQL（如未运行），再启动商城应用
rem  用法：双击 run.cmd
rem ============================================
cd /d D:\work\0802\0802-2
call D:\MySQL\start-mysql.cmd
echo.
echo 启动商城应用（访问 http://localhost:8080）...
"D:\jdk25\jdk-25.0.2\bin\java" -jar target\simple-mall-0.0.1-SNAPSHOT.jar
