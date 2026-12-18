<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Android 17 killed your keyboard’s auto-reconnect? Wake it up."></picture>

# GO Reconnect

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because I couldn’t find a fix after the Android 17 update. I’d pause just long enough to look at what I was making and end up back in Bluetooth settings. By what felt like my 50th manual reconnect on day one, I was fed up.

Turns out, I was meant to help make one, too.

I still don’t know why my keyboard stopped reconnecting. But the same update introduced [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()), the very feature I used to get it working again. Go figure, right?

## Setup

**[Start here · Illustrated setup](https://a-nn-iartsy.github.io/go-reconnect/#start)** · [Read on GitHub](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk) · [Troubleshooting](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#if-you-get-stuck) · [Build from source](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#build-from-source)

**Step 1.** Wake your Bluetooth keyboard. It needs to be paired and actively **Connected** to your Android 17 phone or tablet. No computer required.

## Download

[Changelog](CHANGELOG.md) · [All releases](https://github.com/a-nn-iArtsy/go-reconnect/releases)

| Keyboard | Signed app | Release and source |
| --- | --- | --- |
| JLab GO Keys | [Download 0.3](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [Release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) · [Code](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| Choose a keyboard · other brands untested | [Download 0.4 beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [Release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) · [Code](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

Run one version at a time. After setup, let the keyboard sleep normally. Press **any key**, give it a moment and keep typing.

<img src="docs/setup/enable.png" width="30%" alt="GO Reconnect with monitoring off and the Enable button."> <img src="docs/setup/picker.png" width="30%" alt="Desk Keys shows Connected in the 0.4 keyboard list."> <img src="docs/setup/ready.png" width="30%" alt="Stop monitoring means GO Reconnect is running.">

*0.4 on an Android 17 emulator with a simulated keyboard. The Stop monitoring button means you’re all set.*

[Background and restart](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#background-and-restart) · [Report a keyboard result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml)

## Test results

I tested both versions with **JLab GO Keys on a Samsung Galaxy Tab S9 FE running Android 17**.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

0.4 adds a keyboard picker and handles Bluetooth LE and Classic separately. Classic and dual-mode keyboards still need hardware testing. [See the three-wake test](https://github.com/a-nn-iArtsy/go-reconnect/blob/beta-0.4/COMPATIBILITY.md) or [report your result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Please keep addresses, serial numbers and anything you typed out of public reports.

## How it works

GO Reconnect uses Android 17’s [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) to request a connection for a paired device you approve. It waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. Automatic requests are at least 60 seconds apart. Android may make its own attempts. If the link stays down, check Bluetooth settings before retrying.

The app requires Android companion device support. It checks Bluetooth and keyboard registration without reading keystrokes or requesting internet access. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original source and signed APKs for **[0.3](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3)** and **[0.4 beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4)** are licensed under [Apache 2.0](LICENSE). Both releases include [LICENSE](LICENSE) and [NOTICE](NOTICE) alongside the APK. The original 0.3 source archive predates those files. Keep the applicable credits when redistributing. See sections 4 and 6 for redistribution and trademark terms.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
