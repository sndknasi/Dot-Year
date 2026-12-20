# Dot Year – widget kalender titik setahun (Android)

Satu titik per hari dalam setahun:

- putih = hari yang sudah lewat
- kuning = hari ini
- abu = hari yang belum lewat

Di bawah ada teks sisa hari dan persentase tahun yang sudah berjalan, contoh `13d left · 96%`.

## Cara dapat APK

1. Buat repo baru di GitHub (kosong, boleh private).
2. Upload semua isi folder ini ke repo (termasuk folder `.github`).
3. Buka tab **Actions** dan tunggu workflow "Build APK" selesai (sekitar 3–5 menit).
4. Buka tab **Releases** → rilis **Dot Year (terbaru)** → download `DotYear.apk`.
5. Install di HP. Kalau diminta, izinkan "Install dari sumber tidak dikenal".

## Cara pasang widget

Tekan lama di Home Screen → Widget → Dot Year → Kalender Titik Setahun. Widget bisa di-resize.

## Mengubah warna

Edit konstanta `COLOR_*` di bagian atas
`app/src/main/java/com/example/dotyear/YearDotsWidget.java`, lalu commit.
APK baru akan otomatis ter-build.
Kalau wallpaper-mu terang, ganti `COLOR_BG` ke `0x99000000` agar titik putih tetap terlihat.
