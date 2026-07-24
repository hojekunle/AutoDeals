@echo off
setlocal
cd /d "%~dp0"

echo.
echo  AutoDeals — starting frontend + backend...
echo.

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-autodeals.ps1"
set EXITCODE=%ERRORLEVEL%

echo.
if %EXITCODE% NEQ 0 (
  echo  Launcher exited with code %EXITCODE%.
  pause
)
exit /b %EXITCODE%
