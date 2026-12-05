#!/usr/bin/env sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
DEST="${GRADLE_USER_HOME:-$HOME/.gradle}/retrofitlab-bootstrap"
if [ ! -x "$DEST/gradle-8.9/bin/gradle" ]; then
  mkdir -p "$DEST"
  URL=https://services.gradle.org/distributions/gradle-8.9-bin.zip
  curl -fL "$URL" -o "$DEST/gradle.zip"
  EXPECTED=$(curl -fsSL "$URL.sha256")
  ACTUAL=$(openssl dgst -sha256 "$DEST/gradle.zip" | awk '{print $NF}')
  [ "$EXPECTED" = "$ACTUAL" ] || { echo 'Gradle checksum mismatch'; exit 1; }
  unzip -oq "$DEST/gradle.zip" -d "$DEST"
  rm "$DEST/gradle.zip"
fi
exec "$DEST/gradle-8.9/bin/gradle" -p "$ROOT" "$@"
