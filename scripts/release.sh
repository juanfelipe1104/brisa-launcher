#!/usr/bin/env bash
# Run from a trusted checkout. Passwords live only in this process and its children.
set -euo pipefail
cd "$(dirname "$0")/.."
export BRISA_KEYSTORE="${BRISA_KEYSTORE:-$HOME/.android/keystores/brisa-release.jks}"
export BRISA_KEY_ALIAS="${BRISA_KEY_ALIAS:-brisa}"
[[ -r "$BRISA_KEYSTORE" ]] || { echo "Keystore not found: $BRISA_KEYSTORE" >&2; exit 1; }
if [[ -x /usr/lib/jvm/java-21-openjdk/bin/java ]]; then
    export JAVA_HOME=/usr/lib/jvm/java-21-openjdk
fi
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
if [[ -f local.properties ]]; then
    local_sdk=$(sed -n 's/^sdk.dir=//p' local.properties | head -1)
    sdk="${local_sdk:-$sdk}"
fi
signer="$sdk/build-tools/35.0.0/apksigner"
[[ -x "$signer" ]] || { echo "Missing $signer. Check ANDROID_HOME and Build Tools 35.0.0." >&2; exit 1; }
if [[ -z "${BRISA_STORE_PASSWORD:-}" ]]; then
    read -r -s -p "Contraseña del almacén: " BRISA_STORE_PASSWORD
    echo
    [[ -n "$BRISA_STORE_PASSWORD" ]] || { echo "Falta la contraseña." >&2; exit 1; }
    read -r -s -p "Contraseña del alias (Intro si es la misma): " BRISA_KEY_PASSWORD
    echo
fi
export BRISA_STORE_PASSWORD
export BRISA_KEY_PASSWORD="${BRISA_KEY_PASSWORD:-$BRISA_STORE_PASSWORD}"
bash gradlew --no-daemon --no-configuration-cache :app:assembleRelease
unset BRISA_STORE_PASSWORD BRISA_KEY_PASSWORD
apk=app/build/outputs/apk/release/app-release.apk
"$signer" verify --verbose --print-certs "$apk"
printf 'APK: %s/%s\n' "$PWD" "$apk"
