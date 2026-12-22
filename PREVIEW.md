# GO Ready Test · 0.7 preview

[Download 0.7 Preview](https://a-nn-iartsy.github.io/go-reconnect/?open=android&guide=7#install) for Android 17 or newer. It installs as **GO Ready Test** separately from [0.5](https://github.com/a-nn-iArtsy/go-reconnect/releases/tag/v0.5). No new Android permissions are required. Stop monitoring in any other GO Reconnect build before testing this one.

## Try it

1. Open **GO Ready Test**. Tap **Set up auto-reconnect** if shown and allow **Nearby devices**. With one ready keyboard, setup continues after permission.
2. If the keyboard is missing, tap **Bluetooth settings**. Pair again only if you unpaired it. Connect it and return to the app. If you see **Use**, tap the correct keyboard. Approve the matching name if Android asks.
3. Once **Auto-reconnect is on**, try typing **hello** in the box. Tap **No thanks** to finish setup or **Start 5-minute test** to try a wake. Either way, auto-reconnect stays on.

Keep the screen open and the keyboard untouched. Pressing a key on the selected keyboard, switching apps or turning Bluetooth off interrupts the timer. Choose **Yes, reset timer** or **No, finish setup**. At five minutes, press **Shift** once, wait a moment, then type **hello**. **Typing works!** confirms input after the wait. It cannot prove that the keyboard slept. To repeat, tap **Help & options → Test my keyboard**.

<img src="docs/preview/connect.png" width="38%" alt="Connect your keyboard with a Bluetooth settings button."> <img src="docs/preview/ready.png" width="38%" alt="Keyboard connected with the example name JLab GO Keys and the Use button.">

<img src="docs/preview/typing.png" width="30%" alt="Type hello in the app."> <img src="docs/preview/success.png" width="30%" alt="Typing works confirmation."> <img src="docs/preview/options.png" width="30%" alt="Help and options.">

<img src="docs/preview/timer.png" width="23%" alt="Countdown."> <img src="docs/preview/reset.png" width="23%" alt="Reset question."> <img src="docs/preview/wake.png" width="23%" alt="Time to wake the keyboard."> <img src="docs/preview/finish.png" width="23%" alt="Help and feedback.">

*These examples were rendered by the setup tests with simulated Android 17 devices.*

## Help & options

- **Try reconnecting** asks Android to connect once. Press Shift first to wake the keyboard.
- **Bluetooth settings** lets you connect manually if that fails.
- **Allow notifications** is optional. It adds connection status and a Stop button to notifications.
- **Turn off auto-reconnect** stops background help and leaves the keyboard paired.

## Rate the app or share feedback

**Send feedback on GitHub** opens the issue chooser. Select **Rate GO Reconnect or share feedback**. Ratings and comments are public. The **Official GitHub repository** button takes you to the code, where you can also star or fork the project.

## What the check means

The app checks the [Bluetooth connection](https://developer.android.com/reference/android/bluetooth/BluetoothDevice#isConnected(int)) and looks for an enabled external [typing keyboard](https://developer.android.com/reference/android/view/InputDevice#getKeyboardType()). Android handles [companion approval](https://developer.android.com/reference/android/companion/CompanionDeviceManager). The selected Bluetooth address must match the approved device. The app checks again before starting a new session. A sleeping keyboard does not end an existing session.

A connected keyboard can still be asleep. The background service checks the Bluetooth connection. Only the visible, focused test box checks for “hello”. It keeps a temporary count of matching letters and clears it when you leave. A name match is a hint, and Android may give the Bluetooth connection and input device different names. Two matching inputs can prevent setup. A same-name USB keyboard can also make the result misleading. If in doubt, disconnect the other keyboard and repeat the in-app typing check.

## Verification

Run `build.ps1` to run the host tests and build the APK. For the Android simulations, run `tests/run-ready.ps1 -Libraries <folder>` with a JDK, Android SDK platform 37.0 and the runtime dependencies for Robolectric 4.18 and JUnit 4.13.2 in the folder. Include classes.jar from the AndroidX AAR dependencies under distinct names. The tests load the animation from the APK and render the screens in `build/checks`.

The 27 simulated setup cases cover permission recovery, zero, one and multiple keyboards, missed input, loss during setup, mismatched approval, cancellation, a successful start request, the typing test, the five-minute simulated clock, interruption, skip, feedback links and the packaged animation. Actual keyboard identification, approval, wake recovery and service restart on a physical Galaxy tablet still need verification. Use **Help & options → Turn off auto-reconnect** before switching back to 0.5.

The app bundles one five-second loop of the original [wake animation](docs/wake.svg). To regenerate it with Chrome, Playwright and FFmpeg installed, run `python tests/render_brand.py` before building.
