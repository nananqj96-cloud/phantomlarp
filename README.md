# Ledger Live-style Android demo

A native Android recreation of the Ledger Live mobile portfolio interface, adapted for this existing project. This is an unofficial UI-only demonstration: it does not connect to a Ledger device or wallet, hold funds, or perform cryptocurrency transactions. Portfolio values are local display amounts multiplied by live market quotes.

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
