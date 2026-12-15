#!/usr/bin/env bash
# Copies the source (no build output) to the shared folder and builds a downloadable zip.
set -euo pipefail
SRC_PARENT="/home/user"
PROJECT="mock-interview"
DEST_DIR="/mnt/project-files/mock-interview"
ZIP_NAME="mock-interview.zip"
mkdir -p "$DEST_DIR"
EXCLUDES=(--exclude="$PROJECT/backend/target" --exclude="$PROJECT/frontend/node_modules" --exclude="$PROJECT/frontend/dist" --exclude="*.zip")
tar -C "$SRC_PARENT" "${EXCLUDES[@]}" -cf - "$PROJECT" | tar -C "$(dirname "$DEST_DIR")" -xf -
TMP_DIR="$(mktemp -d)"
(cd "$SRC_PARENT" && zip -qr "$TMP_DIR/$ZIP_NAME" "$PROJECT" -x "$PROJECT/backend/target/*" "$PROJECT/frontend/node_modules/*" "$PROJECT/frontend/dist/*")
cp "$TMP_DIR/$ZIP_NAME" "$DEST_DIR/$ZIP_NAME"
echo "synced to $DEST_DIR, zip at $DEST_DIR/$ZIP_NAME"
