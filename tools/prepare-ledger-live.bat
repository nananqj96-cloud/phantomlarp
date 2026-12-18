@echo off
setlocal
set ROOT=%~dp0..
set LEDGER=%ROOT%\vendor\ledger-live
set PATCH=%ROOT%\patches\ledger-live-mobile.patch
if not exist "%LEDGER%\apps\ledger-live-mobile\package.json" (
  echo Ledger Live submodule is missing. Run: git submodule update --init --recursive 1>&2
  exit /b 1
)
if not exist "%LEDGER%\apps\ledger-live-mobile\src\mvvm\features\Portfolio\components\DemoPortfolioSection.tsx" (
  git -C "%LEDGER%" apply --unidiff-zero "%PATCH%"
  if errorlevel 1 exit /b %errorlevel%
)
exit /b 0
