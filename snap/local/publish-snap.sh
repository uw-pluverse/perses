#!/usr/bin/env bash
# Publish the current VERSION to the Snap Store's stable channel in one command:
#
#   snap/local/publish-snap.sh
#
#   1. build-and-verify-snap.sh  packs the GitHub release jar and checks the snap (sudo)
#   2. upload-snap.sh            uploads it and releases it to stable
#
# Stops at the first failure. If only step 2 failed, rerun upload-snap.sh alone
# instead of building again.
set -euo pipefail
source "$(dirname "$0")/lib.sh"

# Fail now rather than after the build and the checks.
check_store_is_ready
release_jar_digest >/dev/null

"$ROOT/snap/local/build-and-verify-snap.sh"
"$ROOT/snap/local/upload-snap.sh"
