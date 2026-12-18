<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Android 17 killed your keyboard’s auto-reconnect? Wake it up."></picture>

# GO Reconnect

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because every time I stopped to look at what I was making, I’d come back to a keyboard that needed another trip to Bluetooth settings.

## Download

| Version | Keyboard | Install | Source |
| --- | --- | --- | --- |
| [0.3](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) | JLab GO Keys only | [Signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [v0.3](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| [0.4 beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) | Choose one paired keyboard. Other brands are untested. | [Signed beta APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [v0.4](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

[Installation guide](getting-started.md#install-the-apk) · [Build from source](getting-started.md#build-from-source) · [Troubleshooting](getting-started.md#if-you-get-stuck)

## Setup

### Before we begin

Installing GO Reconnect on a Samsung Galaxy? Since the APK comes from outside Google Play, **My Files** needs permission to **Install unknown apps**. **Auto Blocker** must be off during installation.

<details>
<summary>Not sure how your Galaxy is set up? <strong><em>Click here</em></strong> to check or change these settings.</summary>
<p><strong>Detailed steps for GO Reconnect</strong></p>
<p>Use <strong>My Files</strong> for installation, even if you downloaded the APK in Chrome or Samsung Internet. Leave both browser permissions unchanged. No computer or USB debugging is required.</p>
<ol>
<li><strong>Download the APK.</strong> On the Galaxy that uses your keyboard, download <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk">go-reconnect-0-3.apk</a> for JLab GO Keys or <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk">go-reconnect-0-4-preview.apk</a> for the 0.4 beta. Wait for the download to finish. Leave the file closed.</li>
<li><strong>Check Auto Blocker.</strong> Open <strong>Settings → Security and privacy → Auto Blocker</strong>. If it’s on, temporarily switch it <strong>off</strong> only if you trust the APK. If it’s already off, leave it off.</li>
<li><strong>Allow My Files to install the APK.</strong> In <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and open it. Find <strong>My Files</strong>. If its switch is off, turn it <strong>on</strong>. If it’s already on, leave it on. Leave every other app unchanged.</li>
<li><strong>Install GO Reconnect.</strong> Open <strong>My Files → Downloads</strong>. Tap the filename you chose in step 1, then tap <strong>Install</strong>. When installation finishes, tap <strong>Done</strong>.</li>
<li><strong>Restore your settings.</strong> If you turned on My Files in step 3, go back to <strong>Install unknown apps</strong> and turn <strong>My Files off</strong>. If you turned off Auto Blocker in step 2, go back to <strong>Security and privacy → Auto Blocker</strong> and turn it <strong>on</strong>.</li>
<li><strong>Open the app.</strong> Launch <strong>GO Reconnect</strong> for 0.3 or <strong>GO Reconnect 0.4 Preview</strong> for the beta. Continue with keyboard setup.</li>
</ol>
<p>Keep Google Play Protect on. If a required switch is greyed out, Play Protect flags the APK, or you cancel installation, stop and follow step 5 to restore your settings.</p>
<p><a href="https://www.samsung.com/us/support/troubleshoot/TSG10001914/#cannot-install-an-app-from-an-unknown-source">Samsung’s official guide — simplified overview</a> (optional)</p>
</details>

**Start with the keyboard awake, paired and connected.** Let it sleep after setup.

1. Install the APK using the Galaxy steps above or the [Android installation guide](getting-started.md#install-the-apk). If both versions are installed, stop monitoring in the other one first.
2. Confirm your keyboard shows **Connected** in Bluetooth settings. Open GO Reconnect and tap **Enable**.
3. Allow **Nearby devices**. In 0.4, choose your connected keyboard. Confirm it in Android’s companion prompt if asked.
4. Leave Bluetooth on. After the keyboard sleeps, press **any key**, pause a moment and type in a note. The first key may just wake it.

## Test results

I tested both versions with **JLab GO Keys on a Samsung Galaxy Tab S9 FE running Android 17**.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

0.4 adds a keyboard picker and handles Bluetooth LE and Classic separately. Classic and dual-mode keyboards still need hardware testing. [See the three-wake test](https://github.com/a-nn-iArtsy/go-reconnect/blob/v0.4/COMPATIBILITY.md) or [report your result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Please keep addresses, serial numbers and anything you typed out of public reports.

## How it works

GO Reconnect waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. Automatic requests are at least 60 seconds apart. Android may make its own attempts. If the link stays down, wake the keyboard and tap **Reconnect now** once.

The app requires Android companion device support. It checks Bluetooth and keyboard registration without reading keystrokes or requesting internet access. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original GO Reconnect software is licensed under the [Apache License 2.0](LICENSE). This includes the [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) at commit `564ca794415bc0efc69fcc82ffd9f76dc3302631` and the [signed 0.3 APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3). When redistributing, include the license, retain applicable [NOTICE](NOTICE) credits and identify modified files as described in section 4. No rights to use A.nn.I branding are granted beyond the uses described in section 6.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
