#!/bin/sh
# Downloads the small English Vosk model into the app's assets (not kept in git).
set -e
cd "$(dirname "$0")/.."
DEST=app/src/main/assets/model-en-us
[ -d "$DEST" ] && { echo "model already at $DEST"; exit 0; }
TMP=$(mktemp -d)
curl -sSL -o "$TMP/m.zip" https://alphacephei.com/vosk/models/vosk-model-small-en-us-0.15.zip
unzip -q "$TMP/m.zip" -d "$TMP"
mkdir -p app/src/main/assets
mv "$TMP/vosk-model-small-en-us-0.15" "$DEST"
uuidgen > "$DEST/uuid"
rm -rf "$TMP"
echo "model ready at $DEST"
