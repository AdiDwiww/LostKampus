# TemuUNRIAndroid (LOSTCAMPUS v2.0)

Proyek lengkap **LOSTCAMPUS (TemuUNRI)** yang sudah dirapikan dan ditingkatkan:
- **Backend (`/` root)**: Laravel REST API + SQLite (tanpa file web/Blade/Vite/Node.js yang tidak terpakai).
- **Aplikasi Android (`android-app/`)**: Native Kotlin (Material + ViewBinding + Liquid Glass Light & Dark + OpenStreetMap Share Lokasi → Rute Google Maps + Notifikasi Banner & Badge Chat).

## Ringkasan Pembaruan v2.0
1. **Share Lokasi di Chat (OpenStreetMap → Rute Google Maps)**:
   - Tombol pin lokasi di samping kolom ketik chat membuka **LocationPickerActivity** berbasis OpenStreetMap (gratis, tanpa API Key Google Cloud) + tombol GPS **Lokasi Saya** + input label tempat.
   - Lokasi terkirim sebagai kartu peta di chat; saat ditekan langsung membuka **Google Maps** mode rute/navigasi.
2. **Desain Ulang UI/UX Liquid Glass (Auto Light & Dark)**:
   - Mendukung mode terang & gelap otomatis (`values/` + `values-night/`) dengan permukaan kaca buram (*translucent glass*), border spekular tipis, floating glass bottom navigation dock, dan kontras tipografi bersih.
3. **Notifikasi & Animasi Chat Masuk**:
   - Polling ringan ke `GET /api/conversations/unread-summary`.
   - Menampilkan **banner notifikasi Liquid Glass meluncur di atas layar**, **Android Heads-Up Notification**, **badge angka merah (`1`, `2`, `3`, ...)** beranimasi di ikon Pesan, dan **animasi masuk bubble chat**.
4. **Proyek Bersih Tanpa File Sampah**:
   - Membuang tampilan web Laravel, `node_modules/`, `vite.config.js`, `tailwind.config.js`, folder kosong `TemuUNRI/`, serta cache `.idea/`, `.gradle/`, `.kotlin/`, dan `app/build/`.

## Cara Menjalankan
### 1. Backend Laravel API
1. Jalankan sekali jika folder `vendor/` belum ada:
   ```powershell
   composer install
   php artisan storage:link
   ```
2. Klik dua kali `jalankan_server.bat` (otomatis menjalankan `php artisan migrate --force`, server Laravel port 8000, dan Ngrok tunnel kamu).

### 2. Aplikasi Android (`android-app/`)
1. Buka folder `android-app` di **Android Studio**.
2. Lakukan **Gradle Sync** (otomatis mengunduh `osmdroid-android` & `play-services-location`).
3. Jalankan ke emulator atau HP fisik via tombol **Run**.
