@echo off
cd /d "%~dp0"

if not exist data (
    echo Tidak ada folder data. Aplikasi masih bersih.
    exit /b 0
)

choice /C YN /M "Hapus semua data lokal (barang, transaksi, antrean, struk)"
if errorlevel 2 exit /b 0

rmdir /s /q data
echo Data lokal dihapus. Barang contoh akan dibuat ulang saat aplikasi dijalankan.
