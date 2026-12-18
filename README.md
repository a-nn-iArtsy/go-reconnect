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

<details>
<summary><strong>Samsung Galaxy · Detailed steps for GO Reconnect</strong></summary>
<p>Use <strong>My Files</strong> to open the download, even if you downloaded it in Chrome or Samsung Internet. Leave both browser permissions unchanged.</p>
<ol>
<li>Download the signed APK above. Close the browser when the download finishes.</li>
<li>Open <strong>My Files → Downloads</strong>. Tap <strong>go-reconnect-0-3.apk</strong> for 0.3 or <strong>go-reconnect-0-4-preview.apk</strong> for the 0.4 beta.</li>
<li>When you see <strong>Install</strong>, tap it. If installation succeeds, skip straight to step 6.</li>
<li><strong>Blocked by Auto Blocker?</strong> Only when the warning names Auto Blocker, open <strong>Settings → Security and privacy → Auto Blocker</strong> and temporarily switch it <strong>off</strong>. Return to <strong>My Files → Downloads</strong> and tap the same APK again.</li>
<li><strong>Asked to allow installs from My Files?</strong> Open <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and select it. Turn <strong>on</strong> the switch beside <strong>My Files</strong> only. Return to <strong>My Files → Downloads</strong>, tap the same APK and tap <strong>Install</strong>.</li>
<li><strong>Restore your settings.</strong> If you enabled My Files in step 5, turn it <strong>off</strong> under <strong>Install unknown apps</strong>. If you disabled Auto Blocker in step 4, turn it back <strong>on</strong>. Do this even if you cancel installation.</li>
</ol>
<p>Keep Google Play Protect on. If it flags the APK as harmful, stop and restore your settings.</p>
<p><a href="https://www.samsung.com/us/support/troubleshoot/TSG10001914/#cannot-install-an-app-from-an-unknown-source">Samsung’s official guide — simplified overview</a> (optional)</p>
</details>

**Start with the keyboard awake, paired and connected.** Let it sleep after setup.

1. Type a few words in a local note to confirm the keyboard works.
2. Install the APK on your Android device. On a Samsung Galaxy, expand **Samsung Galaxy · Detailed steps for GO Reconnect** above. Open GO Reconnect and tap **Enable**. If both versions are installed, stop monitoring in the other one first.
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
