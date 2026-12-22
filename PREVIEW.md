# GO Ready Test · 0.6.1 preview

[Download 0.6.1 Preview](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=61#install) for Android 17 or newer. It installs as **GO Ready Test** separately from [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). No new Android permissions are required. Stop monitoring in any other GO Reconnect build before testing this one.

## Try it

1. Open **GO Ready Test**, tap **Check my keyboard** and allow **Nearby devices**.
2. If you see **Connect your keyboard**, tap **Bluetooth settings**. If you unpaired it, pair it again. Connect it and look for **Connected**. Return to the app for an automatic check.
3. Check the keyboard name and tap **Turn on auto-reconnect**. If several keyboards qualify, tap **Use** beside yours. Approve the matching keyboard if Android asks.
4. Look for **Auto-reconnect is on**. Type **hello** in the box and look for **Typing works!** Let the keyboard sleep naturally. Press Shift, wait a moment and repeat without opening Settings or tapping **Try reconnecting**.

<img src="docs/preview/connect.png" width="38%" alt="Connect your keyboard with a Bluetooth settings button."> <img src="docs/preview/ready.png" width="38%" alt="Keyboard connected with the example name JLab GO Keys and Turn on auto-reconnect.">

<img src="docs/preview/typing.png" width="30%" alt="Type hello in the app."> <img src="docs/preview/success.png" width="30%" alt="Typing works confirmation."> <img src="docs/preview/options.png" width="30%" alt="Help and options.">

*These examples were rendered by the setup tests with simulated Android 17 devices.*

## Help & options

- **Try reconnecting** asks Android to connect once. Press Shift first to wake the keyboard.
- **Bluetooth settings** lets you connect manually if that fails.
- **Allow notifications** is optional. It adds connection status and a Stop button to notifications.
- **Turn off auto-reconnect** stops background help and leaves the keyboard paired.

## What the check means

The app checks the [Bluetooth connection](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#isConnected(int)) and looks for an enabled external [typing keyboard](https://developer.android.com/reference/android/view/InputDevice#getKeyboardType()). Android handles [companion approval](https://developer.android.com/reference/android/companion/CompanionDeviceManager). The selected Bluetooth address must match the approved device. The app checks again before starting a new session. A sleeping keyboard does not end an existing session.

A connected keyboard can still be asleep. The background service checks the Bluetooth connection. Only the visible, focused test box checks for “hello”. It keeps a temporary count of matching letters and clears it when you leave. A name match is a hint, and Android may give the Bluetooth connection and input device different names. Two matching inputs can prevent setup. A same-name USB keyboard can also make the result misleading. If in doubt, disconnect the other keyboard and repeat the in-app typing check.

## Verification

Run `build.ps1` to run the host tests and build the APK. For the Android simulations, run `tests/run-ready.ps1 -Libraries <folder>` with a JDK, Android SDK platform 37.0 and the runtime dependencies for Robolectric 4.18 and JUnit 4.13.2 in the folder. Include classes.jar from the AndroidX AAR dependencies under distinct names. The tests render both screens in `build/checks`.

The 20 simulated setup cases cover permission recovery, zero, one and multiple keyboards, missed input, loss during setup, mismatched approval, cancellation, a successful start request, the typing test and optional controls. Actual keyboard identification, approval, wake recovery and service restart on a physical Galaxy tablet still need verification. Use **Help & options → Turn off auto-reconnect** before switching back to 0.5.
