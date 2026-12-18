<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Android 17 killed your keyboard’s auto-reconnect? Wake it up."></picture>


# GO Reconnect

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because I couldn’t find a fix after the Android 17 update. I’d pause just long enough to look at what I was making and end up back in Bluetooth settings. By what felt like my 50th manual reconnect on day one, I was fed up.

Turns out, I was meant to help make one, too.

I still don’t know why my keyboard stopped reconnecting. But the same update introduced [<code>BluetoothDevice.connect()</code>](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#connect()), the very feature I used to get it working again. Go figure, right?

[**Start here · Step 1 — connect your keyboard**](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk) · Choose the 0.4 preview APK in step 2.

[**Download signed 0.4 beta APK**](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) · [Illustrated setup](https://a-nn-iartsy.github.io/go-reconnect/#start) · [Keyboard setup](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#set-up-your-keyboard) · [Release notes and checksum](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) · [Source code](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) · [Changelog](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/CHANGELOG.md)

**Android 17 · One paired Bluetooth keyboard at a time.** This beta lets you choose keyboards from different brands. So far I’ve tested JLab GO Keys on a Galaxy Tab S9 FE. Pair the keyboard in Android’s Bluetooth settings and keep it awake and connected during setup.

## Did it wake up?

On my tablet the JLab was disconnected for **2 hours and 32 minutes**. I saw no active reconnect requests from 0.4 while it was offline. Once Bluetooth came back, the app asked Android to reconnect once. That little blue light is nice, but the part I care about is that I could type in Google Keep again.

That’s one successful wake. If you have another keyboard that needs a trip to Bluetooth settings after a break, I’d love to know how yours does.

[**See compatibility and run the three-wake test**](COMPATIBILITY.md) · [Report a result, even if setup failed](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml)

## Setup

[Install the APK](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk) · [Keyboard setup](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#set-up-your-keyboard) · [Background and restart](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#background-and-restart) · [Troubleshooting](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#if-you-get-stuck) · [Build from source](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#build-from-source)

1. Pair your keyboard in the tablet or phone’s Bluetooth settings. Wake it and check that Bluetooth settings show **Connected**.
2. If you use [0.3 for JLab GO Keys](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3), tap **Stop monitoring** there first. You can keep both installed. Only run one at a time.
3. Install the 0.4 APK on the Android device. Open **GO Reconnect 0.4 Preview** and tap **Enable**.
4. Allow **Nearby devices**. Notifications are optional. Choose your connected keyboard, then confirm it in Android’s companion prompt.
5. When the keyboard sleeps, tap **any key**, give it a moment and resume typing. The first press may only wake it.

To switch keyboards, tap **Stop monitoring**, then **Enable** and choose again. To go back to 0.3, stop monitoring in 0.4 first. After a reboot, open the version you want and tap **Enable**. If you see **Stop monitoring**, you’re good to go.

## If you still can’t type

- **Missing from the list?** Connect the keyboard first, then tap **Enable** again. Some models don’t identify themselves as keyboards. A dual-mode keyboard needs one identifiable active connection during setup.
- **Still disconnected?** Wake it and try **Reconnect now** once. The automatic request needs the Bluetooth link to come back first.
- **Connected but no text?** Check whether another app accepts typing. If only one app fails, check that app’s input settings. GO Reconnect can’t tell if your words reached the app.
- **Keyboard identity uncertain?** Disconnect other keyboards, wake the one you want and set it up again. The app skips automatic recovery when it can’t distinguish active inputs reliably.

## How it works

For Bluetooth Low Energy (BLE), the app keeps a passive connection request registered with Android. For Bluetooth Classic, it listens for connection changes. Classic and dual-mode behavior still need hardware testing.

Once the selected link returns, GO Reconnect gives Android 750 milliseconds to register the keyboard. If it’s still missing, the app can request a connection once. Automatic requests have a 60-second cooldown. Android may make its own attempts. I haven’t measured battery use.

**Privacy** · The app stores the selected keyboard’s address, connection type and an input identifier when available on your device. It doesn’t read keystrokes or request internet access. The notification lets you stop monitoring. Feedback is voluntary and public on GitHub.

## Build from source

Use JDK 21, Android SDK platform 37.0 and build tools 36.0.0. Run `./build.ps1` in Windows PowerShell. It runs the host tests and signs a local build with its own key. A self-signed build cannot update the published APK in place.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original GO Reconnect 0.4 source and signed preview APK are licensed under the [Apache License 2.0](LICENSE). Keep the applicable [NOTICE](NOTICE) credits when redistributing. See section 4 for redistribution terms and section 6 for trademark limits.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
