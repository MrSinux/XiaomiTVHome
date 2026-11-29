#!/usr/bin/env bash
# Build the TV Home APK with the Android SDK command-line pieces only (no Gradle):
# aapt2 for resources, javac against android.jar, d8 for dex, then zipalign and apksigner.
# Needs: JDK 11+ (javac), Android platform 34 (android.jar) and build-tools 34.
#
# Usage:
#   SDK_PLATFORM=/path/to/platforms/android-34/android.jar \
#   BUILD_TOOLS=/path/to/build-tools/34.0.0 bash build.sh
#
# Signing: the key lives in home.keystore and its password in keystore.properties (KS_PASS=...),
# both git-ignored. The first build makes a new key with a random password. Keep both files:
# an update only installs over the app on your TV when it is signed with the same key.
set -euo pipefail
cd "$(dirname "$0")"
AJ="${SDK_PLATFORM:?path to the android-34 android.jar}"
BT="${BUILD_TOOLS:?path to the build-tools 34 folder}"
KS="${KEYSTORE:-home.keystore}"

rm -rf build && mkdir -p build/gen build/classes build/dex
"$BT/aapt2" compile --dir res -o build/res.zip
# assets/ holds the looks' fonts (subset Google Fonts, OFL); aapt2 packs them as they are.
ASSETS=()
if [ -d assets ]; then ASSETS=(-A assets); fi
"$BT/aapt2" link -I "$AJ" --manifest AndroidManifest.xml --java build/gen "${ASSETS[@]}" -o build/base.apk build/res.zip
# core-lambda-stubs.jar lets javac compile lambdas against android.jar; d8 then desugars them.
javac -nowarn -Xlint:-options -source 8 -target 8 -bootclasspath "$AJ:$BT/core-lambda-stubs.jar" -encoding UTF-8 \
  -d build/classes $(find src build/gen -name '*.java')
"$BT/d8" --release --min-api 26 --lib "$AJ" --output build/dex $(find build/classes -name '*.class')
cp build/base.apk build/unsigned.apk
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$BT/zipalign" -f -p 4 build/unsigned.apk build/aligned.apk

if [ -f keystore.properties ]; then . ./keystore.properties; fi
if [ ! -f "$KS" ]; then
  KS_PASS="${KS_PASS:-$(head -c 32 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 24)}"
  keytool -genkeypair -keystore "$KS" -storepass "$KS_PASS" -keypass "$KS_PASS" -alias home \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TV Home" >/dev/null 2>&1
  printf 'KS_PASS=%s\n' "$KS_PASS" > keystore.properties
  echo "Made a new signing key: $KS (password in keystore.properties). Keep both."
fi
: "${KS_PASS:?set KS_PASS, or put KS_PASS=... in keystore.properties, for $KS}"
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" --ks-key-alias home \
  --out build/home.apk build/aligned.apk
"$BT/apksigner" verify build/home.apk
ls -la build/home.apk
