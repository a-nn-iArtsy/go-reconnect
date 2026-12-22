# GO Ready Test · 0.6 preview

[Download 0.6 Preview](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=6#install) for Android 17 or newer. It installs as **GO Ready Test** separately from [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). No new Android permissions are required. Stop monitoring in any other GO Reconnect build before testing this one.

## Try it

1. Open **GO Ready Test**, tap **Check my keyboard** and allow **Nearby devices**.
2. If you see **Connect your keyboard**, tap **Bluetooth settings**. If you unpaired it, pair it again. Connect it and look for **Connected**. Try typing **hello** in a blank note with the physical keyboard. Return to the app for an automatic check.
3. Check the keyboard name and tap **Start monitoring**. If several keyboards qualify, tap **Monitor** beside yours. Approve the matching keyboard if Android asks.
4. Look for **Monitoring is on**. Let the keyboard sleep naturally. Press Shift, wait a moment and type in a note. Record whether the first words appear without opening Settings.

<img src="docs/preview/connect.png" width="38%" alt="Connect your keyboard with a Bluetooth settings button."> <img src="docs/preview/ready.png" width="38%" alt="Keyboard connected with the example name JLab GO Keys and Start monitoring.">

*These examples were rendered by the setup tests with simulated Android 17 devices.*

## What the check means

The app checks the [Bluetooth connection](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#isConnected(int)) and looks for an enabled external [typing keyboard](https://developer.android.com/reference/android/view/InputDevice#getKeyboardType()). Android handles [companion approval](https://developer.android.com/reference/android/companion/CompanionDeviceManager). The selected Bluetooth address must match the approved device. The app checks again before starting a new session. A sleeping keyboard does not end an existing session.

A connected keyboard can still be asleep. The app never reads keystrokes. A name match is a hint, and Android may give the Bluetooth connection and input device different names. Two matching inputs can prevent setup. A same-name USB keyboard can also make the result misleading. If in doubt, disconnect the other keyboard and try typing in a blank note.

## Verification

Run `build.ps1` to run the host tests and build the APK. For the Android simulations, run `tests/run-ready.ps1 -Libraries <folder>` with a JDK, Android SDK platform 37.0 and the runtime dependencies for Robolectric 4.18 and JUnit 4.13.2 in the folder. Include classes.jar from the AndroidX AAR dependencies under distinct names. The tests render both screens in `build/checks`.

The 17 simulated setup cases cover permission recovery, zero, one and multiple keyboards, missed input, loss during setup, mismatched approval, cancellation and a successful start request. Actual keyboard identification, approval, wake recovery and service restart on a physical Galaxy tablet still need verification. Use **Stop monitoring** before switching back to 0.5.
