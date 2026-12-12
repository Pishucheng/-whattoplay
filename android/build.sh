#!/usr/bin/env bash
# 构建「这把玩什么阵容」APK：一个 WebView 壳 + 内嵌离线网页
# 依赖：JDK 17+、Android SDK（build-tools 34.0.0、platforms/android-34）
set -e

SDK="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
BT="$SDK/build-tools/34.0.0"
AJAR="$SDK/platforms/android-34/android.jar"
KS="keystore.jks"
KS_PASS="whattoplay"
OUT="build/whattoplay.apk"

rm -rf build
mkdir -p build/classes build/dex

echo "[1/6] 编译资源"
"$BT/aapt2" compile --dir res -o build/res.zip

echo "[2/6] 链接资源 + 打包 assets"
"$BT/aapt2" link -o build/app-unsigned.apk -I "$AJAR" \
  --manifest AndroidManifest.xml -A assets build/res.zip

echo "[3/6] 编译 Java"
javac -source 8 -target 8 -bootclasspath "$AJAR" -encoding UTF-8 \
  -d build/classes $(find src -name "*.java") 2>/dev/null

echo "[4/6] 生成 dex 并塞进 APK"
"$BT/d8" --lib "$AJAR" --min-api 21 --output build/dex build/classes/com/whattoplay/app/*.class
(cd build/dex && zip -q ../app-unsigned.apk classes.dex)

echo "[5/6] 对齐"
"$BT/zipalign" -p -f 4 build/app-unsigned.apk build/app-aligned.apk

echo "[6/6] 签名"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias whattoplay -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=whattoplay, OU=app, O=whattoplay, L=NA, ST=NA, C=CN"
fi
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out "$OUT" build/app-aligned.apk

"$BT/apksigner" verify --print-certs "$OUT" | head -3
ls -lh "$OUT"
echo "完成：$OUT"
