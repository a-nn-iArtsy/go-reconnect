package local.shadow.goreconnect;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.companion.AssociationInfo;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;
import android.view.KeyEvent;
import static local.shadow.goreconnect.WakeTest.Stage;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;

public final class MainActivity extends Activity {
    private final Handler timer = new Handler(Looper.getMainLooper());
    private TextView status;
    private TextView heading, hint;
    private Button enable, settings, stop, notices;
    private LinearLayout actions;
    private final WakeTest test = new WakeTest();
    private boolean setupRequested;
    private boolean permissionRequested;
    private AnimatedImageDrawable animation;
    private TextView testLabel, clock, resources;
    private Button yes, no, project, again, feedback;
    private static final String REPO = "https://github.com/a-nn-iArtsy/go-reconnect";
    private final ArrayList<String> displayed = new ArrayList<>();
    private boolean starting;
    private static final String READY_HINT =
            "After sleep, press Shift. The app helps Android reconnect this keyboard in the background.";
    private boolean permissionsBlocked;
    private String problem;
    private static final String NEARBY = "In App info, tap Permissions and allow Nearby devices. Then return here.";
    private Button retry, options;
    private TextView retryHelp, settingsHelp, noticeHelp, stopHelp, privacy;
    private TypingCheck check;
    private boolean expanded;
    private boolean waiting;
    private String pendingAddress;
    private Object pendingAttempt;
    private boolean dialogLaunched;
    private final Runnable refresh = new Runnable() {
        public void run() {
            render();
            timer.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            permissionRequested = state.getBoolean("asked");
            setupRequested = state.getBoolean("requested");
            test.stage = Stage.valueOf(state.getString("stage", "OFFER"));
            if (test.stage == Stage.COUNTING) test.stage = Stage.INTERRUPTED;
            problem = state.getString("problem");
            permissionsBlocked = state.getBoolean("blocked");
            pendingAddress = state.getString("pending");
            waiting = dialogLaunched = pendingAddress != null;
        }
        ScrollView page = new ScrollView(this);
        page.setBackgroundColor(0xff070b12);
        page.setFillViewport(true);
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        content.setPadding(dp(18), dp(14), dp(18), dp(24));
        page.addView(content);
        addBrand(content);
        heading = text(content, "", 28, 0xffffffff);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status = text(content, "", 18, 0xffd9e2fc);
        enable = button(content, "Set up auto-reconnect", 0xff68ffda, 0xff001e19);
        enable.setOnClickListener(v -> {
            if (permissionsBlocked) openSettings(true);
            else {
                permissionRequested = true;
                requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
            }
        });
        actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER);
        content.addView(actions);
        hint = text(content, "", 16, 0xffb7c7df);
        clock = text(content, "", 48, 0xff68ffda);
        clock.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        check = new TypingCheck(this);
        check.onSuccess = () -> {
            if (test.stage == Stage.WAKE) {
                test.stage = Stage.FINISHED;
                render();
            }
        };
        content.addView(check, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        privacy = text(content, "", 14, 0xffb7c7df);
        testLabel = text(content, "", 17, 0xfff5f8ff);
        yes = button(content, "Start 5-minute test", 0xff68ffda, 0xff001e19);
        yes.setOnClickListener(v -> {
            if (Monitor.running && Monitor.connection == Monitor.Connection.READY) {
                expanded = false;
                test.start();
                timer.removeCallbacks(refresh);
                refresh.run();
            }
        });
        no = button(content, "No thanks", 0xff172233, 0xffd9e2fc);
        no.setOnClickListener(v -> {
            test.stage = Stage.SKIPPED;
            render();
        });
        options = button(content, "Help & options", 0xff212d44, 0xffffffff);
        options.setOnClickListener(v -> {
            expanded = !expanded;
            render();
        });
        retryHelp = text(content, "Shift didn’t help? Ask Android to connect once.", 16, 0xffd9e2fc);
        retry = button(content, "Try reconnecting", 0xff212d44, 0xffffffff);
        retry.setOnClickListener(v -> {
            if (Monitor.running) {
                expanded = false;
                start(Monitor.RETRY);
                render();
            }
        });
        settingsHelp = text(content, "", 16, 0xffd9e2fc);
        settings = button(content, "Bluetooth settings", 0xff212d44, 0xffffffff);
        settings.setOnClickListener(v -> openSettings(false));
        noticeHelp = text(content, "Optional. Show the status and a Stop button in notifications.", 16, 0xffd9e2fc);
        notices = button(content, "Allow notifications", 0xff212d44, 0xffffffff);
        notices.setOnClickListener(v -> requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2));
        stopHelp = text(content, "Stop background help. Your keyboard stays paired.", 16, 0xffd9e2fc);
        stop = button(content, "Turn off auto-reconnect", 0xff172233, 0xffd9e2fc);
        stop.setOnClickListener(v -> stopService(new Intent(this, Monitor.class)));

