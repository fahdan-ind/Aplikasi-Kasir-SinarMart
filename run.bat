@echo off
cd /d "%~dp0"

rem Selalu kompilasi ulang agar perubahan kode (mis. hak akses peran)
rem tidak tertinggal di folder out/ yang lama.
call build.bat
if errorlevel 1 exit /b 1

java -cp "out;lib/*" sinarmart.app.KasirApp
