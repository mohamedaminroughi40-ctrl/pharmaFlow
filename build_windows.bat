@echo off
setlocal
cd /d "%~dp0"

set APP_NAME=PharmaFlow
set JAR_NAME=pharmaflow
if "%APP_VERSION%"=="" set APP_VERSION=1.0.0
set MAIN_CLASS=pharmaflow.Main
set MYSQL_JAR=lib\mysql-connector-j-26.10.0.jar
set MODULES=java.base,java.desktop,java.sql,java.naming,java.management,java.security.jgss,jdk.unsupported

if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes build\input build\output dist

dir /s /b src\*.java > build\raw.txt
powershell -NoProfile -Command "Get-Content build\raw.txt | ForEach-Object { '\"' + ($_ -replace '\\','/') + '\"' } | Set-Content -Encoding ascii build\sources.txt"
javac -encoding UTF-8 -d build\classes -cp %MYSQL_JAR% @build\sources.txt || exit /b 1

jar --create --file build\input\%JAR_NAME%.jar --main-class %MAIN_CLASS% -C build\classes . || exit /b 1
copy %MYSQL_JAR% build\input\ >nul

jlink --add-modules %MODULES% --output build\runtime --strip-debug --no-header-files --no-man-pages || exit /b 1

jpackage --type app-image --input build\input --main-jar %JAR_NAME%.jar ^
  --name %APP_NAME% --app-version %APP_VERSION% --runtime-image build\runtime ^
  --app-content SQL --app-content README.md --dest build\output || exit /b 1

powershell -NoProfile -Command "Compress-Archive -Path build\output\%APP_NAME% -DestinationPath dist\%APP_NAME%-%APP_VERSION%-windows.zip"
echo Done: dist\%APP_NAME%-%APP_VERSION%-windows.zip
