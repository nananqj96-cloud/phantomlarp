#!/usr/bin/env bash
# Route repository Android builds to Ledger Live Mobile's React Native Gradle project.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
exec "$ROOT/tools/ledger-android.sh" "$@"
