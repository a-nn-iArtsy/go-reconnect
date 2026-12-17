[![GO Reconnect — Android 17 killed your keyboard’s auto-reconnect? Wake it up.](docs/wake.svg)](https://a-nn-iartsy.github.io/go-reconnect/#replay)

# GO Reconnect

**JLab GO Keys won’t reconnect after sleep on Android 17?** GO Reconnect helps your tablet recognize the keyboard again when you wake it. Tap any key, give it a moment, then type.

I built this after updating my Galaxy Tab S9 FE. I’d stop typing to look at something I was working on. Five minutes later, I’d have to open Bluetooth settings just to make the next edit.

**0.3 is a test build for JLab GO Keys.** I verified that typing came back after I switched the keyboard off and on. I tested natural sleep on 0.2 and still need to repeat that test on 0.3.

[Download the signed 0.3 APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) · [Release notes and checksum](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) · [Replay the animation](https://a-nn-iartsy.github.io/go-reconnect/#replay)

## Setup

1. Connect your JLab GO Keys in the tablet’s Bluetooth settings. If it’s already paired, leave it paired.
2. Install the APK on the tablet. Open **GO Reconnect** and tap **Enable**.
3. Allow **Nearby devices** and confirm the keyboard when Android asks. If you see multiple entries, choose the one marked **Connected**.
4. Leave Bluetooth on. When the keyboard sleeps, open a note, tap **any key**, wait a moment and try typing.

I use Shift because the first press can go toward waking the keyboard. I’d rather lose a Shift press than the first letter of my sentence.

## What I tested

Both tests used JLab GO Keys and a Samsung Galaxy Tab S9 FE running Android 17. I checked that I could type in Google Keep.

| Version | Test | Result |
| --- | --- | --- |
| 0.3 | Keyboard switched off for 112 seconds | The app made zero reconnect requests while it was off. I turned it on and typed without opening Bluetooth settings. |
| 0.2 | Keyboard left idle until it fell asleep | Typing worked after wake. The app made four reconnect requests while I was waiting. |

I haven’t measured battery use or tested other tablets. This build only looks for JLab GO Keys.

## Why I changed how it reconnects

During the sleep test I watched my tablet try to connect, fail and try again. I finally opened Keep and pressed a key. That little blue light flashed a second time and I could type.

**I wanted my keyboard to sleep. I just wanted it to wake up when I needed it.**

In 0.3, GO Reconnect waits for the Bluetooth link to return. If Android still hasn’t registered a keyboard after 750 milliseconds, the app can request a connection once. Automatic requests are at least a minute apart. Android can still make its own attempts.

## If you still can’t type

- **The keyboard stays disconnected.** Wake it and tap **Reconnect now**. After a tablet restart, open the app and tap **Enable** if monitoring stopped.
- **Bluetooth says “Connected” but nothing types.** Try a local note. If that works, check the app you were using. I also ran into a separate issue with Shadow PC’s accessibility service on my tablet. Turning it off restored typing in Keep without reconnecting Bluetooth.

## Permissions and privacy

Nearby devices lets the app check Bluetooth. Android’s companion prompt confirms which keyboard to monitor. Notifications show connection status and let you stop monitoring. You can also tap **Stop monitoring** in the app.

GO Reconnect checks whether Android recognizes a keyboard. It doesn’t read your keystrokes or request internet access. It requires Android 17 and companion device support.

## Can you help test 0.3?

Leave the keyboard switched on and let it fall asleep on its own. When you come back, can you tap a key and type in a note without opening Bluetooth settings?

[Share your result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new) with your tablet model, Android version, keyboard model and what happened after the first press. A successful test helps too. Please leave out Bluetooth addresses and anything you typed.

## Build and credits

Use JDK 21, Android SDK platform 37.0 and build tools 36.0.0. Run `./build.ps1` in Windows PowerShell. Local builds use your own signing identity.

I adapted the connection approach from [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. I’m not affiliated with JLab or Samsung.
