# GO Reconnect on Android 17

## Install the APK

<p><strong>Step 1 · Connect your Bluetooth keyboard</strong></p>

<p>To start, you’ll need it paired and actively <strong>Connected</strong> (exactly as you’ve been having to do since the Android 17 update).</p>

<p>Press any key. In <strong>Settings</strong>, search for <strong>Bluetooth</strong>. On a Galaxy, go to <strong>Settings → Connections → Bluetooth</strong>. If it only says <strong>Paired</strong>, tap the keyboard name. Keep the existing pairing.</p>

<details>
<summary>First time pairing? See the Bluetooth screen</summary>
<p>Select the keyboard’s channel for this device. Put it in pairing mode, select its name under available devices and approve pairing. Wait for <strong>Connected</strong>. <a href="https://www.samsung.com/us/support/troubleshoot/TSG10013267/">Samsung’s pictures</a></p>
<p><a href="docs/setup/paired.png"><img src="docs/setup/paired.png" width="44%" alt="Android lists Desk Keys under Connected devices."></a></p>
</details>

<p><strong>2 · Download one APK on that phone or tablet</strong></p>

<p><a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk"><strong>0.3 · JLab GO Keys</strong></a> or <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk"><strong>0.4 beta · Choose your keyboard</strong></a>. Other brands are untested. No computer needed.</p>

<p>If Chrome says <strong>File might be harmful</strong>, check that the download came from this project on GitHub. Choose <strong>Download anyway</strong> only if you trust the file. Leave it closed. Keep Play Protect on.</p>

<p><strong>3 · Choose your phone or tablet below</strong></p>

<p>An APK is the app’s installer. Android needs permission to install it from outside Google Play. Open one row, then continue to step 4.</p>

<details>
<summary><strong>Samsung Galaxy</strong> · My Files and Auto Blocker</summary>
<ul>
<li>Open <strong>Settings → Security and privacy → Auto Blocker</strong>. If on, temporarily turn it off only for a trusted APK. It’s on by default on devices released with One UI 6.1.1. An upgrade can keep your previous setting.</li>
<li>In Settings, search for <strong>Install unknown apps</strong>. Open the result and wait for the list. Turn on <strong>My Files</strong> only. If it’s already on, leave it on.</li>
<li>If Chrome opened a prompt, close it and use My Files. Installing GO Reconnect never requires trusting a computer or USB connection. Cancel any unexplained <strong>Trust device</strong> prompt.</li>
</ul>
<p>Samsung screenshots · <a href="https://www.samsung.com/us/support/answer/ANS10003636/">Auto Blocker</a> · <a href="https://www.samsung.com/us/support/troubleshoot/TSG10001914/#cannot-install-an-app-from-an-unknown-source">Install unknown apps</a></p>
</details>

<details>
<summary><strong>Other Android devices</strong> · Files and app permissions</summary>
<p>Open your file manager and find the APK under <strong>Downloads</strong>. Remember the app’s name. In Settings, search for <strong>Install unknown apps</strong>, choose that file manager and turn on <strong>Allow from this source</strong> if off.</p>
<p>If the file manager isn’t listed, open the APK from Downloads. If Android offers <strong>Settings</strong>, use it to allow that source and go back. If it offers a one-time <strong>Continue</strong> warning, proceed only if you trust the file. Stop if installation is blocked.</p>
<p>Official help · <a href="https://support.google.com/pixelphone/answer/7391672?hl=en">Pixel</a> · <a href="https://support.lenovo.com/nz/en/solutions/ht513660-lenovo-android-tablets-frequently-asked-questions-faqs">Lenovo tablet pictures</a> · <a href="https://en-us.support.motorola.com/ci/fattach/get/89813448/1782302705/redirect/1/filename/motorola%2Bedge%2B-%2B2026.NA%2BRetail.UG.en-US.SSSC8F20654-A_web%2B%281%29.pdf#page=117">Motorola Edge (PDF)</a> · <a href="https://service.oneplus.com/us/search/search-detail?id=op450">OnePlus</a> · <a href="https://www.mi.com/global/support/article/KA-33144/">Xiaomi</a></p>
</details>

