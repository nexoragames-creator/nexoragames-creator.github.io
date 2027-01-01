# Slime Skyward — Nexora Games

Halaman hosting unduhan **Slime Skyward APK** (Android native) oleh Nexora Games.

- 🌐 Halaman unduhan: https://nexoragames-creator.github.io/
- 🎮 Game asli (web): https://tesaguridesu.com/games/slime-skyward/?lang=en

## Tentang aplikasi

- Package: `com.nexoragames.slimeskyward` • Versi 1.1 Offline
- Minimal Android 7.0 (API 24), fullscreen portrait
- **Offline total**: seluruh aset game dibundel di dalam APK dan aplikasi
  tidak meminta izin internet, sehingga single player bisa dimainkan
  tanpa koneksi sama sekali setelah terinstal
- Menu sosmed premium di pojok kanan atas: tombol bintang emas kecil yang
  membuka TikTok, YouTube, Website, dan Telegram Nexora Games, lalu menutup
  otomatis agar tidak menghalangi permainan

> Status: APK versi offline total sedang disiapkan. Tombol unduh di halaman
> utama akan aktif begitu berkas APK final diunggah ke repo ini.

## Sosial media Nexora Games

- TikTok: https://www.tiktok.com/@nexora_games2026
- YouTube: https://youtube.com/@nexora_games2026
- Website: https://tap-apks1.github.io/
- Telegram: https://t.me/nexora_games2026

## Source code

Folder `android/` berisi source aplikasi (Java native + WebView lokal).
Aset game ditempatkan di `android/assets/game/` saat build final.
Build ulang dengan JDK 17 dan Android SDK 34:

```bash
cd android
export ANDROID_HOME=/path/ke/android-sdk
./build-apk.sh
```

Ikon launcher dibuat oleh `android/make_icon.py` (Pillow).
