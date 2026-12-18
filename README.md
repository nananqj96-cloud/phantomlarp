# Ledger Wallet Demo

This project builds the official Ledger Live Mobile React Native app from the pinned upstream `vendor/ledger-live` submodule. It uses Ledger's actual React Native screens, navigation, design system, assets, Expo autolinking, and Android project—not a Java/XML recreation. The former Phantom app module and its launcher artifact have been removed from this build.

The app installs separately as `com.ledger.live.demo.debug`, skips onboarding, and opens the original wallet home screen. A local sample-holdings card uses Ledger's Lumen UI components and offers editable BTC, ETH, ETH-on-Base, POL, SOL, SUI, and USDC quantities with fixed sample USD prices. These display-only values are not Ledger accounts, synced balances, or live prices; changes are saved on-device. Hold anywhere on the home screen for two seconds to open the editor.

Ledger Live source: <https://github.com/ledgerhq/ledger-live> (MIT; see `LICENSES/LedgerLive-MIT.txt`). This project is unofficial and is not affiliated with Ledger.

## Set up and build Android

Initialize the pinned upstream source and apply this project's tracked integration patch:

```sh
git submodule update --init --depth=1 --recursive
tools/prepare-ledger-live.sh
```

Use Node.js 26.15.0 and pnpm 12.23.0, install the official monorepo workspace, then build:

```sh
tools/prepare-ledger-live.sh --install
./gradlew assembleDebug
```

Android Studio is configured to open `vendor/ledger-live/apps/ledger-live-mobile/android`. The build also requires JDK 17 or newer and the Android SDK/NDK versions configured by Ledger Live (compile SDK 36, NDK 28). `./gradlew` delegates to that official React Native Android project. The wrapper bundles JavaScript into the debug APK by default, so it does not depend on a separately running Metro server. GitHub Actions builds the ARM64 debug APK and publishes it as a workflow artifact.

The upstream revision is pinned by the submodule pointer. `patches/ledger-live-mobile.patch` contains the app-flow, demo-data, install identity, and hold-to-edit changes applied by `tools/prepare-ledger-live.sh`.
