#!/bin/bash
set -e
SDK="${ANDROID_SDK_ROOT:-/downloads/sdk}"
JDK="${JAVA_HOME:-/downloads/jdk17}"
BT="$SDK/build-tools/34.0.0"
AJ="$SDK/platforms/android-34/android.jar"
cd "$(dirname "$0")"
# the fonts are open licence and are fetched, not committed, so the repository is all text
mkdir -p assets/fonts
[ -f assets/fonts/InstrumentSerif-Regular.ttf ] || curl -sSL -o assets/fonts/InstrumentSerif-Regular.ttf \
  https://raw.githubusercontent.com/google/fonts/main/ofl/instrumentserif/InstrumentSerif-Regular.ttf
[ -f assets/fonts/InstrumentSerif-Italic.ttf ] || curl -sSL -o assets/fonts/InstrumentSerif-Italic.ttf \
  https://raw.githubusercontent.com/google/fonts/main/ofl/instrumentserif/InstrumentSerif-Italic.ttf
[ -f assets/fonts/JetBrainsMono.ttf ] || curl -sSL -o assets/fonts/JetBrainsMono.ttf \
  'https://raw.githubusercontent.com/google/fonts/main/ofl/jetbrainsmono/JetBrainsMono%5Bwght%5D.ttf'
rm -rf build && mkdir -p build/gen build/classes build/flat build/dex
$BT/aapt2 compile --dir res -o build/flat/res.zip
$BT/aapt2 link -o build/base.apk -I $AJ --manifest AndroidManifest.xml \
    -R build/flat/res.zip --java build/gen --auto-add-overlay -A assets
$JDK/bin/javac -classpath $AJ -source 11 -target 11 -nowarn \
    -d build/classes $(find src build/gen -name '*.java')
$BT/d8 --lib $AJ --min-api 24 --output build/dex $(find build/classes -name '*.class')
cp build/base.apk build/app.apk
(cd build && zip -q -j app.apk dex/classes.dex)
$BT/zipalign -f 4 build/app.apk build/aligned.apk
KS="${ALBUM_KS:-$PWD/album.jks}"
PASS="${ALBUM_KS_PASS:?set ALBUM_KS_PASS to the keystore passphrase}"
if [ ! -f "$KS" ]; then
  $JDK/bin/keytool -genkeypair -keystore "$KS" -alias album -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=Album, O=Album, C=ZA" > /dev/null 2>&1
fi
$BT/apksigner sign --ks "$KS" --ks-pass pass:"$PASS" --key-pass pass:"$PASS" \
    --out build/album-v1.apk build/aligned.apk
$BT/apksigner verify --print-certs build/album-v1.apk | head -4
ls -l build/album-v1.apk
