#!/bin/sh
# Builds the Play upload bundle and the APK for GitHub, both signed with the upload key.
# jarsigner and apksigner ask for the password; it is never stored.
# Car drawings live in app/src/debug/assets/, so release builds never contain them.
set -e
KEYSTORE="${MAXPAINT_KEYSTORE:-$HOME/keys/maxpaint-upload.jks}"
TOOLS="$HOME/Android/Sdk/build-tools/36.0.0"
cd "$(dirname "$0")"
./gradlew bundleRelease assembleRelease

OUT=app/build/outputs/bundle/release
cp "$OUT/app-release.aab" "$OUT/max-paint-signed.aab"
jarsigner -keystore "$KEYSTORE" "$OUT/max-paint-signed.aab" upload
jarsigner -verify "$OUT/max-paint-signed.aab"
echo "$OUT/max-paint-signed.aab"

APK=app/build/outputs/apk/release
"$TOOLS/zipalign" -f -p 4 "$APK/app-release-unsigned.apk" "$APK/max-paint.apk"
"$TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-key-alias upload "$APK/max-paint.apk"
"$TOOLS/apksigner" verify "$APK/max-paint.apk"
echo "$APK/max-paint.apk"
