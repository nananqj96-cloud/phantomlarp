#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LEDGER="$ROOT/vendor/ledger-live"
PATCH="$ROOT/patches/ledger-live-mobile.patch"

if [[ ! -f "$LEDGER/apps/ledger-live-mobile/package.json" ]]; then
  echo "Ledger Live submodule is missing. Run: git submodule update --init --recursive" >&2
  exit 1
fi
if [[ -f "$PATCH" ]] && ! grep -q 'Config.DEMO_PORTFOLIO' "$LEDGER/apps/ledger-live-mobile/src/components/RootNavigator/index.tsx" 2>/dev/null; then
  git -C "$LEDGER" apply --unidiff-zero "$PATCH"
fi

if [[ "${1:-}" == "--install" ]]; then
  cd "$LEDGER"
  node_major="$(node -p 'Number(process.versions.node.split(".")[0])')"
  if (( node_major < 26 )); then
    echo "Ledger Live requires Node.js 26 or newer (repository pins 26.15.0); found $(node --version)." >&2
    exit 2
  fi
  if command -v corepack >/dev/null 2>&1; then
    pnpm_version="$(corepack pnpm --version)"
    if [[ "$pnpm_version" != "12.23.0" ]]; then
      echo "Ledger Live pins pnpm 12.23.0; Corepack resolved $pnpm_version." >&2
      exit 2
    fi
    corepack pnpm install --filter 'live-mobile...' --frozen-lockfile
  elif command -v pnpm >/dev/null 2>&1; then
    pnpm_version="$(pnpm --version)"
    if [[ "$pnpm_version" != "12.23.0" ]]; then
      echo "Ledger Live pins pnpm 12.23.0; found $pnpm_version." >&2
      exit 2
    fi
    pnpm install --filter 'live-mobile...' --frozen-lockfile
  else
    echo "Install pnpm 12.23.0 (or enable Corepack), then rerun with --install." >&2
    exit 2
  fi
fi
