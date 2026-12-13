@echo off
setlocal
cd /d "%~dp0"

REM ---- Config ---------------------------------------------------------------
set "APP_NAME=PharmaFlow"
set "JAR_NAME=pharmaflow"
if "%APP_VERSION%"=="" set "APP_VERSION=1.0.0"
set "MAIN_CLASS=pharmaflow.Main"
set "MYSQL_JAR=lib\mysql-connector-j-26.10.0.jar"
set "MODULES=java.base,java.desktop,java.sql,java.naming,java.management,java.security.jgss,jdk.unsupported"
REM ---------------------------------------------------------------------------

if not exist "%MYSQL_JAR%" (
    echo ERROR: MySQL driver JAR not found at "%MYSQL_JAR%"
    exit /b 1
)

for %%F in ("%MYSQL_JAR%") do set "MYSQL_JAR_NAME=%%~nxF"

echo ^>^>^> Cleaning...
if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes build\input build\output dist

echo ^>^>^> Compiling...
dir /s /b src\*.java > build\raw.txt || exit /b 1
powershell -NoProfile -Command "$q=[char]34; $lines = @(Get-Content build\raw.txt | ForEach-Object { $q + ($_ -replace '\\','/') + $q }); [IO.File]::WriteAllLines((Join-Path $PWD 'build\sources.txt'), [string[]]$lines)" || exit /b 1
javac -encoding UTF-8 -d build\classes -cp "%MYSQL_JAR%" @build\sources.txt || exit /b 1

echo ^>^>^> Packaging runnable JAR...
(
echo Manifest-Version: 1.0
echo Main-Class: %MAIN_CLASS%
echo Class-Path: %MYSQL_JAR_NAME%
) > build\MANIFEST.MF

jar --create --file "build\input\%JAR_NAME%.jar" --manifest build\MANIFEST.MF -C build\classes . || exit /b 1
copy "%MYSQL_JAR%" build\input\ >nul || exit /b 1

echo ^>^>^> Creating minimal runtime with jlink...
jlink ^
  --add-modules "%MODULES%" ^
  --output build\runtime ^
  --strip-debug ^
  --no-header-files ^
  --no-man-pages || exit /b 1

echo ^>^>^> Building app-image with jpackage...
jpackage ^
  --type app-image ^
  --input build\input ^
  --main-jar "%JAR_NAME%.jar" ^
  --main-class "%MAIN_CLASS%" ^
  --name "%APP_NAME%" ^
  --app-version "%APP_VERSION%" ^
  --runtime-image build\runtime ^
  --app-content SQL ^
  --app-content README.md ^
  --dest build\output || exit /b 1

echo ^>^>^> Archiving...
powershell -NoProfile -Command "Compress-Archive -Force -Path 'build\output\%APP_NAME%' -DestinationPath 'dist\%APP_NAME%-%APP_VERSION%-windows.zip'" || exit /b 1

echo.
echo ^>^>^> Done!
echo     Run: build\output\%APP_NAME%\%APP_NAME%.exe
echo     Zip: dist\%APP_NAME%-%APP_VERSION%-windows.zip
endlocal
