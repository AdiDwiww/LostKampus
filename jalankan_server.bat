@echo off
setlocal EnableExtensions
title LOSTCAMPUS API Server Runner
echo ========================================================
echo      MEMULAI SERVER LOSTCAMPUS (LARAVEL API + NGROK)
echo ========================================================
echo.

cd /d "%~dp0"

where php >nul 2>&1
if errorlevel 1 (
    echo [ERROR] PHP tidak ditemukan di PATH. Pastikan PHP sudah terpasang.
    pause
    exit /b 1
)

where ngrok >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Ngrok tidak ditemukan di PATH. Pastikan Ngrok sudah terpasang.
    pause
    exit /b 1
)

echo [1/5] Membersihkan proses port 8000 dan Ngrok lama...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr ":8000 " ^| findstr LISTENING') do (
    taskkill /f /pid %%a >nul 2>&1
)
taskkill /f /im ngrok.exe >nul 2>&1

echo [2/5] Memeriksa .env, vendor, storage link, dan SQLite...
if not exist ".env" if exist ".env.example" (
    copy ".env.example" ".env" >nul
    php artisan key:generate --force
)

if not exist "vendor\autoload.php" (
    echo       Folder vendor belum ada, menjalankan composer install...
    where composer >nul 2>&1
    if errorlevel 1 (
        echo [ERROR] Composer tidak ditemukan di PATH dan folder vendor belum ada.
        pause
        exit /b 1
    )
    call composer install --no-interaction
    if errorlevel 1 (
        echo [ERROR] composer install gagal! Server tidak dijalankan.
        pause
        exit /b 1
    )
)

if not exist "database\database.sqlite" (
    type nul > "database\database.sqlite"
)

if not exist "public\storage" (
    php artisan storage:link
)

echo [3/5] Memastikan migrasi database SQLite terbaru...
php artisan migrate --force
if errorlevel 1 (
    echo [ERROR] Migrasi database gagal! Server tidak dijalankan.
    pause
    exit /b 1
)

echo [4/5] Menyalakan Backend Laravel API (Port 8000)...
start "Laravel API Backend" cmd /k "php artisan serve --host=0.0.0.0 --port=8000"

set /a RETRIES=0
:wait_laravel
netstat -aon | findstr ":8000 " | findstr LISTENING >nul 2>&1
if not errorlevel 1 goto laravel_ready
set /a RETRIES+=1
if %RETRIES% geq 15 (
    echo [ERROR] Laravel tidak merespons di port 8000 dalam 15 detik.
    echo         Cek jendela "Laravel API Backend" untuk detail error.
    pause
    exit /b 1
)
timeout /t 1 /nobreak >nul
goto wait_laravel

:laravel_ready
echo       Backend Laravel aktif di port 8000.

echo [5/5] Menghubungkan Ngrok Tunnel Online...
start "Ngrok Tunnel" cmd /k "ngrok http --domain=temerariously-championlike-lia.ngrok-free.dev http://127.0.0.1:8000"

echo.
echo ========================================================
echo  SERVER API BERHASIL DIJALANKAN!
echo  - Backend Lokal : http://127.0.0.1:8000
echo  - Akses Online  : https://temerariously-championlike-lia.ngrok-free.dev
echo.
echo  Catatan: Jangan tutup 2 jendela hitam (CMD) yang muncul
echo  agar aplikasi Android di HP tetap bisa terhubung ke server.
echo ========================================================
echo.
pause
