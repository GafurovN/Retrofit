@echo off
setlocal
set "PROJECT_DIR=%~dp0"
powershell -NoProfile -File "%PROJECT_DIR%gradle\bootstrap.ps1"
if errorlevel 1 exit /b 1
if not defined GRADLE_USER_HOME set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
call "%GRADLE_USER_HOME%\retrofitlab-bootstrap\gradle-8.9\bin\gradle.bat" -p "%PROJECT_DIR%." %*
exit /b %errorlevel%
