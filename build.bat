@echo off
setlocal
cd /d "%~dp0"

if exist out rmdir /s /q out
mkdir out

powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $files = Get-ChildItem -Path 'src' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }; & javac -encoding UTF-8 -cp 'lib/*' -d 'out' $files"
if errorlevel 1 (
    echo.
    echo COMPILE GAGAL
    exit /b 1
)

echo COMPILE OK
echo.
java -cp "out;lib/*" sinarmart.test.UjiOtomatis
