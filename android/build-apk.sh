#!/usr/bin/env bash
# Build APK native tanpa Gradle: aapt2 -> javac -> d8 -> zipalign -> apksigner
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-$PWD/../.android-sdk}"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
OUT="dist"
BUILD="build"
APK_NAME="Slime-Skyward-Nexora.apk"

for tool in "$BT/aapt2" "$BT/d8" "$BT/zipalign" "$BT/apksigner" "$ANDROID_JAR"; do
  if [ ! -e "$tool" ]; then
    echo "Tidak ditemukan: $tool" >&2
    echo "Pasang JDK 17 + Android SDK (platform 34, build-tools 34.0.0) terlebih dahulu." >&2
    exit 1
  fi
done

rm -rf "$BUILD"
mkdir -p "$BUILD/compiled" "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$OUT"

echo "[1/6] Compile resources..."
"$BT/aapt2" compile --dir res -o "$BUILD/compiled/res.zip"

echo "[2/6] Link manifest + resources + assets game offline..."
ASSETS_ARG=()
if [ -d assets ]; then ASSETS_ARG=(-A assets); fi
"$BT/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java "$BUILD/gen" \
  "${ASSETS_ARG[@]}" \
  -o "$BUILD/unsigned.apk" \
  "$BUILD/compiled/res.zip"

echo "[3/6] Compile Java..."
find src "$BUILD/gen" -name '*.java' > "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$ANDROID_JAR" \
  -d "$BUILD/classes" @"$BUILD/sources.txt"

echo "[4/6] Dex..."
"$BT/d8" --lib "$ANDROID_JAR" --min-api 24 \
  --output "$BUILD/dex" $(find "$BUILD/classes" -name '*.class')

echo "[5/6] Package + zipalign..."
(cd "$BUILD/dex" && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 "$BUILD/unsigned.apk" "$BUILD/aligned.apk"

echo "[6/6] Sign..."
KEYSTORE="debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -keystore "$KEYSTORE" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Nexora Games,O=Nexora Games,C=ID" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass pass:android \
  --key-pass pass:android --out "$OUT/$APK_NAME" "$BUILD/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/$APK_NAME"

echo "SELESAI: $OUT/$APK_NAME"
ls -lh "$OUT/$APK_NAME"
