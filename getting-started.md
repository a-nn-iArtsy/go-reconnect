# GO Reconnect on Android 17

**Set up while the keyboard is awake, paired and connected. Let it sleep after setup.**

If you just want to type again, [install the APK](#install-the-apk). It’s the Android app, ready to use. If you want to read, change or compile the code, [build from source](#build-from-source). Both paths end with the same [keyboard setup](#set-up-your-keyboard).

## Choose a version

| If you have… | Use | Download | Code |
| --- | --- | --- | --- |
| JLab GO Keys | 0.3 | [Signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| Another paired Bluetooth keyboard, or you want to test the picker | 0.4 public beta | [Signed preview APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [v0.4 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

I tested JLab GO Keys on a Samsung Galaxy Tab S9 FE. Other keyboards and Android devices still need testing. The app helps with reconnecting after sleep. Pair the keyboard in Android’s Bluetooth settings and keep it awake and connected during setup.

## Install the APK

### Before we begin

GO Reconnect comes from outside Google Play. Android needs your permission to install the APK. Choose your phone or tablet below to check the settings before opening the file. No computer or USB debugging required.

<details>
<summary><strong>Samsung Galaxy</strong> · My Files and Auto Blocker</summary>
<p>These steps use <strong>My Files</strong>. If you already tapped <strong>Open</strong> in Chrome, close the prompt and use My Files below. The permission follows the app opening the APK, so opening it directly from Chrome would require Chrome’s permission instead.</p>
<ol>
<li><strong>Download the APK.</strong> On the Galaxy that uses your keyboard, download <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk">go-reconnect-0-3.apk</a> for JLab GO Keys or <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk">go-reconnect-0-4-preview.apk</a> for the 0.4 beta. If Chrome says <strong>File might be harmful</strong>, check that you started the download from this project’s GitHub release and that the filename matches. Choose <strong>Download anyway</strong> only if you trust the source. On my Galaxy I also saw <strong>Trust device</strong>. Don’t approve a computer, USB connection or unfamiliar device to install this app. If the request is unclear, cancel it. Wait for the download to finish. Leave the file closed.</li>
<li><strong>Check Auto Blocker.</strong> Open <strong>Settings → Security and privacy → Auto Blocker</strong>. Samsung <a href="https://www.samsung.com/us/support/answer/ANS10003636/">defaults it to On</a> on devices released with One UI 6.1.1. An upgrade can keep your earlier setting. Check your switch. If it’s on, temporarily turn it <strong>off</strong> only if you trust the APK. If it’s off, leave it off.</li>
<li><strong>Allow My Files to install the APK.</strong> In <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and open it. Wait for the app list to load. On my Tab S9 FE this took a while. Find <strong>My Files</strong>. If its switch is off, turn it <strong>on</strong>. If it’s already on, leave it on. Leave every other app unchanged.</li>
<li><strong>Install GO Reconnect.</strong> In <strong>My Files → Downloads</strong>, tap the APK from step 1. If <strong>Open with</strong> appears, choose Android’s <strong>Package Installer</strong> and tap <strong>Just once</strong> if offered. My Galaxy showed three choices. You don’t need another installer. Check the app name before tapping <strong>Install</strong>. For 0.4, look for <strong>GO Reconnect 0.4 Preview</strong> with the teal keyboard icon. For 0.3, look for <strong>GO Reconnect</strong>. Tap <strong>Done</strong> when finished.</li>
<li><strong>Restore your settings.</strong> If you turned on My Files in step 3, go back to <strong>Install unknown apps</strong> and turn <strong>My Files off</strong>. If you turned off Auto Blocker in step 2, go back to <strong>Security and privacy → Auto Blocker</strong> and turn it <strong>on</strong>.</li>
<li><strong>Open the app.</strong> Launch <strong>GO Reconnect</strong> for 0.3 or <strong>GO Reconnect 0.4 Preview</strong> for the beta. Continue with keyboard setup.</li>
</ol>
<p>Keep Google Play Protect on. If a required switch is greyed out, Play Protect flags the APK, or you cancel installation, stop and follow step 5 to restore your settings.</p>
<p><a href="https://www.samsung.com/us/support/troubleshoot/TSG10001914/#cannot-install-an-app-from-an-unknown-source">Samsung’s official guide — simplified overview</a> (optional)</p>
</details>

<details>
<summary><strong>Other Android devices</strong> · Install from your file manager</summary>
<p>These steps use the file manager on your Android 17 phone or tablet. The permission belongs to the app that opens the APK. Leave your browser permissions unchanged.</p>
<ol>
<li><strong>Download the APK.</strong> On the Android device that uses your keyboard, download <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk">go-reconnect-0-3.apk</a> for JLab GO Keys or <a href="https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk">go-reconnect-0-4-preview.apk</a> for the 0.4 beta. If Chrome says <strong>File might be harmful</strong>, check that you started the download from this project’s GitHub release and that the filename matches. Choose <strong>Download anyway</strong> only if you trust the source. Wait for the download to finish. Leave the file closed.</li>
<li><strong>Identify the file manager.</strong> Open the app you use to browse files. Open <strong>Downloads</strong> and find the filename from step 1 without opening it. Note the app’s name. For example, if you’re using <strong>Files by Google</strong>, that’s the app to select next.</li>
<li><strong>Check the install permission.</strong> Open <strong>Settings</strong>, search for <strong>Install unknown apps</strong> and open that result. Select the file manager from step 2. If <strong>Allow from this source</strong> is off, turn it on only if you trust the APK. If it’s already on, leave it on.</li>
<li><strong>Install GO Reconnect.</strong> Return to the same file manager, open <strong>Downloads</strong> and tap the APK from step 1. If <strong>Open with</strong> appears, select the built-in system installer. Its label varies by device. Check the app name matches your version, then tap <strong>Install</strong> and <strong>Done</strong>.</li>
<li><strong>Restore your settings.</strong> If you turned on the permission in step 3, return to <strong>Install unknown apps</strong>, select the same file manager and turn <strong>Allow from this source</strong> off.</li>
<li><strong>Open the app.</strong> Launch <strong>GO Reconnect</strong> for 0.3 or <strong>GO Reconnect 0.4 Preview</strong> for the beta. Continue with keyboard setup.</li>
</ol>
<p>Keep Google Play Protect on. If the permission is locked, the file manager isn’t listed, Play Protect flags the APK or you cancel installation, stop and follow step 5 to restore your settings.</p>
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

**For both versions** · Only install files you trust. The [0.3 release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) and [0.4 release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) include SHA-256 checksums. Both versions can be installed together. Tap **Stop monitoring** in one before enabling the other.

## Set up your keyboard

**Paired** means Android remembers the keyboard. **Connected** means the Bluetooth link is active right now. For setup, you want both.

1. Wake your keyboard. On a multi-device keyboard, select the channel for this phone or tablet.
2. Open Android’s **Bluetooth settings**. Pair the keyboard if necessary. If it’s already paired, tap its name to connect. Wait for **Connected**.
3. In GO Reconnect, tap **Enable** and allow **Nearby devices**. Notifications are optional. They show connection status and a **Stop** button.
4. **0.3** looks for JLab GO Keys. **0.4** lets you choose one paired keyboard. Tap the connected keyboard with the right name and address ending. If two names match, switch the other keyboard off during setup.
5. If Android shows a companion prompt, check your keyboard’s name before approving it. Tap **Monitor** if that’s the button shown. This lets GO Reconnect work with that keyboard. It doesn’t need access to what you type.

**You’re good to go when you see Stop monitoring.** That button means monitoring is already on. Leave it alone and close the screen with Back or Home. Even if the app suggests typing in a note, that’s optional. [Keep monitoring in the background](#background-and-restart).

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
5. [Set up your keyboard](#set-up-your-keyboard) and [test a wake](#test-a-wake). Passing the build tests doesn’t verify a physical keyboard.

Created by [A.nn.I](https://github.com/a-nn-iArtsy) · [License](LICENSE) · [Credits](NOTICE)
