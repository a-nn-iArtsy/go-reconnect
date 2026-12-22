# GO Reconnect on Android 17

Use this if your paired keyboard stops typing after sleep and you keep having to reconnect it in Bluetooth settings. Install it on the **Android device paired with the keyboard**.

**Using a computer or Shadow PC?** Return to [the GitHub repository](https://github.com/a-nn-iArtsy/go-reconnect) in the browser on your Android 17 or newer phone or tablet.

## Install the APK

**Already using 0.5?** Skip installation and go to [keyboard setup](#set-up-your-keyboard).

1. Open the [setup page](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=5#install) in Chrome on Android 17 or newer and tap **Download for Android · 0.5**.
2. Open **Downloads** (on Galaxy, **My Files → Downloads**) and tap `go-reconnect-0-5.apk`. Choose **Package Installer** if asked. If Settings closes the installer, reopen the same file. If Play Protect offers a scan, let it finish. Stop if it flags a threat.
3. Choose **Install** or **Update**, then **Open**. If you tried **0.4 Preview**, stop monitoring in that separate app. [Help with installation](#if-you-get-stuck).

## Set up your keyboard

Already connected and typing normally? Go straight to **Choose keyboard**.

Otherwise, open Android’s **Bluetooth settings**. If you unpaired the keyboard, pair it again. Tap its name if needed and look for **Connected**. Type **hello** in a blank note on Android with the physical keyboard. If it appears, you’re ready. [See the example](https://a-nn-iartsy.github.io/go-reconnect/#keyboard).

Tap **Choose keyboard** and allow **Nearby devices**. GO Reconnect finds connected keyboards. Tap yours and approve it if asked. Notifications are optional. When you see **Monitoring is on** with the right name, you’re done.

If your keyboard is missing, press Shift and tap **Bluetooth settings**. Connect the keyboard, return to the app and tap **Choose keyboard** again.

## Test a wake

Leave the keyboard switched on. Let it fall asleep normally. Open a blank note, press **Shift** once, wait a moment and type a few words. If they appear without opening settings or tapping **Reconnect now**, it worked for that wake. The first press can be used up waking the keyboard.

If typing works on the tablet but fails inside a remote desktop, check the remote app’s keyboard handling. GO Reconnect works on the tablet’s Bluetooth connection.

## If you get stuck

**The download button shows an Android warning**

Use Chrome on the Android 17 or newer device paired with the keyboard. Leave Shadow PC first. Already on the tablet? Open Chrome's three-dot menu, turn off **Desktop site** for this page and reload. The website needs a reported Android version to start the download. [Chrome desktop site settings](https://support.google.com/chrome/answer/13514529?hl=en).

**Install blocked**

Only install a download you trust. Check the [file name and checksum](https://a-nn-iartsy.github.io/go-reconnect/?start=5#checksum). If Android offers **Settings** for the browser or file manager that opened the file, you can allow **Install unknown apps → Allow from this source** for just that app. Return to install, then search Settings for **Install unknown apps** and turn that permission back off. Keep Play Protect on. If Samsung Auto Blocker, administrator policy, or developer verification prevents installation, stop and check [Samsung’s guidance](https://www.samsung.com/us/support/troubleshoot/TSG10001914/) or [Android Help](https://support.google.com/android/answer/17588095?hl=en). Don’t bypass a safety warning.

**Nearby devices denied**

Tap **Open App info → Permissions → Nearby devices → Allow**. Return to GO Reconnect and tap **Choose keyboard**. If needed, long-press the app icon and open App info.

**Keyboard missing or two names match**

Press Shift, then tap **Bluetooth settings**. Connect the keyboard and confirm it types. Switch off the other keyboard if the names match. Return and tap **Choose keyboard**. The last digits distinguish same-name devices. Some keyboards don’t identify themselves, or use two Bluetooth connections at once. The app may leave those out.

**Approval missing or canceled**

Keep the keyboard awake, check Bluetooth and Location are on during setup and tap **Choose keyboard** again. Android needs companion device support. No approval prompt is expected if you’ve already approved that device.

**Monitoring is on but typing fails**

That message confirms the helper is running. Only typing confirms recovery. Press Shift, wait briefly and tap **Reconnect now** once. If typing still fails, tap **Bluetooth settings** and select the keyboard manually. Classic Bluetooth keyboards may need this extra help.

## Background and restart

Leave monitoring on while you want help. The app uses a foreground service. Android may stop it. After restarting Android or force-stopping the app, open GO Reconnect, connect your keyboard and tap **Choose keyboard** again if monitoring is off. To switch keyboards, tap **Stop monitoring**, then **Choose keyboard**.

## Choose a version

Use 0.5. [Past releases](https://github.com/a-nn-iArtsy/go-reconnect/releases) are archived for reference. Run only one monitor at a time.

You can [report a wake test](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml) if you want to help. Reports are public. Leave out device addresses, serial numbers, screenshots, logs and what you typed.

## Build from source

The included build script uses **Windows PowerShell** and Windows key storage. You can read the code on any platform. You don’t need the keyboard connected while compiling.

1. Download and extract the [0.5 source ZIP](https://github.com/a-nn-iArtsy/go-reconnect/archive/refs/tags/v0.5.zip).
2. Install JDK 21 with its `bin` directory on PATH. In Android Studio’s SDK Manager, install **Android SDK Platform 37.0** and **Android SDK Build-Tools 36.0.0**. If needed, enable **Show Package Details**. Note the Android SDK location.
3. Open Windows PowerShell in the extracted folder containing `build.ps1` and `AndroidManifest.xml`. Review the script. Set the SDK path below to your actual location and run it.

```powershell
$Sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
Test-Path "$Sdk\platforms\android-37.0\android.jar"
Test-Path "$Sdk\build-tools\36.0.0\apksigner.bat"
javac -version
.\build.ps1 -Sdk $Sdk
```

Both path checks should return `True`. The script runs the host tests with assertions, builds the app, signs it with a local key and checks the signature and alignment. Look for `build\GO-Reconnect.apk`.

4. Copy your APK to your Android device, open it and install it. Your locally signed build uses a different key from the published APK, so it can’t update that APK in place. Use a separate test device if you want to keep the published installation untouched. Keep your local signing files private.
5. Wake the paired keyboard and check Bluetooth shows **Connected**. [Set up your keyboard](#set-up-your-keyboard) and optionally [test a wake](#test-a-wake). Passing the build tests doesn’t verify a physical keyboard.

Created by [A.nn.I](https://github.com/a-nn-iArtsy) · [License](LICENSE) · [Credits](NOTICE)
