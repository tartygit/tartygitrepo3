@echo off
echo Building Software Development Document Environment...
call mvn clean package -DskipTests
if %ERRORLEVEL% NEQ 0 (
    echo Build failed with error code %ERRORLEVEL%
    exit /b %ERRORLEVEL%
)
echo Build completed successfully. Artifact created in target/software-development-document-environment-1.0.0-SNAPSHOT.jar
