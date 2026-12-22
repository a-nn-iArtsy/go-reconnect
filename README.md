<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Keyboard won't reconnect after sleep? Wake it up."></picture>

# GO Reconnect

**This branch contains the [0.6 setup preview](PREVIEW.md).** It builds as **GO Ready Test**, a separate app for testing the connection check. The instructions and public download below are for 0.5.

**[Download GO Reconnect 0.5 for Android 17 or newer](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=5#install)**

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because I couldn’t find a fix after the Android 17 update. I’d pause just long enough to look at what I was making and end up back in Bluetooth settings. By what felt like my 50th manual reconnect on day one, I was fed up.

Turns out, I was meant to help make one, too.

I still don’t know why my keyboard stopped reconnecting. But the same update introduced [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()), the very feature I used to get it working again. Go figure, right?

## Setup

1. On Android 17 or newer, tap **Download for Android** and install the app.
2. Already typing normally? Continue. Otherwise, open **Bluetooth settings**. If you unpaired the keyboard, pair it again. Connect it and look for **Connected**. Type **hello** in a blank note to check.
3. Open GO Reconnect and tap **Choose keyboard**. Allow **Nearby devices**, select your keyboard and approve it if asked. Look for **Monitoring is on**.

Already using the separate 0.4 Preview? Stop its monitor first. The published 0.3 app updates in place.

After sleep, press **Shift** once, wait a moment and type in a note. If you need help, see [troubleshooting](getting-started.md#if-you-get-stuck) or [restart instructions](getting-started.md#background-and-restart).

<img src="docs/setup/start05.png" width="32%" alt="Choose keyboard on the first screen."> <img src="docs/setup/ready05.png" width="32%" alt="Monitoring is on with an example keyboard.">

*0.5 screens rendered in an Android 17 simulation. Desk Keys is an example.*

## Download

Use the [Android download button](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=5#install) in Chrome on the Android 17 or newer device you use with your keyboard. If Chrome is showing a desktop view, turn off **Desktop site** and reload. The button checks the Android version reported by your browser. Android enforces the minimum version during installation. Direct GitHub assets remain public.

[APK checksum](https://a-nn-iartsy.github.io/go-reconnect/?start=5#checksum) | [Build from source](getting-started.md#build-from-source) | [Changelog](CHANGELOG.md)

## Test results

**0.5 still needs a real keyboard wake test.** The Android 17 simulation covered permission recovery, cancellation, keyboard selection, simulated approval and monitor controls. The host tests checked device identity, wake timing and the offline retry fix.

These earlier results are for JLab GO Keys on a Galaxy Tab S9 FE running Android 17.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

Other keyboards, including Classic and dual-mode devices, still need testing. [Try three natural wakes](COMPATIBILITY.md#try-it) or [report a result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Reports are public. Omit addresses, serial numbers, screenshots, logs and anything you typed.

## How it works

GO Reconnect uses Android 17’s [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) to request a connection for a paired device you approve. It waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. During monitoring, a request on a live link suppresses new automatic attempts for 60 seconds. An offline manual request does not start that cooldown. Android may make its own attempts. If the link stays down, check Bluetooth settings before retrying.

The app requires Android companion device support. It checks Bluetooth and keyboard registration without reading keystrokes or requesting internet access. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The source and APK are licensed under [Apache 2.0](LICENSE). Keep the applicable credits when redistributing. The original 0.3 source archive predates the license files. See [NOTICE](NOTICE) and the license files attached to each release.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