<p>If a switch is locked, Play Protect flags the APK or you cancel, stop and restore your settings in step 6.</p>

<p><strong>4 · Open Downloads</strong></p>

<p>Use <strong>My Files</strong> on Galaxy or the file manager from step 3. Tap <strong>go-reconnect-0-3.apk</strong> or <strong>go-reconnect-0-4-preview.apk</strong>. If you see <strong>Open with</strong>, choose the built-in <strong>Package Installer</strong> and <strong>Just once</strong> if offered.</p>

<p><strong>5 · Check the name and tap Install</strong></p>

<p>Look for <strong>GO Reconnect</strong> or <strong>GO Reconnect 0.4 Preview</strong>. Tap <strong>Install</strong>, then <strong>Done</strong>.</p>

<p><em>Pictures show 0.4 on an Android 17 emulator with a simulated keyboard called Desk Keys. Tap a picture to enlarge it.</em></p>

<p><a href="docs/setup/files.png"><img src="docs/setup/files.png" width="47%" alt="The 0.4 preview APK in Downloads."></a> <a href="docs/setup/install.png"><img src="docs/setup/install.png" width="47%" alt="Android shows GO Reconnect 0.4 Preview and the Install button."></a></p>

<p><strong>6 · Restore your settings</strong></p>

<p>Return to <strong>Install unknown apps</strong>. Turn off the file manager permission if you enabled it. On Galaxy, turn <strong>Auto Blocker</strong> back on if you switched it off. This won’t uninstall the app.</p>

## Set up your keyboard

<p><strong>7 · Open GO Reconnect and tap Enable</strong></p>

<p>Wake the keyboard again and check it’s connected. If you have both versions, stop monitoring in the other one first.</p>

<p><strong>8 · Allow Nearby devices</strong></p>

<p>Tap <strong>Allow</strong> so the app can find your keyboard. Notifications are optional.</p>

<p><a href="docs/setup/enable.png"><img src="docs/setup/enable.png" width="47%" alt="GO Reconnect with monitoring off and the Enable button."></a> <a href="docs/setup/nearby.png"><img src="docs/setup/nearby.png" width="47%" alt="Android asks to find and connect to nearby devices."></a></p>

<p><strong>9 · Choose your keyboard</strong></p>

<p>0.3 finds JLab GO Keys automatically. In 0.4, tap the keyboard marked <strong>Connected</strong>. If two names match, turn the other keyboard off and reopen the list.</p>

<p><strong>10 · Approve the matching name</strong></p>

<p>If Android asks, check the name and tap <strong>Allow</strong> or <strong>Monitor</strong>, whichever it displays.</p>

<p><a href="docs/setup/picker.png"><img src="docs/setup/picker.png" width="47%" alt="Desk Keys shows Connected in the 0.4 keyboard list."></a> <a href="docs/setup/approve.png"><img src="docs/setup/approve.png" width="47%" alt="Android asks to allow access to Desk Keys."></a></p>

<p><strong>See Stop monitoring? You’re good to go!</strong> Leave that button alone. Close the screen with Back or Home. After sleep, press <strong>any key</strong>, wait a moment and keep typing. No note required.</p>

<details>
<summary>See the finished screen</summary>
<p><a href="docs/setup/ready.png"><img src="docs/setup/ready.png" width="44%" alt="Stop monitoring means GO Reconnect is running."></a></p>
</details>

<p><strong>After restarting Android</strong>, wake the keyboard, reopen 0.3 or 0.4 and tap <strong>Enable</strong>. <a href="https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#background-and-restart">Background and restart help</a></p>

## Background and restart

