[![GO Reconnect — Android 17 killed your keyboard’s auto-reconnect? Wake it up.](docs/wake.svg)](https://a-nn-iartsy.github.io/go-reconnect/#replay)

# GO Reconnect

**JLab GO Keys won’t reconnect after sleep on Android 17?** GO Reconnect helps your tablet recognize the keyboard again when it wakes. Tap any key, give it a moment, then type.

[**Install the APK or build from source · Full guide for 0.3 and 0.4**](getting-started.md)

[**Download GO Reconnect 0.3 APK**](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) · [Setup](#setup) · [Release notes and checksum](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) · [Interactive demo](https://a-nn-iartsy.github.io/go-reconnect/#replay)

**Test build for JLab GO Keys.** Tested on a Samsung Galaxy Tab S9 FE with Android 17. Version 0.3 restored typing after a keyboard power cycle. Natural sleep and wake worked on 0.2 and still need confirmation on 0.3.

**Trying another keyboard?** The [0.4 public beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) lets you choose one paired Bluetooth keyboard on Android 17. So far I’ve tested JLab GO Keys on a Galaxy Tab S9 FE. [Beta setup and source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4#setup) · [Compatibility and test results](https://github.com/a-nn-iArtsy/go-reconnect/blob/v0.4/COMPATIBILITY.md)

## Setup

**Start with the keyboard awake, paired and connected.** Let it sleep after setup.

1. Connect your JLab GO Keys in the tablet’s Bluetooth settings. Keep the existing pairing if you already have one.
2. Install the APK on the tablet. Open **GO Reconnect** and tap **Enable**.
3. Allow **Nearby devices** and confirm the keyboard when prompted. If multiple keyboards appear, choose the one marked **Connected**.
4. Leave Bluetooth on. After the keyboard sleeps, tap **any key**, wait a moment, then type in a note.

The first press may only wake the keyboard. Try Shift to avoid losing the first letter of a word.

## If you still can’t type

- **Keyboard disconnected** — Wake the keyboard and tap **Reconnect now** in the app. After restarting the tablet, tap **Enable** if monitoring has stopped.
- **Connected but no text appears** — Try a local note. If that works, check the app you were using. Apps that intercept keyboard input can also interfere with typing.
- **To turn the helper off** — Tap **Stop monitoring** in GO Reconnect or **Stop** in its notification.

## Compatibility and privacy

This build looks for JLab GO Keys and requires Android 17 with companion device support. Other keyboard brands are unsupported.

GO Reconnect waits while the keyboard is offline. Once Bluetooth returns, it can request a connection once if Android still hasn’t recognized the keyboard after 750 milliseconds. Automatic requests are at least a minute apart. Android can still make its own attempts.

Nearby devices allows Bluetooth access. The companion prompt confirms which keyboard to monitor. Notifications show connection status. The app doesn’t read keystrokes or request internet access.

[Report an issue](https://github.com/a-nn-iArtsy/go-reconnect/issues/new) with the tablet model, Android version, keyboard model and symptoms. Omit Bluetooth addresses and personal information.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original GO Reconnect software is licensed under the [Apache License 2.0](LICENSE). This includes the [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) at commit `564ca794415bc0efc69fcc82ffd9f76dc3302631` and the [signed 0.3 APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3). When redistributing, include the license, retain applicable [NOTICE](NOTICE) credits and identify modified files as described in section 4. No rights to use A.nn.I branding are granted beyond the uses described in section 6.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
