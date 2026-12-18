# NOX World APK Wrapper

Proyek Android WebView ringan untuk membuka NOX World langsung sebagai aplikasi full-screen.

- **URL Utama:** `https://script.google.com/macros/s/AKfycbyTAbJLXlHqGxKINnZU6mqi7qZ3MpQ6uSk4y47S2vumpoIRMnuuxuqMeK97L9qdkj66Aw/exec`
- **Ikon Aplikasi:** Sudah terpasang di semua ukuran (`mipmap-mdpi` s/d `mipmap-xxxhdpi`).
- **Fitur bawaan:**
  - `localStorage` aktif (`nox_perangkat` & auto-login awet lintas restart tunnel)
  - Tombol **Main Sekarang** (`target="_blank"`) tetap terbuka di dalam aplikasi
  - Izin mikrofon otomatis untuk voice chat di *Kucing Seutas Tali* & *Sopir Buta*
  - Dukungan tombol **Back** HP & tema gelap `#090b22`

## Cara Build APK (Gratis lewat GitHub Actions)
1. Buat repository baru di GitHub (misal `nox-world-apk`).
2. Upload seluruh isi zip ini ke repository tersebut (pastikan folder `.github/workflows/build-apk.yml` ikut ter-upload).
3. Buka tab **Actions** → pilih workflow **Build NOX World APK** (otomatis jalan saat push, atau klik **Run workflow**).
4. Setelah hijau (±2 menit), download artifact **`NOXWorld-APK`** → ekstrak → install **`NOXWorld.apk`** di HP!
