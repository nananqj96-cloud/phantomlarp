#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$ROOT/tools/prepare-ledger-live.sh"
LEDGER="$ROOT/vendor/ledger-live"
missing=0
if ! command -v node >/dev/null 2>&1; then
  echo "Node.js 26.15.0 is required; install it from the Ledger checkout's .nvmrc." >&2
  missing=1
else
  node_major="$(node -p 'Number(process.versions.node.split(".")[0])')"
  if (( node_major < 26 )); then
    echo "Ledger Live requires Node.js 26 or newer; found $(node --version)." >&2
    missing=1
  fi
fi
if ! command -v java >/dev/null 2>&1; then
  echo "JDK 17 or newer is required to build the Android app." >&2
  missing=1
fi
if (( missing )); then exit 2; fi
if [[ ! -d "$LEDGER/node_modules" ]]; then
  echo "Ledger workspace dependencies are not installed. Use Node 26.15.0 and run: tools/prepare-ledger-live.sh --install" >&2
  exit 2
fi
# The official debug variant normally expects Metro; produce a self-contained APK by default.
export ANDROID_BUNDLE_IN_DEBUG="${ANDROID_BUNDLE_IN_DEBUG:-true}"
exec "$LEDGER/apps/ledger-live-mobile/android/gradlew" -p "$LEDGER/apps/ledger-live-mobile/android" "$@"
