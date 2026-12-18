# Ledger Live Android UI port

A native Android port of the Ledger Live mobile portfolio interface and its wallet-screen interactions, implemented within this existing Android app. This is an unofficial UI port: it does not connect to a Ledger device or wallet, hold funds, or perform cryptocurrency transactions. Portfolio balances are local display amounts valued with live USD quotes; the overview and asset rows show live 24-hour changes when the market API provides them.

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
