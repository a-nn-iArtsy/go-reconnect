<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Keyboard won't reconnect after sleep? Wake it up."></picture>

# GO Reconnect

**[Download GO Reconnect 0.6.1 Preview for Android 17 or newer](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=61#install)**

This updates 0.6 in place. The preview installs as **GO Ready Test** alongside [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). Stop monitoring in any older version first.

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because I couldn’t find a fix after the Android 17 update. I’d pause just long enough to look at what I was making and end up back in Bluetooth settings. By what felt like my 50th manual reconnect on day one, I was fed up.

Turns out, I was meant to help make one, too.

I still don’t know why my keyboard stopped reconnecting. But the same update introduced [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()), the very feature I used to get it working again. Go figure, right?

## Setup

1. Open **GO Ready Test**. Tap **Check my keyboard** and allow **Nearby devices**.
2. If your keyboard is missing, tap **Bluetooth settings**. Pair it again only if you unpaired it. Connect it and check that it says **Connected**. Return to the app for an automatic check.
3. Check the name, tap **Turn on auto-reconnect** or select **Use** beside your keyboard. Approve it if Android asks. Look for **Auto-reconnect is on**.

Type **hello** in the test box. Look for **Typing works!** After sleep, press **Shift** once, wait a moment and repeat the test. [Troubleshooting](getting-started.md#if-you-get-stuck) · [Restart instructions](getting-started.md#background-and-restart)

<img src="docs/preview/connect.png" width="32%" alt="Connect your keyboard."> <img src="docs/preview/ready.png" width="32%" alt="Keyboard connected with the Turn on auto-reconnect button.">

*0.6.1 preview screens rendered in an Android 17 simulation.*

## Download

Use the [Android download button](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=61#install) in Chrome on the Android 17 or newer device you use with your keyboard. If Chrome is showing a desktop view, turn off **Desktop site** and reload. The button checks the Android version reported by your browser. Android enforces the minimum version during installation. Direct GitHub assets remain public.

[APK checksum](https://a-nn-iartsy.github.io/go-reconnect/?guide=61#checksum) | [Build from source](getting-started.md#build-from-source) | [Changelog](CHANGELOG.md)

## Test results

**0.6.1 Preview needs a physical keyboard wake test.** All 20 simulated Android 17 setup cases passed. They cover permission recovery, selection, simulated approval and losing the input connection during setup. [Preview test details](PREVIEW.md)

These earlier results are for JLab GO Keys on a Galaxy Tab S9 FE running Android 17.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

Other keyboards, including Classic and dual-mode devices, still need testing. [Try three natural wakes](COMPATIBILITY.md#try-it) or [report a result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Reports are public. Omit addresses, serial numbers, screenshots, logs and anything you typed.

## How it works

GO Reconnect uses Android 17’s [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) to request a connection for a paired device you approve. It waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. While auto-reconnect is on, a request on a live link suppresses new automatic attempts for 60 seconds. An offline manual request does not start that cooldown. Android may make its own attempts. If the link stays down, check Bluetooth settings before retrying.

The app requires Android companion device support. Its background service checks Bluetooth and keyboard registration. Only the focused test box checks for “hello”. It keeps a temporary count of matched letters. No typed text is saved or sent. The app has no internet permission. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The source and APK are licensed under [Apache 2.0](LICENSE). Keep the applicable credits when redistributing. The original 0.3 source archive predates the license files. See [NOTICE](NOTICE) and the license files attached to each release.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
