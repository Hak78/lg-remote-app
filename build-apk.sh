#!/usr/bin/env bash
# Manual APK build without Gradle (Gradle daemon may not run everywhere).
# Needs: JDK 17 (JAVA_HOME or java in PATH) and Android SDK with
# platforms/android-34 and build-tools/34.0.0 (ANDROID_HOME).
set -euo pipefail
cd "$(dirname "$0")"

: "${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK}"
if [ -n "${JAVA_HOME:-}" ]; then PATH="$JAVA_HOME/bin:$PATH"; fi
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}java"
JAVAC_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
KEYTOOL_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}keytool"
BT="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
# Icon PNGs are generated, not stored in the repo.
if [ ! -f app/src/main/res/mipmap-xxxhdpi/ic_launcher.png ]; then
  python3 tools/make_icon.py || {
    echo "Icon missing: run 'pip install Pillow && python3 tools/make_icon.py'" >&2
    exit 1
  }
fi

WORK="build/manual"
rm -rf "$WORK"
mkdir -p "$WORK/classes" "$WORK/dex"

# aapt2 needs a package attribute; AGP takes it from namespace instead,
# so inject it into a temporary copy of the manifest.
sed 's|<manifest |<manifest package="com.hak78.lgirremote" |' \
  app/src/main/AndroidManifest.xml > "$WORK/AndroidManifest.xml"

"$BT/aapt2" compile --dir app/src/main/res -o "$WORK/res.zip"

"$BT/aapt2" link \
  "$WORK/res.zip" \
  --manifest "$WORK/AndroidManifest.xml" \
  -I "$ANDROID_JAR" \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code 5 \
  --version-name 0.5 \
  --rename-manifest-package com.hak78.lgirremote \
  -o "$WORK/unsigned.apk"

"$JAVAC_BIN" -encoding UTF-8 -source 17 -target 17 \
  -classpath "$ANDROID_JAR" \
  -d "$WORK/classes" \
  app/src/main/java/com/hak78/lgirremote/*.java

"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 \
  --output "$WORK/dex" \
  $(find "$WORK/classes" -name '*.class')

cp "$WORK/unsigned.apk" "$WORK/with-dex.apk"
(cd "$WORK/dex" && zip -q "../with-dex.apk" classes.dex)

"$BT/zipalign" -f 4 "$WORK/with-dex.apk" "$WORK/aligned.apk"

if [ ! -f debug.keystore ]; then
  "$KEYTOOL_BIN" -genkeypair -keystore debug.keystore \
    -storepass android -keypass android -alias androiddebugkey \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

"$BT/apksigner" sign --ks debug.keystore \
  --ks-pass pass:android --key-pass pass:android \
  --out lg-ir-remote.apk "$WORK/aligned.apk"

"$BT/apksigner" verify lg-ir-remote.apk
ls -lh lg-ir-remote.apk
