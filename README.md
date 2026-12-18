# MyPhantom demo app

A native Android UI clone based on [nakul9096/PhantomCloneApp](https://github.com/nakul9096/PhantomCloneApp). This is a UI-only demonstration: it does not connect to a wallet, hold funds, or perform cryptocurrency transactions.

## Hidden demo editor

On the Dashboard, press and hold anywhere for 2 seconds to open **Edit Wallet**. You can change the account name, username, welcome name, BTC/ETH/POL/SOL/SUI displayed amounts and values, and recent activity rows. Values are stored locally in Android SharedPreferences. Enter recent activity one row per line as:

`Title | Subtitle | Timestamp`

The editor is intentionally hidden from the regular interface. Scrolling cancels the long press.

## Build

Open this project in Android Studio or run:

```sh
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions also builds the APK on pushes and uploads it as a workflow artifact.
