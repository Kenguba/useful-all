#!/bin/bash
export LANG=C.UTF-8 LC_ALL=C.UTF-8
set -euo pipefail
cd "$(dirname "$0")"
export JAVA_HOME="$PWD/toolchain/jdk-17.0.21.1+2"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$PWD/toolchain/android-14"
ANDROID_JAR="$PWD/toolchain/android-34/android.jar"
OUT="$PWD/build"
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex"

# 1. aapt2 link 生成未签名 APK 骨架（无自有资源）
"$BT/aapt2" link -o "$OUT/base.apk" \
    --manifest AndroidManifest.xml \
    -I "$ANDROID_JAR" \
    --min-sdk-version 26 --target-sdk-version 34

# 2. javac 编译 Java 源码
javac -encoding UTF-8 -source 17 -target 17 \
    -cp "$ANDROID_JAR" -d "$OUT/classes" \
    src/com/example/ankiapidemo/MainActivity.java

# 3. d8 转 dex
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
    $(find "$OUT/classes" -name '*.class')

# 4. dex 塞进 APK
cd "$OUT/dex" && zip -q "$OUT/base.apk" classes.dex && cd "$OLDPWD"

# 5. zipalign
"$BT/zipalign" -f 4 "$OUT/base.apk" "$OUT/aligned.apk"

# 6. debug keystore + 签名
if [ ! -f debug.keystore ]; then
    keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
        -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi
mkdir -p ~/workspace/your_files
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled false \
    --out ~/workspace/your_files/Anki-API演示.apk "$OUT/aligned.apk"

echo "BUILD OK"
ls -la "$HOME/workspace/your_files/Anki-API演示.apk"
