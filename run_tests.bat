@echo off
echo Running JUnit Tests for Software Development Document Environment...
call mvn test
if %ERRORLEVEL% NEQ 0 (
    echo JUnit tests failed with error code %ERRORLEVEL%
    exit /b %ERRORLEVEL%
)
echo All JUnit tests passed successfully!
