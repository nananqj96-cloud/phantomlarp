# Ledger Live-style Android portfolio

This Android app recreates the Ledger Live mobile portfolio screen within the existing Phantom app. The portfolio typography, dark palette, Android launcher artwork, and screen structure are taken from Ledger's open-source Ledger Live Mobile repository; the screen itself is implemented natively in Android XML/Java rather than running Ledger Live's React Native components. It is therefore a close visual port, not a byte-for-byte build of Ledger Live Mobile.

It launches directly to the dashboard. Portfolio amounts are local display values entered in the hidden editor and priced using live USD market quotes; this app does not connect to a Ledger device or wallet, hold funds, or make real cryptocurrency transfers or purchases. The Receive, Send, Swap, and Buy screens are local UI only.

Ledger Live source and artwork: <https://github.com/ledgerhq/ledger-live> (MIT; attribution/license in `LICENSES/LedgerLive-MIT.txt`). The included Inter fonts are licensed under the SIL Open Font License (`LICENSES/Inter-OFL.txt`). This project is unofficial and is not affiliated with Ledger.

## Hidden demo editor

On the Dashboard, press and hold anywhere for 2 seconds to open **Edit Wallet**. You can change the account name, username, welcome name, BTC, ETH, ETH on Base, POL, SOL, SUI, and USDC display amounts, plus recent activity rows. Values are stored locally in Android SharedPreferences. Enter recent activity one row per line as:

`Title | Subtitle | Timestamp`

The editor is intentionally hidden from the regular interface. Scrolling cancels the long press.

## Build

Open this project in Android Studio or run:

```sh
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds the APK on pushes and uploads it as a workflow artifact.