- **During everyday use** · Leave Bluetooth on and your keyboard paired. The keyboard can sleep and disconnect. Press **any key**, wait a moment and continue in the app you were using. The first key can just wake the keyboard.
- **After a phone or tablet restart** · Versions 0.3 and 0.4 don’t start automatically. Unlock the device, wake the keyboard, open GO Reconnect and tap **Enable**. If you already see **Stop monitoring**, leave it running.
- **If Samsung keeps pausing the app** · Go to **Settings → Battery → Background usage limits → Never auto sleeping apps**. Tap **+**, choose the version of GO Reconnect you use and tap **Add**. This optional setting can increase battery use. It does not start the app after a reboot. [Samsung’s battery guide](https://www.samsung.com/us/support/answer/ANS10002534/).
- **To turn it off** · Tap **Stop monitoring** in the app or **Stop** in its notification.

## Test a wake

**Optional.** Let the keyboard sleep naturally. Press any key, pause briefly, then resume typing wherever you normally work. If text appears without opening Bluetooth settings or tapping **Reconnect now**, the wake worked. No special app or test message is required.

## If you get stuck

| What you see | What to do |
| --- | --- |
| The keyboard is missing in 0.4 | Wake it, connect it and tap **Enable** again. Some devices report an unexpected name or type and may still be missing. |
| The app is unsure which keyboard is active | Disconnect other keyboards, including a cover keyboard if possible. Stop monitoring and repeat setup with just the one you want. |
| Bluetooth stays disconnected after waking | Wake the keyboard and tap **Reconnect now** once. Automatic recovery needs the Bluetooth link to return first. |
| Bluetooth says connected but nothing types | Try another app. If typing works there, check the app or remote desktop session where typing failed. |
| You want to switch versions or keyboards | Stop monitoring in the current app, then enable the version and keyboard you want. After restarting Android, open the app and tap **Enable**. |

[See the 0.4 test results and report a wake](https://github.com/a-nn-iArtsy/go-reconnect/blob/beta-0.4/COMPATIBILITY.md). Reports are public. Please leave out addresses, serial numbers, screenshots, logs and anything you typed.

## Choose a version

| If you have… | Use | Download | Code |
| --- | --- | --- | --- |
| JLab GO Keys | 0.3 | [Signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| Another paired Bluetooth keyboard, or you want to test the picker | 0.4 public beta | [Signed preview APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [v0.4 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

I tested JLab GO Keys on a Samsung Galaxy Tab S9 FE. Other keyboards and Android devices still need testing.

## Build from source

The included build script uses **Windows PowerShell** and Windows key storage. You can read the code on any platform. You don’t need the keyboard connected while compiling.

1. Download and extract the [0.3 source ZIP](https://github.com/a-nn-iArtsy/go-reconnect/archive/refs/tags/v0.3.zip) or [0.4 source ZIP](https://github.com/a-nn-iArtsy/go-reconnect/archive/refs/tags/v0.4.zip). Choose the tag for the version you want.
2. Install JDK 21 with its `bin` directory on PATH. In Android Studio’s SDK Manager, install **Android SDK Platform 37.0** and **Android SDK Build-Tools 36.0.0**. If needed, enable **Show Package Details**. Note the Android SDK location.
3. Open Windows PowerShell in the extracted folder containing `build.ps1` and `AndroidManifest.xml`. Review the script. Set the SDK path below to your actual location and run it.

```powershell
$Sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
Test-Path "$Sdk\platforms\android-37.0\android.jar"
Test-Path "$Sdk\build-tools\36.0.0\apksigner.bat"
javac -version
.\build.ps1 -Sdk $Sdk
```

Both path checks should return `True`. The script runs the host tests with assertions, builds the app, signs it with a local key and checks the signature and alignment. Look for `build\GO-Reconnect.apk` (0.3) or `build\GO-Reconnect-Preview.apk` (0.4).

4. Copy your APK to your Android device, open it and install it. Your locally signed build uses a different key from the published APK, so it can’t update that APK in place. Use a separate test device if you want to keep the published installation untouched. Keep your local signing files private.
5. Wake the paired keyboard and check Bluetooth shows **Connected**. [Set up your keyboard](#set-up-your-keyboard) and optionally [test a wake](#test-a-wake). Passing the build tests doesn’t verify a physical keyboard.

Created by [A.nn.I](https://github.com/a-nn-iArtsy) · [License](LICENSE) · [Credits](NOTICE)
