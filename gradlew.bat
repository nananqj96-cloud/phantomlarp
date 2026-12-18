@echo off
setlocal
set ROOT=%~dp0
call "%ROOT%tools\prepare-ledger-live.bat"
if errorlevel 1 exit /b %errorlevel%
call "%ROOT%vendor\ledger-live\apps\ledger-live-mobile\android\gradlew.bat" %*
exit /b %errorlevel%
