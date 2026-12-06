# Nusav

Browser Android dengan DevTools bawaan. Dibuat dengan Kotlin, Jetpack Compose (Material 3), dan TypeScript untuk skrip DevTools.

Developer: Hanz Dev Official
Telegram: https://t.me/hanzdevoffc
Dukung: https://saweria.co/hanzreally

## Fitur

- Multi-tab, bookmark, dan riwayat
- DevTools: Elements, Console, Network, Storage, dan Performance
- Scraper, ekstraksi form, dan data terstruktur
- Screenshot halaman
- Tema gelap Material 3 dengan warna dari logo
- Cek pembaruan lewat GitHub Releases (menu Tools, lalu About)

## Build

Build dijalankan manual dari GitHub Actions lewat workflow "Build Nusav Release APK". Hasilnya berupa APK release yang juga dipublikasikan di GitHub Releases.

Untuk build lokal:

    ./gradlew assembleRelease

Persyaratan: JDK 17, Android SDK dengan NDK 26.2.11394342 dan CMake 3.22.1.

Untuk menjaga tanda tangan APK tetap sama antar rilis (agar pembaruan bisa dipasang di atas versi lama), simpan keystore sebagai secret `RELEASE_KEYSTORE_BASE64` di repository.
