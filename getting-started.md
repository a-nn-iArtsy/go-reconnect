# GO Reconnect 0.7 Preview on Android 17 or newer

Use this if your paired keyboard stops typing after sleep and you keep having to reconnect it in Bluetooth settings. Install it on the **Android device paired with the keyboard**.

**Using a computer or Shadow PC?** Return to [the GitHub repository](https://github.com/a-nn-iArtsy/go-reconnect) in the browser on your Android 17 or newer phone or tablet.

## Install the APK

1. Open the [setup page](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=7#install) in Chrome on Android 17 or newer and tap **Download for Android · 0.7 Preview**.
2. Open **Downloads** (on Galaxy, **My Files → Downloads**) and tap `go-reconnect-0-7-preview.apk`. Choose **Package Installer** if asked. If Settings closes the installer, reopen the same file. If Play Protect offers a scan, let it finish. Stop if it flags a threat.
3. Tap **Install** or **Update**, then **Open**. The preview appears as **GO Ready Test**. In 0.6.1, turn off auto-reconnect under **Help & options** before updating. In 0.5 or 0.6 tap **Stop monitoring**. [Help with installation](#if-you-get-stuck)

## Set up your keyboard

1. Open **GO Ready Test**. Tap **Set up auto-reconnect** if shown and allow **Nearby devices**. With one ready keyboard, setup continues after permission.
2. If the keyboard is missing, tap **Bluetooth settings**. Pair again only if you unpaired it. Connect it and return to the app. If you see **Use**, tap the correct keyboard. Approve the matching name if Android asks.
3. Once **Auto-reconnect is on**, try typing **hello** in the box. Tap **No thanks** to finish setup or **Start 5-minute test** to try a wake. Either way, auto-reconnect stays on.

## Test a wake

Keep the screen open and the keyboard untouched. Pressing a key on the selected keyboard, switching apps or turning Bluetooth off interrupts the timer. Choose **Yes, reset timer** or **No, finish setup**. At five minutes, press **Shift** once, wait a moment, then type **hello**. **Typing works!** confirms input after the wait. It cannot prove that the keyboard slept. To repeat, tap **Help & options → Test my keyboard**.

If typing works on the tablet but fails inside a remote desktop, check the remote app’s keyboard handling. GO Reconnect works on the tablet’s Bluetooth connection.

## If you get stuck

**The download button shows an Android warning**

Use Chrome on the Android 17 or newer device paired with the keyboard. Leave Shadow PC first. Already on the tablet? Open Chrome's three-dot menu, turn off **Desktop site** for this page and reload. The website needs a reported Android version to start the download. [Chrome desktop site settings](https://support.google.com/chrome/answer/13514529?hl=en).

**Install blocked**

Only install a download you trust. Check the [file name and checksum](https://a-nn-iartsy.github.io/go-reconnect/?guide=7#checksum). If Android offers **Settings** for the browser or file manager that opened the file, you can allow **Install unknown apps → Allow from this source** for just that app. Return to install, then search Settings for **Install unknown apps** and turn that permission back off. Keep Play Protect on. If Samsung Auto Blocker, administrator policy, or developer verification prevents installation, stop and check [Samsung’s guidance](https://www.samsung.com/us/support/troubleshoot/TSG10001914/) or [Android Help](https://support.google.com/android/answer/17588095?hl=en). Don’t bypass a safety warning.

**Nearby devices denied**

Tap **Open App info → Permissions → Nearby devices → Allow**. Return to GO Ready Test. If needed, long-press the app icon and open App info.

**Keyboard missing or two names match**

Press Shift, then tap **Bluetooth settings**. Connect the keyboard and confirm it types. Switch off the other keyboard if the names match. Return to GO Ready Test. The app needs one matching active input for that keyboard. Some keyboards don’t identify themselves, or use two Bluetooth connections at once. The app may leave those out.

**Approval missing or canceled**

Keep the keyboard awake, check Bluetooth and Location are on during setup and tap **Use** beside your keyboard again. Android needs companion device support. No approval prompt is expected if you’ve already approved that device.

**Auto-reconnect is on but typing fails**

That message confirms the helper is running. Only typing confirms recovery. Press Shift, wait briefly and tap **Try reconnecting** to ask Android to connect once. If the button is hidden, open **Help & options**. If typing still fails, tap **Bluetooth settings** and select the keyboard manually. Classic Bluetooth keyboards may need this extra help.

## Background and restart

Leave auto-reconnect on while you want help. The app uses a foreground service. Android may stop it. After restarting Android or force-stopping the app, open GO Ready Test, connect your keyboard and tap **Use** beside your keyboard again if auto-reconnect is off. To switch keyboards, tap **Help & options → Turn off auto-reconnect**, then select the other keyboard.

## Choose a version

Use **0.7 Preview** to test keyboard detection. To go back, stop the preview and open [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). [Past releases](https://github.com/a-nn-iArtsy/go-reconnect/releases) are archived for reference. Turn on auto-reconnect in only one version at a time.

You can [report a wake test](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml) if you want to help. Reports are public. Leave out device addresses, serial numbers, screenshots, logs and what you typed.

## Build from source

The included build script uses **Windows PowerShell** and Windows key storage. You can read the code on any platform. You don’t need the keyboard connected while compiling.

1. Download and extract the [0.7 Preview source ZIP](https://github.com/a-nn-iArtsy/go-reconnect/archive/refs/tags/v0.7-preview.zip).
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
