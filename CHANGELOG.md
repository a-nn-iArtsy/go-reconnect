# Changelog

[Setup guide](https://a-nn-iartsy.github.io/go-reconnect/?guide=7#start) · [All downloads](https://github.com/a-nn-iArtsy/go-reconnect/releases)

## 0.7 Preview

- The original animated switch and key now play in GO Ready Test.
- One ready keyboard can proceed directly after the first setup tap and Nearby devices permission. Android may still ask you to confirm. Multiple keyboards get a choice.
- An optional five-minute wake test offers a reset if interrupted. Skip it to finish setup immediately. Auto-reconnect stays on either way.
- Help, feedback and the official GitHub project are available from the finish screen.

## 0.6.1 Preview

GO Ready Test now calls background connection help **Auto-reconnect**. Type **hello** in the app to test your physical keyboard. **Help & options** explains when to retry once, connect manually, enable notifications or switch off background help. The test keeps only a temporary count of matched letters. No new permissions are required.

## 0.6 Preview

The website now offers **GO Ready Test**, a separate test install for Android 17 or newer. Setup checks the live Bluetooth connection and looks for a matching external keyboard input before offering monitoring. Stop any older monitor first. Version 0.5 remains available in Releases.

## Website update | Check the keyboard before setup

The guide shows what **Connected** looks like, how to check typing in a note and how to reopen the installer after visiting Settings. No app update is needed for these instructions.

## Website update | Android-only download notice

Computer users now see a single notice directing them back to the repository on Android 17 or newer. The website no longer opens a sharing menu. The APK remains at 0.5.

## Website update | Open on Android

On computers, including Shadow PC, **Share to Android** opens the system share menu when supported. If sharing is unavailable, the page shows other ways to open the setup link. The app stays at 0.5.

## Website update | Copy the setup link

Use the two-page icon beside the address to copy the Android setup URL as plain text. If the browser blocks copying, the page selects the link for manual copying. The download rules and app version stay the same.

## Website update | Android version check

Download starts with one tap if the browser reports Android 17 or newer. Other browsers see instructions. [Tablet Chrome may identify as Linux in desktop mode](https://developer.chrome.com/blog/desktop-mode). Turn off **Desktop site** on the Android device to retry. This replaces the earlier keyboard checklist. The APK stays at 0.5.

## Website update | Keyboard check before download

The first click opens a dialog. Windows users get instructions for switching to Android. On Android, the download dialog shows how to connect the keyboard. You can install first and connect during setup. The site checks the platform again before requesting the APK. The guide now shows the checksum directly.

The app remains at 0.5. [Website history](https://github.com/a-nn-iArtsy/go-reconnect/commits/main/docs/)

## Website update | 2026-12-21

[Website code and history](https://github.com/a-nn-iArtsy/go-reconnect/commits/main/docs/) | [Android app 0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5)

The setup page now checks the browser before downloading. Windows users get a warning, steps for leaving Shadow PC and a QR code to open the guide on Android. The button only starts a download when the browser reports Android. Direct GitHub assets remain public.

The APK and its checksum are unchanged. Existing users can keep 0.5.

## [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5)

- One download updates 0.3. Stop the separate 0.4 Preview monitor before setup.
- Choose a connected keyboard and confirm setup with **Monitoring is on**. Open Bluetooth settings or recover a denied Nearby devices permission from the app.
- An offline manual request no longer consumes the next wake's automatic attempt. The existing cooldown for requests on a live link still applies.
- Physical sleep and wake on 0.5 remain unverified. Earlier hardware observations belong to their original versions below.

## [0.4 beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) · 2026-12-18

- Choose one paired Bluetooth keyboard instead of relying on a JLab model name. Check for **Connected** before selecting it.
- Track the selected keyboard separately from other input devices. When it can’t confirm a match, the app shows **Keyboard identity uncertain**.
- Handle Bluetooth Low Energy and Classic connections separately. Classic and dual-mode keyboards still need hardware testing.

**Tested** · On a Galaxy Tab S9 FE with JLab GO Keys, the app made no active reconnect requests during a 2-hour, 32-minute disconnect. It made one request when Bluetooth returned, and typing worked in Google Keep. That’s one observed recovery.

[Compare 0.3 to 0.4](https://github.com/a-nn-iArtsy/go-reconnect/compare/v0.3...v0.4) · [Keyboard test results](https://github.com/a-nn-iArtsy/go-reconnect/blob/beta-0.4/COMPATIBILITY.md)

## [0.3](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) · 2026-12-17

- First public release for JLab GO Keys on Android 17.
- Stopped repeated automatic reconnect attempts while the keyboard is offline. Once Bluetooth returns, the app gives Android 750 milliseconds to recognize the keyboard before requesting a connection.

**Tested** · With the keyboard switched off for 112 seconds, the app made zero reconnect requests. Typing worked again after power-on. A natural sleep test is still pending for this version.

[0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3)

## Known issue in both versions

Press **any key** to wake the keyboard first. Tapping **Reconnect now** while it’s asleep starts a 60-second cooldown. If Bluetooth returns during that minute, the app can miss the automatic reconnect. If typing still doesn’t work once the keyboard is awake and connected, tap **Reconnect now** once.

## Documentation updates

These changes did not replace either signed APK.

- **2026-12-18** · Added eight Android 17 screenshots, a shorter [README](https://github.com/a-nn-iArtsy/go-reconnect#go-reconnect) and a shared [step-by-step guide](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk). Clarified that Apache 2.0 covers both releases.
- **2026-12-17 to 2026-12-18** · Added separate Galaxy and other Android installation steps, manufacturer help links, restart instructions and a source build guide.

Release dates use UTC.
