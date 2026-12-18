# GO Reconnect on Android 17

**Set up while the keyboard is awake, paired and connected. Let it sleep after setup.**

If you just want to type again, [install the APK](#install-the-apk). It’s the Android app, ready to use. If you want to read, change or compile the code, [build from source](#build-from-source). Both paths end with the same [keyboard setup](#set-up-your-keyboard).

## Choose a version

| If you have… | Use | Download | Code |
| --- | --- | --- | --- |
| JLab GO Keys | 0.3 | [Signed APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.3/go-reconnect-0-3.apk) | [v0.3 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.3) |
| Another paired Bluetooth keyboard, or you want to test the picker | 0.4 public beta | [Signed preview APK](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) | [v0.4 source](https://github.com/a-nn-iArtsy/go-reconnect/tree/v0.4) |

I tested JLab GO Keys on a Samsung Galaxy Tab S9 FE. Other keyboards and Android devices still need testing. The app helps with reconnecting after sleep. Your keyboard needs to pair and type normally at least once.

## Install the APK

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

**Other Android devices** · Download the signed APK from the table above on the device that uses your keyboard. Open it, tap **Install** and launch the app. You don’t need a computer or USB debugging.

**For both versions** · Only install files you trust. The [0.3 release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.3) and [0.4 release](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.4) include SHA-256 checksums. Both versions can be installed together. Tap **Stop monitoring** in one before enabling the other.

## Set up your keyboard

**Paired** means Android remembers the keyboard. **Connected** means the Bluetooth link is active right now. For setup, you want both.

1. Wake your keyboard. On a multi-device keyboard, select the channel for this phone or tablet.
2. Open Android’s **Bluetooth settings**. Pair the keyboard if necessary. If it’s already paired, tap its name to connect. Wait for **Connected**.
3. Type a few words in a local note, such as Google Keep. If nothing appears, get typing working in Bluetooth settings first. Keep the keyboard awake while you finish setup.
4. In GO Reconnect, tap **Enable** and allow **Nearby devices**. Notifications are optional and let you see status and stop monitoring.
5. **0.3** looks for JLab GO Keys. **0.4** lets you choose one paired keyboard. Select the connected one by name and the last four characters of its Bluetooth address. If you have two with the same name, turn off the other one for setup.
6. Confirm the keyboard in Android’s companion prompt if it appears. This gives the app permission to work with that device. There’s no extra companion app to install.

## Test a wake

Leave Bluetooth on and the keyboard paired. **Now let the keyboard sleep on its own.** It’s OK if the Bluetooth link drops.

Open a note, press **any key**, pause a moment, then type a few words. The first press may only wake the keyboard. The test passes when your words appear without opening Bluetooth settings or tapping **Reconnect now**. A light or a “Connected” label alone doesn’t tell you whether typing works.

## If you get stuck

| What you see | What to do |
| --- | --- |
| The keyboard is missing in 0.4 | Wake it, connect it, type in a note and tap **Enable** again. Some devices report an unexpected name or type and may still be missing. |
| The app is unsure which keyboard is active | Disconnect other keyboards, including a cover keyboard if possible. Stop monitoring and repeat setup with just the one you want. |
| Bluetooth stays disconnected after waking | Wake the keyboard and tap **Reconnect now** once. Automatic recovery needs the Bluetooth link to return first. |
| Bluetooth says connected but nothing types | Test in a local note. If typing works there, check the app or remote desktop session where typing failed. |
| You want to switch versions or keyboards | Stop monitoring in the current app, then enable the version and keyboard you want. After restarting Android, check monitoring again. |

[See the 0.4 test results and report a wake](https://github.com/a-nn-iArtsy/go-reconnect/blob/v0.4/COMPATIBILITY.md). Reports are public. Please leave out addresses, serial numbers, screenshots, logs and anything you typed.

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
