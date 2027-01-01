# Slime Skyward — Nexora Games

Halaman hosting unduhan **Slime Skyward APK** (Android native WebView)
oleh Nexora Games. APK siap diunduh langsung dari halaman utama.

- 🌐 Unduh APK: https://nexoragames-creator.github.io/
- 🎮 Game asli (web): https://tesaguridesu.com/games/slime-skyward/?lang=en

## Tentang aplikasi

- Package: `com.nexoragames.slimeskyward` • Versi 1.0 • 89 KB
- Minimal Android 7.0 (API 24), fullscreen portrait, single player
- Menu sosmed premium di pojok kanan atas: tombol bintang emas kecil yang
  membuka TikTok, YouTube, Website, dan Telegram Nexora Games, lalu menutup
  otomatis agar tidak menghalangi permainan
- SHA-256 APK: `22de6305d687c769ac559aff724df8809f2ae93dd6a551f9e9dca853a89f75f9`

Berkas `Slime-Skyward-Nexora.apk.b64.txt` adalah APK yang disimpan dalam
format base64; tombol unduh di halaman utama merakitnya kembali menjadi
`Slime-Skyward-Nexora.apk` langsung di browser.

## Sosial media Nexora Games

- TikTok: https://www.tiktok.com/@nexora_games2026
- YouTube: https://youtube.com/@nexora_games2026
- Website: https://tap-apks1.github.io/
- Telegram: https://t.me/nexora_games2026

## Source code

Folder `android/` berisi source aplikasi (Java native + WebView).
Build ulang dengan JDK 17 dan Android SDK 34:

```bash
cd android
export ANDROID_HOME=/path/ke/android-sdk
./build-apk.sh
```

Ikon launcher dibuat oleh `android/make_icon.py` (Pillow).
