#!/bin/sh
# Builds the Play upload bundle and signs it with the upload key.
# jarsigner asks for the passwords; they are never stored.
set -e
KEYSTORE="${MAXPAINT_KEYSTORE:-$HOME/keys/maxpaint-upload.jks}"
cd "$(dirname "$0")"
./gradlew bundleRelease
OUT=app/build/outputs/bundle/release
cp "$OUT/app-release.aab" "$OUT/max-paint-signed.aab"
jarsigner -keystore "$KEYSTORE" "$OUT/max-paint-signed.aab" upload
jarsigner -verify "$OUT/max-paint-signed.aab"
echo "$OUT/max-paint-signed.aab"
