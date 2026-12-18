<picture><img src="docs/wake.svg" width="100%" alt="GO Reconnect · Android 17 killed your keyboard’s auto-reconnect? Wake it up."></picture>

# GO Reconnect

A small Android 17 app that helps a paired Bluetooth keyboard reconnect after sleep.

I built this because every time I stopped to look at what I was making, I’d come back to a keyboard that needed another trip to Bluetooth settings.

## Setup

<p><strong>Step 1 · Start here</strong></p>

<p>To start, you will need to <em>connect your Bluetooth keyboard</em>. Have it paired and actively connected (exactly as you’ve been having to do since the Android 17 update).</p>

<p>Turn it on and press any key to wake it. If it switches between devices, select the channel for this phone or tablet. Open <strong>Settings</strong>, search for <strong>Bluetooth</strong> and open it. On Samsung, go to <strong>Settings → Connections → Bluetooth</strong>.</p>

<ul>
<li><strong>Already paired?</strong> Look for your keyboard’s name. If it says <strong>Connected</strong>, you’re ready. If it only says <strong>Paired</strong>, tap its name and wait for <strong>Connected</strong>. Keep the existing pairing.</li>
<li><strong>First time pairing?</strong> Put the keyboard in pairing mode using its pairing button or key combination. Tap its name in the available devices list and follow Android’s pairing prompt. Wait for <strong>Connected</strong>.</li>
</ul>

<p><strong>Steps 2–7 · Tap one row below.</strong> Choose the brand of your phone or tablet and follow that list in order. You’ll download the APK (the app) in step 2. No computer, USB debugging or source code required. Android needs permission to install apps from outside Google Play. You’ll restore any settings you change before opening GO Reconnect.</p>

<details>
<summary><strong>Samsung Galaxy</strong> · My Files and Auto Blocker</summary>
<p>These steps use <strong>My Files</strong>. If you already tapped <strong>Open</strong> in Chrome, close the prompt and use My Files below. The permission follows the app opening the APK, so opening it directly from Chrome would require Chrome’s permission instead.</p>
<ol start="2">
<li><strong>Download the APK.</strong> Tap <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk">go-reconnect-0-3.apk</a> for JLab GO Keys. For another keyboard or to try the beta, tap <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk">go-reconnect-0-4-preview.apk</a>. Download only one file. <br>If Chrome says <strong>File might be harmful</strong>, check that you started the download from this project’s GitHub release and that the filename matches. Choose <strong>Download anyway</strong> only if you trust the source. On my Galaxy I also saw <strong>Trust device</strong>. Don’t approve a computer, USB connection or unfamiliar device to install this app. If the request is unclear, cancel it. <br>Wait for the download to finish. <strong>Leave the file closed.</strong> Skip the browser’s Open button.</li>
<li><strong>Check Auto Blocker.</strong> Open <strong>Settings → Security and privacy → Auto Blocker</strong>. Samsung <a href="https://www.samsung.com/us/support/answer/ANS10003636/">defaults it to On</a> on devices released with One UI 6.1.1. An upgrade can keep your earlier setting. Check your switch. If it’s on, temporarily turn it <strong>off</strong> only if you trust the APK. If it’s off, leave it off.</li>
<li><strong>Allow My Files to install the APK.</strong> In <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and open it. Wait for the app list to load. On my Tab S9 FE this took a while. Find <strong>My Files</strong>. If its switch is off, turn it <strong>on</strong>. If it’s already on, leave it on. Leave every other app unchanged.</li>
<li><strong>Install GO Reconnect.</strong> Swipe up from Home, search for <strong>My Files</strong> and open it. Tap <strong>Downloads</strong>, then tap the APK from step 2. If <strong>Open with</strong> appears, choose Android’s <strong>Package Installer</strong> and tap <strong>Just once</strong> if offered. My Galaxy showed three choices. You don’t need another installer. <br>For 0.4, look for <strong>GO Reconnect 0.4 Preview</strong> with the teal keyboard icon. For 0.3, look for <strong>GO Reconnect</strong>. If the name matches, tap <strong>Install</strong>, then <strong>Done</strong>.</li>
<li><strong>Restore your settings.</strong> If you turned on My Files in step 4, open <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and turn <strong>My Files off</strong>. If you turned off Auto Blocker in step 3, open <strong>Settings → Security and privacy → Auto Blocker</strong> and turn it <strong>on</strong>.</li>
<li><strong>Open the app.</strong> Open your apps list. Tap <strong>GO Reconnect</strong> for 0.3 or <strong>GO Reconnect 0.4 Preview</strong> for the beta. Continue to step 8 below both device lists.</li>
</ol>
<p><strong>Keep Google Play Protect on.</strong> If a required switch is greyed out, Play Protect flags the APK, or you cancel installation, stop and follow step 6 to restore your settings.</p>
<p><a href="https://www.samsung.com/us/support/troubleshoot/TSG10001914/#cannot-install-an-app-from-an-unknown-source">Samsung’s official guide — simplified overview</a> (optional)</p>
</details>

