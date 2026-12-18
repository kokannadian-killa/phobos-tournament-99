#!/usr/bin/env bash
# Builds a signed release APK of Phobos Tournament '99 without Gradle.
# Requires: JDK 17, Android SDK build-tools 34 (aapt2, d8, zipalign, apksigner), android.jar (API 34).
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="$(dirname "$HERE")"
TOOLS="${ANDROID_TOOLS:-/workspace/lillith-unmod-chat-tools}"
export JAVA_HOME="${JAVA_HOME:-$TOOLS/jdk-17.0.21.1+2}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="${BUILD_TOOLS:-$TOOLS/android-14}"
ANDROID_JAR="${ANDROID_JAR:-$TOOLS/android-34/android.jar}"
KEYSTORE="${KEYSTORE:-$ROOT/signing/phobos99-release.keystore}"
KS_ALIAS="${KS_ALIAS:-phobos99}"
VERSION="${VERSION:-2.0.0}"
OUT_DIR="${OUT_DIR:-$ROOT/releases}"
OUT="$OUT_DIR/PhobosTournament99-v${VERSION}.apk"

if [ ! -f "$KEYSTORE" ]; then
  echo "Signing keystore not found: $KEYSTORE" >&2
  echo "Create one with: keytool -genkeypair -keystore <path> -alias phobos99 -keyalg RSA -keysize 4096 -validity 10000" >&2
  exit 1
fi
: "${KS_PASS:?Set KS_PASS to the keystore password}"

B="$HERE/apkbuild"   # intermediate output (safe to delete)
rm -rf "$B"; mkdir -p "$B/compiled" "$B/gen" "$B/classes" "$B/dex" "$B/assets/www" "$OUT_DIR"

cp -r "$ROOT/web/." "$B/assets/www/"

"$BT/aapt2" compile --dir "$HERE/res" -o "$B/compiled/"
"$BT/aapt2" link -o "$B/base.apk" -I "$ANDROID_JAR" \
  --manifest "$HERE/AndroidManifest.xml" \
  --java "$B/gen" \
  -A "$B/assets" \
  "$B"/compiled/*.flat

find "$HERE/src" "$B/gen" -name '*.java' > "$B/sources.txt"
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -d "$B/classes" @"$B/sources.txt" 2>&1 | grep -v 'bootstrap class path' || true
"$BT/d8" --release --min-api 24 --lib "$ANDROID_JAR" --output "$B/dex" $(find "$B/classes" -name '*.class')

cp "$B/base.apk" "$B/unsigned.apk"
(cd "$B/dex" && "$JAVA_HOME/bin/jar" uf "$B/unsigned.apk" classes.dex)
"$BT/zipalign" -f -p 4 "$B/unsigned.apk" "$B/aligned.apk"

"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KS_ALIAS" \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out "$OUT" "$B/aligned.apk"

"$BT/apksigner" verify --verbose --print-certs "$OUT" | grep -E 'Verified|Verifies|Signer #1 certificate (DN|SHA-256)'
"$BT/aapt2" dump badging "$OUT" | grep -E "^package|sdkVersion|targetSdk|application-label:|launchable|native-code|uses-permission"
ls -l "$OUT"
