@echo off
where gradle >nul 2>&1
if %errorlevel%==0 (
  gradle %*
) else (
  echo Gradle wrapper not found and system "gradle" is not installed.
  echo Please install Gradle or run "gradle wrapper" on a machine with Gradle to generate the wrapper files.
  exit /B 1
)
