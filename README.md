<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Android 17 killed your keyboard’s auto-reconnect? Wake it up."></picture>

# GO Reconnect

Helps **JLab GO Keys** reconnect after sleep on **Android 17**. Tested on the Samsung Galaxy Tab S9 FE.

[**Download signed 0.3 APK**](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) · [Setup](#setup) · [Test results](#test-results) · [Source code](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) · [License](#license-and-credits)

I built this because every time I stopped to look at what I was making, I’d come back to a keyboard that needed another trip to Bluetooth settings.

## Setup

1. Pair your **JLab GO Keys** in Android’s Bluetooth settings and make sure you can type.
2. Install the [signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) on the Android device. Open **GO Reconnect** and tap **Enable**.
3. Allow **Nearby devices** and confirm your keyboard in Android’s companion prompt. Notifications are optional.
4. After the keyboard sleeps, tap **any key**, wait a moment and type in a local note. The first press may only wake the keyboard.

To stop, tap **Stop monitoring** in the app or **Stop** in its notification.

## Test results

I tested 0.3 on a **Samsung Galaxy Tab S9 FE running Android 17**. This version recognizes JLab GO Keys only. It requires Android companion device support.

| Test | Result |
| --- | --- |
| Power switch off for 112 seconds | No active reconnect requests from 0.3 while disconnected |
| Switch back on | Typed in Google Keep without opening Bluetooth settings |
| Natural sleep and wake | Confirmed on 0.2. Still needs testing on 0.3 |

If you test another Android 17 device with JLab GO Keys, [tell me how it went](https://github.com/a-nn-iArtsy/go-reconnect/issues/new). Include the device model and whether you could type without opening Bluetooth settings. Leave out addresses, serial numbers and what you typed.

## How it works

GO Reconnect waits for Bluetooth to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. Automatic requests are at least 60 seconds apart. Android can still make its own attempts.

The app checks the selected Bluetooth connection and keyboard registration. It doesn’t read keystrokes or request internet access. Battery impact hasn’t been measured.

## Troubleshooting

- **Still disconnected?** Wake the keyboard and tap **Reconnect now** once. After restarting the tablet, check that monitoring is on.
- **Connected but nothing types?** Try a local note first. If that works, check the input settings of the app or remote desktop you were using.

## Downloads and source

Use the **APK** to install the app. The [0.3 release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) also includes the SHA-256 checksum and source archives. To build your own copy, use the [source and build script](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) with Windows PowerShell, JDK 21, Android SDK platform 37.0 and build tools 36.0.0. Local builds use your own signing key.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original GO Reconnect software is licensed under the [Apache License 2.0](LICENSE). This includes the [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) at commit `564ca794415bc0efc69fcc82ffd9f76dc3302631` and the [signed 0.3 APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3). When redistributing, include the license, retain applicable [NOTICE](NOTICE) credits and identify modified files as described in section 4. No rights to use A.nn.I branding are granted beyond the uses described in section 6.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
