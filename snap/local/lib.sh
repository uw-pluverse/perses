# Shared by the snap build, check and upload scripts. Source it; do not run it.

readonly PERSES_REPO="uw-pluverse/perses"
readonly PERSES_JAR="perses_deploy.jar"

ROOT="$(git -C "$(dirname "${BASH_SOURCE[0]}")" rev-parse --show-toplevel)"
SNAP_NAME="$(awk '/^name:/{print $2; exit}' "$ROOT/snap/snapcraft.yaml")"
VERSION="$(tr -d '[:space:]' < "$ROOT/version/org/perses/version/VERSION")"
RELEASE_TAG="v$VERSION"
# The file `snapcraft pack` writes for this VERSION on this host.
SNAP_FILE="$ROOT/${SNAP_NAME}_${VERSION}_$(dpkg --print-architecture).snap"

# snapcraft defaults to the LXD backend and fails without it; fall back to
# Multipass when that is what the host has. An explicit
# SNAPCRAFT_BUILD_ENVIRONMENT always wins.
select_build_backend() {
  if [ -z "${SNAPCRAFT_BUILD_ENVIRONMENT:-}" ] && ! command -v lxc >/dev/null 2>&1 \
    && command -v multipass >/dev/null 2>&1; then
    export SNAPCRAFT_BUILD_ENVIRONMENT=multipass
  fi
}

# Prints the hex sha256 GitHub publishes for the release's jar, or fails.
release_jar_digest() {
  local digest
  digest="$(gh api "repos/$PERSES_REPO/releases/tags/$RELEASE_TAG" \
    --jq ".assets[] | select(.name == \"$PERSES_JAR\") | .digest")" || {
    echo "error: release $RELEASE_TAG not found in $PERSES_REPO." >&2
    return 1
  }
  if [[ "$digest" != sha256:* ]]; then
    echo "error: release $RELEASE_TAG has no $PERSES_JAR with a sha256 digest (got '$digest')." >&2
    return 1
  fi
  echo "${digest#sha256:}"
}

# Prints the version that users currently get from the store's stable channel.
stable_version() {
  snapcraft status "$SNAP_NAME" --track latest --arch "$(dpkg --print-architecture)" \
    | awk '$3 == "stable" {print $4; exit}'
}

# Fails unless this host can publish VERSION: logged in, and not yet on stable.
check_store_is_ready() {
  snapcraft whoami >/dev/null 2>&1 || {
    echo "error: not logged in to the store; run 'snapcraft login' in a terminal." >&2
    return 1
  }
  local current
  current="$(stable_version)"
  if [ "$current" = "$VERSION" ]; then
    echo "error: $SNAP_NAME $VERSION is already on the stable channel." >&2
    return 1
  fi
}
