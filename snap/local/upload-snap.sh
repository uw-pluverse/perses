#!/usr/bin/env bash
# Upload the snap that build-and-verify-snap.sh produced to the Snap Store, and
# release it to the stable channel once it passes the store's automatic review.
#
#   snap/local/upload-snap.sh [path/to/perses_*.snap]
#
# Refuses unless the snap is byte-identical to the one that passed every check
# (its <snap>.verified marker) and its jar is the GitHub release's jar.
#
# publish-snap.sh runs the build, the checks and this script in one go.
set -euo pipefail
source "$(dirname "$0")/lib.sh"

snap_file="${1:-$SNAP_FILE}"
[ -f "$snap_file" ] || { echo "error: $snap_file not found; run build-and-verify-snap.sh." >&2; exit 1; }

marker="$snap_file.verified"
actual="$(sha256sum "$snap_file" | awk '{print $1}')"
if [ ! -f "$marker" ] || [ "$(cat "$marker")" != "$actual" ]; then
  echo "error: $snap_file has not passed build-and-verify-snap.sh (or changed since)." >&2
  exit 1
fi

echo ">> Checking the bundled jar against release $RELEASE_TAG"
expected="$(release_jar_digest)"
bundled="$(unsquashfs -cat "$snap_file" "jar/$PERSES_JAR" | sha256sum | awk '{print $1}')"
if [ "$bundled" != "$expected" ]; then
  echo "error: the snap's jar ($bundled) is not the $RELEASE_TAG release jar ($expected)." >&2
  exit 1
fi

check_store_is_ready

echo ">> Uploading $snap_file and releasing it to stable"
if ! snapcraft upload --release=stable "$snap_file" || [ "$(stable_version)" != "$VERSION" ]; then
  echo "error: $SNAP_NAME $VERSION is not on the stable channel." >&2
  echo "If 'snapcraft revisions $SNAP_NAME' lists $VERSION, the upload itself worked. Release it with:" >&2
  echo "   snapcraft release $SNAP_NAME <revision> stable" >&2
  exit 1
fi
echo ">> $SNAP_NAME $VERSION is on the stable channel"
