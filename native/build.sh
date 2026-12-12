#!/usr/bin/env bash
# 构建原生版「这把玩什么」：纯 Java + 原生控件，不包含 WebView
# 依赖：JDK 17+、Android SDK（build-tools 34.0.0、platforms/android-34）
set -e

SDK="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
BT="$SDK/build-tools/34.0.0"
AJAR="$SDK/platforms/android-34/android.jar"
KS="keystore.jks"
KS_PASS="whattoplay"
OUT="build/whattoplay.apk"

rm -rf build
mkdir -p build/classes build/dex build/gen

echo "[1/7] 编译资源"
"$BT/aapt2" compile --dir res -o build/res.zip

echo "[2/7] 链接资源并生成 R 类"
"$BT/aapt2" link -o build/app-unsigned.apk -I "$AJAR" \
  --manifest AndroidManifest.xml --java build/gen build/res.zip

echo "[3/7] 编译 Java"
javac -source 8 -target 8 -bootclasspath "$AJAR" -encoding UTF-8 \
  -d build/classes $(find src build/gen -name "*.java")

echo "[4/7] 生成 dex"
"$BT/d8" --lib "$AJAR" --min-api 21 --output build/dex $(find build/classes -name "*.class")

echo "[5/7] 塞进 APK"
(cd build/dex && zip -q ../app-unsigned.apk classes.dex)

echo "[6/7] 对齐"
"$BT/zipalign" -p -f 4 build/app-unsigned.apk build/app-aligned.apk

echo "[7/7] 签名"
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
