#!/usr/bin/env bash
# Offline build with the Android SDK and an OpenJDK runtime that includes jdk.compiler.
set -euo pipefail
cd "$(dirname "$0")"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$sdk" ]]; then echo 'Set ANDROID_HOME to the installed SDK.' >&2; exit 1; fi
bt="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
out=build
src=app/src/main
if [[ ! -x "$bt/aapt2" || ! -f "$jar" ]]; then
  echo 'Install platforms;android-35 and build-tools;35.0.0 first.' >&2; exit 1
fi
mkdir -p "$out"
work=$(mktemp -d "$out/work.XXXXXXXX")
trap 'rm -rf -- "$work"' EXIT
mkdir -p "$work"/{classes,generated,dex}
"$bt/aapt2" compile --dir "$src/res" -o "$work/res.zip"
"$bt/aapt2" link -I "$jar" --manifest "$src/AndroidManifest.xml" --java "$work/generated" \
    --min-sdk-version 26 --target-sdk-version 35 -o "$work/app.apk" "$work/res.zip"
find "$src/java" "$work/generated" -name '*.java' > "$work/files.txt"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
    -classpath "$jar" -d "$work/classes" @"$work/files.txt"
java -m jdk.jartool/sun.tools.jar.Main cf "$work/classes.jar" -C "$work/classes" .
"$bt/d8" --release --min-api 26 --lib "$jar" --output "$work/dex" "$work/classes.jar"
zip -q -j "$work/app.apk" "$work/dex/classes.dex"
"$bt/zipalign" -f 4 "$work/app.apk" "$work/aligned.apk"
if [[ -z "${ORBIT_KEYSTORE:-}" ]]; then
  export ORBIT_KEYSTORE="$out/local-test.p12" ORBIT_ALIAS=orbit ORBIT_PASSWORD=local-test
  if [[ ! -e "$ORBIT_KEYSTORE" ]]; then
    (umask 077; keytool -genkeypair -alias "$ORBIT_ALIAS" -keyalg RSA -keysize 3072 -validity 4500 \
      -dname "CN=Orbit Local Test" -keystore "$ORBIT_KEYSTORE" -storetype PKCS12 -storepass:env ORBIT_PASSWORD)
  fi
fi
: "${ORBIT_ALIAS:?Set key alias}" "${ORBIT_PASSWORD:?Set keystore password}"
"$bt/apksigner" sign --ks "$ORBIT_KEYSTORE" --ks-key-alias "$ORBIT_ALIAS" --ks-pass env:ORBIT_PASSWORD \
    --key-pass env:ORBIT_PASSWORD --v4-signing-enabled false --out "$out/Orbit.apk" "$work/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs "$out/Orbit.apk"
"$bt/zipalign" -c 4 "$out/Orbit.apk"
ls -l "$out/Orbit.apk"
