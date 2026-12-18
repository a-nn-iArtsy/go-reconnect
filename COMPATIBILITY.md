# Which keyboards wake up and type?

[**Start here · Step 1 — connect your keyboard**](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#install-the-apk) · Choose the 0.4 preview APK in step 2.

[Download 0.4](https://github.com/a-nn-iArtsy/go-reconnect/releases/download/v0.4/go-reconnect-0-4-preview.apk) · [Setup](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#set-up-your-keyboard) · [Report a result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml) · [Browse reports](https://github.com/a-nn-iArtsy/go-reconnect/issues?q=is%3Aissue+%22Wake+test%22+in%3Atitle)

I count a wake as automatic when you can type in any app without tapping **Reconnect now** or opening Bluetooth settings. A Bluetooth status of “Connected” by itself doesn't count.

## Results for 0.4 Preview

| Keyboard | Android device | Link | Before | Automatic wakes | Evidence |
| --- | --- | --- | --- | --- | --- |
| JLab GO Keys | Galaxy Tab S9 FE · Android 17 | BLE | Manual reconnect after idle | 1 of 1 tried | My tablet · Google Keep |

The original symptom came from everyday use. The test above was a single observed recovery. I haven't run a controlled comparison yet. The keyboard was disconnected for about 2 hours 32 minutes. The tablet recorded no active reconnect requests from 0.4 during that interval, then one after Bluetooth returned. Android registered the keyboard and I could type in Keep.

**Still looking for** a different Bluetooth LE keyboard with the same symptom, a Classic keyboard and a dual-mode keyboard. I’ll add results by keyboard, tablet or phone, Android version and app version. A result on one combination doesn't establish support for a whole brand.

## Try it

This test is optional. You don’t need to send a report to use the app.

1. **Check the starting point.** Pair the keyboard in Android and type in any app. If possible, try one natural sleep with all reconnect helpers stopped. Record whether typing comes back on its own. If you skip this step, choose **Not tested** for the baseline.
2. **[Enable 0.4](https://github.com/a-nn-iArtsy/go-reconnect/blob/main/getting-started.md#set-up-your-keyboard)** for that keyboard only. Leave any older reconnect app stopped. Keep the keyboard on the same Bluetooth channel and use the same app throughout.
3. **Leave the power switch on.** Wait for the keyboard to sleep on its own. Use the keyboard’s indicator or the app’s waiting status as a clue. If you’re unsure, choose **Could not confirm sleep**.
4. **Tap any key**, pause a moment, then type a few words. The first key may just wake the keyboard. Record whether you saw text before touching any reconnect controls. If you need a button or Bluetooth settings, record which one.
5. Repeat until you have **three separate sleeps** if you can. [Send your result](https://github.com/a-nn-iArtsy/go-reconnect/issues/new?template=keyboard-test.yml) even if you only tried once or couldn't get through setup.

### How reports count

- **3 of 3 automatic** means the same setup typed after three natural sleeps without manual help. A baseline that also worked means the benefit is unclear.
- **Mixed or manual** means at least one attempt needed help or failed. I’ll keep those results visible too.
- **Incomplete** includes setup failures and uncertain sleep. A power cycle is useful troubleshooting, but it goes in a separate note.

Reports are public on GitHub and the table is updated by hand. Please omit addresses, serial numbers, screenshots, logs and what you typed. No GitHub account or report is needed to use the app.