        again = button(content, "Test my keyboard", 0xff212d44, 0xffffffff);
        again.setOnClickListener(v -> {
            expanded = false;
            test.stage = Stage.OFFER;
            render();
        });
        resources = text(content, "Have feedback? Open an issue. You can also star the project, read the code or fork it on GitHub.", 15, 0xffb7c7df);
        feedback = button(content, "Send feedback on GitHub", 0xff212d44, 0xffffffff);
        feedback.setOnClickListener(v -> openProject("/issues/new/choose"));
        project = button(content, "Official GitHub repository", 0xff172233, 0xffd9e2fc);
        project.setOnClickListener(v -> openProject(""));
        setContentView(page);
    }

    private void openProject(String path) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(REPO + path)));
        } catch (android.content.ActivityNotFoundException missing) {
            update(resources, "Open " + REPO + path + " in a browser.");
        }
    }

    private void addBrand(LinearLayout content) {
        try (java.io.InputStream stream = getAssets().open("wake.webp")) {
            setBrand(content, stream.readAllBytes());
        } catch (java.io.IOException | RuntimeException unavailable) {
            text(content, "GO RECONNECT", 20, 0xff68ffda);
        }
        text(content, "0.7 PREVIEW", 13, 0xff9cb3cc).setLetterSpacing(.1f);
    }

    private void setBrand(LinearLayout content, byte[] bytes) throws java.io.IOException {
        Drawable artwork = ImageDecoder.decodeDrawable(ImageDecoder.createSource(java.nio.ByteBuffer.wrap(bytes)));
        ImageView banner = new ImageView(this);
        banner.setAdjustViewBounds(true);
        banner.setMaxWidth(dp(448));
        banner.setMaxHeight(dp(161));
        banner.setContentDescription("GO Reconnect");
        banner.setImageDrawable(artwork);
        content.addView(banner, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (artwork instanceof AnimatedImageDrawable) {
            animation = (AnimatedImageDrawable) artwork;
            animation.setRepeatCount(0);
        }
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private TextView text(LinearLayout parent, String value, int size, int color) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setGravity(Gravity.CENTER);
        label.setMaxWidth(dp(470));
        label.setPadding(0, dp(10), 0, dp(10));
        parent.addView(label);
        return label;
    }

    private Button button(LinearLayout parent, String label, int background, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(17);
        button.setTextColor(color);
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(dp(16));
        button.setBackground(shape);
        button.setMinWidth(dp(240));
        button.setMaxWidth(dp(440));
        button.setMinHeight(dp(54));
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(8), 0, dp(8));
        parent.addView(button, params);
        return button;
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("asked", permissionRequested);
        state.putBoolean("requested", setupRequested);
        state.putString("stage", test.stage.name());
        state.putString("problem", problem);
        state.putBoolean("blocked", permissionsBlocked);
        if (dialogLaunched) state.putString("pending", pendingAddress);
    }

    @Override protected void onResume() {
        super.onResume();
        if (animation != null && android.animation.ValueAnimator.areAnimatorsEnabled()) animation.start();
        refresh.run();
    }

    @Override protected void onPause() {
        timer.removeCallbacks(refresh);
        if (animation != null) animation.stop();
        test.interrupt();
        clock.setKeepScreenOn(false);
        check.reset();
        super.onPause();
    }

    @Override public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus && test.interrupt()) render();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        // While the optional countdown owns this window, only check the device and action.
        if (test.stage == Stage.COUNTING && event.getAction() == KeyEvent.ACTION_DOWN
                && TypingCheck.selectedKeyboard(this, event)) {
            boolean interrupted = test.interrupt();
            render();
            if (interrupted) return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override protected void onDestroy() {
        timer.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void openSettings(boolean appInfo) {
        problem = null;
        try {
            startActivity(appInfo ? new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", getPackageName(), null))
                    : new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
        } catch (RuntimeException unavailable) {
            if (Monitor.running) {
                android.widget.Toast.makeText(this, "Open Bluetooth in Android Settings.",
                        android.widget.Toast.LENGTH_LONG).show();
            } else {
                report(appInfo ? NEARBY : "Open Android Settings and connect your keyboard under Bluetooth.");
            }
        }
    }

    private static void update(TextView view, String value) {
        if (!value.contentEquals(view.getText())) view.setText(value);
    }

    private void render() {
        boolean active = Monitor.running;
        boolean allowed = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED;
        if (allowed) permissionsBlocked = false;
        if (active) {
            starting = false;
            problem = null;
        }
        boolean setup = !active && !waiting && !starting;
        if (!active) test.stage = Stage.OFFER;
        test.advance();
        if (active && Monitor.connection == Monitor.Connection.OFF) test.interrupt();
        boolean timed = test.stage == Stage.COUNTING || test.stage == Stage.INTERRUPTED;
        boolean done = test.stage == Stage.SKIPPED || test.stage == Stage.FINISHED;
        clock.setKeepScreenOn(active && test.keepAwake() && !expanded);
        enable.setVisibility(setup && !allowed ? View.VISIBLE : View.GONE);
        if (!active) expanded = false;
        boolean off = Monitor.connection == Monitor.Connection.OFF;
        boolean ready = active && Monitor.connection == Monitor.Connection.READY;
        boolean help = active && expanded;
        boolean canRetry = active && !timed && (Monitor.connection == Monitor.Connection.WAITING || (ready && expanded));
        boolean showSettings = active && !timed && (off || help);
        boolean showBox = ready && !expanded && !timed && !done;
        check.showTest(showBox);
        options.setVisibility(active && !timed ? View.VISIBLE : View.GONE);
        boolean ask = !expanded && ready && test.stage == Stage.OFFER;
        boolean reset = test.stage == Stage.INTERRUPTED;
        boolean counting = test.stage == Stage.COUNTING;
        clock.setVisibility(counting ? View.VISIBLE : View.GONE);
        if (counting) update(clock, test.clock());
        testLabel.setVisibility(ask || reset ? View.VISIBLE : View.GONE);
        update(testLabel, reset ? "Reset the timer?" :
                "Try a 5-minute wake test? Keep this screen open and leave the keyboard untouched.");
        yes.setVisibility(ask || reset ? View.VISIBLE : View.GONE);
        yes.setEnabled(ready);
        update(yes, reset ? (ready ? "Yes, reset timer" : "Wake keyboard to reset") : "Start 5-minute test");
        no.setVisibility(ask || timed || (test.stage == Stage.WAKE && !expanded) ? View.VISIBLE : View.GONE);
        update(no, counting || test.stage == Stage.WAKE ? "End test" : reset ? "No, finish setup" : "No thanks");
        again.setVisibility(help && ready ? View.VISIBLE : View.GONE);
        resources.setVisibility((done && ready && !expanded) || help ? View.VISIBLE : View.GONE);
        project.setVisibility(resources.getVisibility());
        feedback.setVisibility(resources.getVisibility());
        update(options, expanded ? "Close options" : "Help & options");
        settings.setVisibility(showSettings || (setup && allowed) ? View.VISIBLE : View.GONE);
        settingsHelp.setVisibility(showSettings ? View.VISIBLE : View.GONE);
        update(settingsHelp, off ? "Turn Bluetooth back on here." : "Still stuck? Connect manually in Android.");
        retry.setVisibility(canRetry ? View.VISIBLE : View.GONE);
        retryHelp.setVisibility(retry.getVisibility());
        stop.setVisibility(help ? View.VISIBLE : View.GONE);
        stopHelp.setVisibility(stop.getVisibility());
        notices.setVisibility(help && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED ? View.VISIBLE : View.GONE);
        noticeHelp.setVisibility(notices.getVisibility());
        privacy.setVisibility(active && !showBox ? View.GONE : View.VISIBLE);
        update(privacy, ready ? "This test only checks for “hello” in the box. The app never saves or sends your typing."
                : "Auto-reconnect checks the connection. It can’t see what you type in other apps.");
        if (!setup || !allowed) clearActions();
        if (!allowed && !waiting) problem = null;
        if (active) {
            String title = "Auto-reconnect is on";
            String detail = Monitor.message;
            String tip = "The app checks the Bluetooth connection. It can’t see your typing in other apps.";
            if (counting) {
                title = "Let your keyboard rest";
                detail = "Keep this screen open. We’ll ask before restarting if you press a key or leave.";
                tip = "The screen will stay on. Five minutes gives your keyboard time to sleep.";
            } else if (reset) {
                title = "Wake test interrupted";
                detail = "A key press, leaving this screen or turning off Bluetooth can interrupt the timer.";
                tip = ready ? "Auto-reconnect is still on." : Monitor.message;
            } else if (test.stage == Stage.WAKE && !expanded) {
                title = "Five minutes are up";
                tip = "Press Shift once. When the box appears, type “hello”. The timer can’t tell if the keyboard slept.";
            } else if (done && !expanded && ready) {
                title = test.stage == Stage.FINISHED ? "Typing works!" : "Setup complete!";
                tip = "Auto-reconnect is on. You can leave the app. If typing stops after sleep, press Shift, then come back to Help & options.";
            } else if (ready && !expanded) {
                tip = "After sleep, press Shift. We’ll help Android reconnect in the background.";
            }
            update(heading, title);
            update(status, detail);
            update(hint, tip);
        } else if (waiting || starting) {
            update(heading, starting ? "Turning on auto-reconnect" : "Approve your keyboard");
            update(status, starting ? "Checking the connection…" : problem);
            update(hint, starting ? "" : "Check the keyboard name before you approve.");
        } else if (!allowed) {
            update(heading, permissionsBlocked ? "Allow Nearby devices" : "Check your keyboard");
            update(status, permissionsBlocked ? NEARBY :
                    "Allow Nearby devices. If one keyboard is ready, we’ll set up auto-reconnect for it.");
            update(enable, permissionsBlocked ? "Open App info" : "Set up auto-reconnect");
            update(hint, "If several keyboards are ready, you’ll choose one.");
        } else {
            showKeyboards();
        }
    }

    private void clearActions() {

        if (actions.getChildCount() != 0) actions.removeAllViews();
        displayed.clear();
    }

    private void showKeyboards() {
        boolean continueSetup = setupRequested;
        setupRequested = false;
        try {
            BluetoothAdapter adapter = getSystemService(BluetoothManager.class).getAdapter();
            ArrayList<BluetoothDevice> ready = new ArrayList<>();
            boolean enabled = adapter != null && adapter.isEnabled();
            boolean linked = false;
            if (enabled) {
                for (BluetoothDevice d : adapter.getBondedDevices()) {
                    if (!Target.connected(d)) continue;
                    if (Target.readyDescriptor(this, d) != null) ready.add(d);
                    else if (Target.candidate(this, d)) linked = true;
                }
            }
            if (ready.isEmpty()) {
                clearActions();
                update(heading, !enabled ? "Turn on Bluetooth" :
                        linked ? "Check your keyboard" : "Connect your keyboard");
                update(status, !enabled ? "Open Bluetooth settings and turn Bluetooth on." :
                        linked ? "Bluetooth is connected, but Android hasn’t reported a unique matching keyboard. "
                                + "Press Shift. If two keyboards have the same name, switch one off." :
                        "In Bluetooth settings, tap your keyboard so it says Connected. "
                                + "If you unpaired it, pair it again first.");
                update(hint, enabled ? "Return here when it says Connected. We’ll check again automatically." :
                        "Return here after connecting your keyboard.");
                return;
            }
            ready.sort((a, b) -> a.getAddress().compareTo(b.getAddress()));
            boolean single = ready.size() == 1;
            if (continueSetup && single) {
                authorize(ready.get(0));
                return;
            }
            update(heading, single ? "Keyboard connected" : "Which keyboard?");
            update(status, single ? Target.displayName(ready.get(0)) : "Choose the keyboard you want to reconnect after sleep.");
            update(hint, problem == null ? (single ? READY_HINT : "Other devices can stay connected.") : problem);
            ArrayList<String> next = new ArrayList<>();
            for (BluetoothDevice d : ready) next.add(d.getAddress() + Target.label(d));
            if (displayed.equals(next)) return;
            clearActions();

            for (BluetoothDevice d : ready) {
                Button action = button(actions, single ? "Use " + Target.displayName(d) : "Use " + Target.label(d),
                        0xff68ffda, 0xff001e19);
                action.setOnClickListener(v -> authorize(d));
            }
            displayed.addAll(next);
        } catch (RuntimeException failure) {
            clearActions();
            update(heading, "Can’t check Bluetooth");
            update(status, "Check Bluetooth and Nearby devices access.");
            update(hint, "Return here to check again.");
        }
    }

    private void report(String value) {
        waiting = dialogLaunched = false;
        pendingAddress = null;
        pendingAttempt = null;
        problem = value;
        render();
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        super.onRequestPermissionsResult(code, names, results);
        if (code == 1) {
            permissionsBlocked = checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED;
            setupRequested = permissionRequested && !permissionsBlocked;
            permissionRequested = false;
        }
        render();
    }

    private void authorize(BluetoothDevice device) {
        try {
            if (Monitor.running || waiting || starting) return;
            if (Target.readyDescriptor(this, device) == null) {
                report("The keyboard disconnected. Check Bluetooth settings.");
                return;
            }
            pendingAddress = device.getAddress();
            if (Target.associated(this, device)) {
                completeSelection(device.getAddress());
                return;
            }
            BluetoothDeviceFilter filter = new BluetoothDeviceFilter.Builder()
                .setAddress(device.getAddress()).build();
            AssociationRequest request = new AssociationRequest.Builder().setSingleDevice(true)
                .addDeviceFilter(filter).build();
            waiting = true;
            problem = "Confirm " + Target.displayName(device) + " in the Android prompt.";
            render();
            Object attempt = pendingAttempt = new Object();
            timer.postDelayed(() -> {
                if (!isDestroyed() && !dialogLaunched && attempt == pendingAttempt) {
                    report("No prompt appeared. Check Bluetooth and Location, then try again.");
                }
            }, 45000);
            getSystemService(CompanionDeviceManager.class).associate(request, getMainExecutor(),
                new CompanionDeviceManager.Callback() {
                    @Override public void onAssociationPending(IntentSender dialog) {
                        if (isDestroyed() || isFinishing() || attempt != pendingAttempt) return;
                        try {
                            startIntentSenderForResult(dialog, 3, null, 0, 0, 0);
                            dialogLaunched = true;
                        } catch (IntentSender.SendIntentException e) {
                            report("Android could not show the prompt. Try again.");
                        }
                    }

                    @Override public void onAssociationCreated(AssociationInfo info) {
                        // Start from the visible activity result, after the system dialog closes.
                    }

                    @Override public void onFailure(CharSequence reason) {
                        if (!isDestroyed() && !isFinishing() && attempt == pendingAttempt) {
                            report("Press Shift to wake your keyboard, then try again.");
                        }
                    }
                });
        } catch (RuntimeException failure) {
            report("Companion setup failed. Check Bluetooth and Location are on and retry.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 3 || !waiting) return;
        if (result != RESULT_OK || data == null) {
            report("Setup canceled. You can try again when you’re ready.");
            return;
        }
        AssociationInfo info = data.getParcelableExtra(CompanionDeviceManager.EXTRA_ASSOCIATION,
                AssociationInfo.class);
        completeSelection(Target.approvedAddress(info));
    }

    private void completeSelection(String approved) {
        try {
            if (!Monitor.running && pendingAddress != null
                    && Target.select(this, pendingAddress, approved)) {
                Monitor.message = "Auto-reconnect is off";
                starting = true;
                report(null);
                start(Monitor.START);
                timer.postDelayed(() -> {
                    if (starting && !Monitor.running) {
                        starting = false;
                        report("Auto-reconnect didn’t start. Check Bluetooth and try again.");
                    }
                }, 5000);
                return;
            }
            report("Keyboard approval could not be verified. Check the name and try again.");
        } catch (RuntimeException failure) {
            report("Unable to verify Bluetooth access. Try again.");
        }
    }

    private void start(String action) {
        try {
            startForegroundService(new Intent(this, Monitor.class).setAction(action));
        } catch (RuntimeException failure) {
            starting = false;
            report("Android blocked auto-reconnect. Open the app and check Nearby devices permission.");
        }
    }
}