<details>
<summary><strong>Other Android devices</strong> · Install from your file manager</summary>
<p>These steps use the file manager on your Android 17 phone or tablet. The permission belongs to the app that opens the APK. Leave your browser permissions unchanged.</p>
<ol start="2">
<li><strong>Download the APK.</strong> Tap <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk">go-reconnect-0-3.apk</a> for JLab GO Keys. For another keyboard or to try the beta, tap <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk">go-reconnect-0-4-preview.apk</a>. Download only one file. <br>If Chrome says <strong>File might be harmful</strong>, check that you started the download from this project’s GitHub release and that the filename matches. Choose <strong>Download anyway</strong> only if you trust the source. <br>Wait for the download to finish. <strong>Leave the file closed.</strong> Skip the browser’s Open button.</li>
<li><strong>Identify the file manager.</strong> Open the app you use to browse files. Open <strong>Downloads</strong> and find the filename from step 2 without opening it. Note the app’s name. For example, if you’re using <strong>Files by Google</strong>, that’s the app to select next.</li>
<li><strong>Check the install permission.</strong> Open <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and open that result. Select the file manager from step 3. If <strong>Allow from this source</strong> is off, turn it on only if you trust the APK. If it’s already on, leave it on.</li>
<li><strong>Install GO Reconnect.</strong> Return to the same file manager, open <strong>Downloads</strong> and tap the APK from step 2. If <strong>Open with</strong> appears, select the built-in system installer. Its label varies by device. Check the app name matches your version, then tap <strong>Install</strong> and <strong>Done</strong>.</li>
<li><strong>Restore your settings.</strong> If you turned on the permission in step 4, return to <strong>Install unknown apps</strong>, select the same file manager and turn <strong>Allow from this source</strong> off.</li>
<li><strong>Open the app.</strong> Open your apps list. Tap <strong>GO Reconnect</strong> for 0.3 or <strong>GO Reconnect 0.4 Preview</strong> for the beta. Continue to step 8 below both device lists.</li>
</ol>
<p><strong>Keep Google Play Protect on.</strong> If the permission is locked, the file manager isn’t listed, Play Protect flags the APK or you cancel installation, stop and follow step 6 to restore your settings.</p>
<p><strong>Official manufacturer instructions (optional)</strong></p>
<ul>
<li><a href="https://support.google.com/pixelphone/answer/7391672?hl=en">Google Pixel</a> · Expand “Get apps from other sources”.</li>
<li><a href="https://support.lenovo.com/us/en/solutions/ht513660">Lenovo Android tablets</a> · FAQ HT513660, under Applications. Look for “Can I install apps from other sources?”</li>
<li><a href="https://en-us.support.motorola.com/ci/fattach/get/89813448/1782302705/redirect/1/filename/motorola%2Bedge%2B-%2B2026.NA%2BRetail.UG.en-US.SSSC8F20654-A_web%2B%281%29.pdf#page=117">Motorola Edge 2026</a> · User guide, PDF page 117, “Apps from the Internet”.</li>
<li><a href="https://service.oneplus.com/us/search/search-detail?id=op450">OnePlus</a> · See “The app cannot be installed”.</li>
<li><a href="https://www.mi.com/global/support/article/KA-33144/">Xiaomi</a> · See “Allow to install unknown Apps”.</li>
</ul>
<p>These guides cover installation permissions. Menu names vary by model and software version. I’ve tested GO Reconnect on a Galaxy Tab S9 FE only.</p>
</details>

