<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Keyboard won't reconnect after sleep? Wake it up."></picture>

# GO Reconnect

**[Download GO Reconnect 0.7 Preview for Android 17 or newer](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=7#install)**

This updates 0.6 and 0.6.1 in place. The preview installs as **GO Ready Test** alongside [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). In 0.6.1, use **Help & options → Turn off auto-reconnect** before updating. Stop any older monitor first.

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because I couldn’t find a fix after the Android 17 update. I’d pause just long enough to look at what I was making and end up back in Bluetooth settings. By what felt like my 50th manual reconnect on day one, I was fed up.

Turns out, I was meant to help make one, too.

I still don’t know why my keyboard stopped reconnecting. But the same update introduced [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()), the very feature I used to get it working again. Go figure, right?

## Setup

1. Open **GO Ready Test**. Tap **Set up auto-reconnect** if shown and allow **Nearby devices**. With one ready keyboard, setup continues after permission.
2. If the keyboard is missing, tap **Bluetooth settings**. Pair again only if you unpaired it. Connect it and return to the app. If you see **Use**, tap the correct keyboard. Approve the matching name if Android asks.
3. Once **Auto-reconnect is on**, try typing **hello** in the box. Tap **No thanks** to finish setup or **Start 5-minute test** to try a wake. Either way, auto-reconnect stays on.

Keep the screen open and the keyboard untouched. Pressing a key on the selected keyboard, switching apps or turning Bluetooth off interrupts the timer. Choose **Yes, reset timer** or **No, finish setup**. At five minutes, press **Shift** once, wait a moment, then type **hello**. **Typing works!** confirms input after the wait. It cannot prove that the keyboard slept. To repeat, tap **Help & options → Test my keyboard**. [Troubleshooting](getting-started.md#if-you-get-stuck) · [Restart instructions](getting-started.md#background-and-restart)

<img src="docs/preview/typing.png" width="32%" alt="Optional wake test."> <img src="docs/preview/finish.png" width="32%" alt="Setup complete with help and feedback.">

*0.7 preview screens rendered in an Android 17 simulation.*

## Download

Use the [Android download button](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=7#install) in Chrome on the Android 17 or newer device you use with your keyboard. If Chrome is showing a desktop view, turn off **Desktop site** and reload. The button checks the Android version reported by your browser. Android enforces the minimum version during installation. Direct GitHub assets remain public.

[APK checksum](https://a-nn-iartsy.github.io/go-reconnect/?guide=7#checksum) | [Build from source](getting-started.md#build-from-source) | [Changelog](CHANGELOG.md)

## Test results

**0.7 Preview needs a physical keyboard wake test.** All 27 simulated Android 17 setup cases passed. They cover permission recovery, selection, simulated approval and losing the input connection during setup. [Preview test details](PREVIEW.md)

These earlier results are for JLab GO Keys on a Galaxy Tab S9 FE running Android 17.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

Other keyboards, including Classic and dual-mode devices, still need testing. [Try three natural wakes](COMPATIBILITY.md#try-it) or [report a result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Reports are public. Omit addresses, serial numbers, screenshots, logs and anything you typed.

## How it works

GO Reconnect uses Android 17’s [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()) to request a connection for a paired device you approve. It waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. While auto-reconnect is on, a request on a live link suppresses new automatic attempts for 60 seconds. An offline manual request does not start that cooldown. Android may make its own attempts. If the link stays down, check Bluetooth settings before retrying.

The optional timer checks for key presses from the selected keyboard only while the test is on screen. It does not record the keys. The app requires Android companion device support. Its background service checks Bluetooth and keyboard registration. Only the focused test box checks for “hello”. It keeps a temporary count of matched letters. No typed text is saved or sent. The app has no internet permission. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The source and APK are licensed under [Apache 2.0](LICENSE). Keep the applicable credits when redistributing. The original 0.3 source archive predates the license files. See [NOTICE](NOTICE) and the license files attached to each release.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