### Set up your keyboard

<ol start="8">
<li><strong>Tap Enable.</strong> Keep the keyboard awake. If it fell asleep, press any key and check that Bluetooth shows <strong>Connected</strong> again. If another version of GO Reconnect is running, tap <strong>Stop monitoring</strong> there first. In the version you just installed, tap <strong>Enable</strong>. Allow <strong>Nearby devices</strong>. Notifications are optional. Choose <strong>Allow</strong> to see connection status and a Stop button.</li>
<li><strong>Check the keyboard.</strong> In 0.3, the app looks for JLab GO Keys automatically. In 0.4, tap your connected keyboard in the list. If two names match, turn off the other keyboard and reopen the list.</li>
<li><strong>Confirm monitoring.</strong> If Android asks to let GO Reconnect monitor a device, check that the name matches your keyboard before approving it. Tap <strong>Monitor</strong> if shown. If you already see <strong>Stop monitoring</strong>, setup is complete. Leave that button alone.</li>
</ol>

<p><strong>You’re good to go!</strong> Close the screen with Back or Home. Leave Bluetooth on and let your keyboard sleep normally. Press <strong>any key</strong> to wake it, wait a moment and keep typing wherever you were working. You don’t need to open a note or send anything.</p>

<p><strong>After restarting Android</strong>, unlock the screen, wake the keyboard, open GO Reconnect and tap <strong>Enable</strong> again. Versions 0.3 and 0.4 don’t start automatically.</p>

## Download

| Version | Keyboard | Install | Source |
| --- | --- | --- | --- |
| [0.3](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) | JLab GO Keys only | [Signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [v0.3](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| [0.4 beta](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) | Choose one paired keyboard. Other brands are untested. | [Signed beta APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [v0.4](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

[Install the APK](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk) · [Keyboard setup](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#set-up-your-keyboard) · [Background and restart](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#background-and-restart) · [Troubleshooting](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#if-you-get-stuck) · [Build from source](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#build-from-source)

## Test results

I tested both versions with **JLab GO Keys on a Samsung Galaxy Tab S9 FE running Android 17**.

| Version | What I tried | What happened |
| --- | --- | --- |
| 0.3 | Switched the keyboard off for 112 seconds | No active reconnect requests while off. Typing worked in Google Keep after power returned. Natural sleep still needs testing on 0.3. |
| 0.4 beta | One wake after about 2 hours and 32 minutes disconnected | No active reconnect requests while offline. One request after Bluetooth returned. Typing worked in Google Keep. |

0.4 adds a keyboard picker and handles Bluetooth LE and Classic separately. Classic and dual-mode keyboards still need hardware testing. [See the three-wake test](https://github.com/a-nn-iArtsy/go-reconnect/blob/beta-0.4/COMPATIBILITY.md) or [report your result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml). Please keep addresses, serial numbers and anything you typed out of public reports.

## How it works

GO Reconnect waits for the Bluetooth link to return. If Android still hasn’t registered the keyboard after 750 milliseconds, the app can request a connection once. Automatic requests are at least 60 seconds apart. Android may make its own attempts. If the link stays down, wake the keyboard and tap **Reconnect now** once.

The app requires Android companion device support. It checks Bluetooth and keyboard registration without reading keystrokes or requesting internet access. Battery impact hasn’t been measured.

## License and credits

**GO Reconnect — Created by [A.nn.I](https://github.com/a-nn-iArtsy).** Copyright 2026 A.nn.I.

The original GO Reconnect software is licensed under the [Apache License 2.0](LICENSE). This includes the [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) at commit `564ca794415bc0efc69fcc82ffd9f76dc3302631` and the [signed 0.3 APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3). When redistributing, include the license, retain applicable [NOTICE](NOTICE) credits and identify modified files as described in section 4. No rights to use A.nn.I branding are granted beyond the uses described in section 6.

The connection approach draws on [BleHid Companion](https://github.com/abhishek-raj/windows-ble-hid/tree/6a1affbdd12fe2bf774ec75327c0a71b955a47c1/android/BleHid.Companion). Its [MIT notice](assets/BleHid-LICENSE.txt) is included.

GO Reconnect is an independent project. It is not affiliated with JLab or Samsung.
