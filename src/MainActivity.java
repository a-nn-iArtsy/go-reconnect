package local.shadow.goreconnect;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothStatusCodes;
import android.companion.AssociationInfo;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ArrayAdapter;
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
    private boolean permissionsBlocked;
    private String problem;
    private static final String NEARBY = "Open App info, tap Permissions, then allow Nearby devices. Return here to choose your keyboard.";
    private Button retry;
    private boolean waiting;
    private boolean checkWhenVisible = true;
    private boolean permissionPrompt;
    private boolean missingKeyboard;
    private boolean allowConnect;
    private Object connectionAttempt;
    private AlertDialog picker;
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
            problem = state.getString("problem");
            checkWhenVisible = state.getBoolean("check");
            permissionPrompt = state.getBoolean("permissionPrompt");
            missingKeyboard = state.getBoolean("missingKeyboard");
            permissionsBlocked = state.getBoolean("blocked");
            allowConnect = state.getBoolean("allowConnect");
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
        content.setPadding(dp(26), dp(36), dp(26), dp(36));
        page.addView(content);
        text(content, "GO Reconnect  /  0.6 RC1", 15, 0xff68ffda).setLetterSpacing(0.08f);
        heading = text(content, "", 28, 0xffffffff);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        heading.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status = text(content, "", 18, 0xffd9e2fc);
        enable = button(content, "Check again", 0xff68ffda, 0xff001e19);
        enable.setOnClickListener(v -> {
            if (permissionsBlocked) openSettings(true);
            else if (!Monitor.running && !waiting) begin();
        });
        hint = text(content, "", 16, 0xffb7c7df);
        retry = button(content, "Reconnect now", 0xff212d44, 0xffffffff);
        retry.setOnClickListener(v -> {
            if (Monitor.running) start(Monitor.RETRY);
        });
        settings = button(content, "Bluetooth settings", 0xff212d44, 0xffffffff);
        settings.setOnClickListener(v -> openSettings(false));
        notices = button(content, "Show status notification", 0xff172233, 0xffd9e2fc);
        notices.setOnClickListener(v -> {
            if (getPreferences(0).getBoolean("asked", false)) {
                openSettings(true);
            } else {
                getPreferences(0).edit().putBoolean("asked", true).apply();
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
            }
        });
        stop = button(content, "Stop monitoring", 0xff172233, 0xffd9e2fc);
        stop.setOnClickListener(v -> stopService(new Intent(this, Monitor.class)));
        text(content, "Your typing stays private. This app never reads keystrokes.", 14, 0xff9cb3cc);
        render();
        setContentView(page);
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
        state.putString("problem", problem);
        state.putBoolean("allowConnect", allowConnect && dialogLaunched);
        state.putBoolean("check", connectionAttempt != null || checkWhenVisible || (picker != null && picker.isShowing()));
        state.putBoolean("permissionPrompt", permissionPrompt);
        state.putBoolean("missingKeyboard", missingKeyboard);
        state.putBoolean("blocked", permissionsBlocked);
        if (dialogLaunched) state.putString("pending", pendingAddress);
    }

    @Override protected void onResume() {
        super.onResume();
        refresh.run();
        if ((checkWhenVisible || missingKeyboard) && !permissionPrompt && !waiting && !Monitor.running) {
            checkWhenVisible = false;
            if (permissionsBlocked && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) return;
            begin();
        }
        checkWhenVisible = false;
    }

    @Override protected void onPause() {
        timer.removeCallbacks(refresh);
        if (connectionAttempt != null) {
            report(null);
            checkWhenVisible = true;
        }
        super.onPause();
    }

    @Override protected void onDestroy() {
        timer.removeCallbacksAndMessages(null);
        if (picker != null) picker.dismiss();
        super.onDestroy();
    }

    private void openSettings(boolean appInfo) {
        try {
            startActivity(appInfo ? new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", getPackageName(), null))
                    : new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
            checkWhenVisible = !Monitor.running;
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
        if (active || (permissionsBlocked && checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                == PackageManager.PERMISSION_GRANTED)) {
            permissionsBlocked = false;
            problem = null;
        }
        String detail = problem;
        if (detail == null && !Monitor.message.equals("Monitoring is off")
                && !Monitor.message.equals("Monitoring stopped")) detail = Monitor.message;
        update(heading, active ? "Monitoring is on" : connectionAttempt != null ? "Connecting keyboard" : waiting ? "Approve your keyboard"
                : permissionsBlocked ? "Allow Nearby devices"
                : missingKeyboard ? "No keyboard found"
                : detail != null ? "Setup paused" : "Find your keyboard");
        update(status, active ? Monitor.message : detail != null ? detail
                : checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
                    ? "To choose a keyboard, wake it and tap Check again."
                    : "Allow Nearby devices so GO Reconnect can find your connected Bluetooth keyboards.");
        update(enable, permissionsBlocked ? "Open App info" : "Check again");
        enable.setVisibility(active || waiting || permissionPrompt ? View.GONE : View.VISIBLE);
        settings.setVisibility(waiting || permissionPrompt || permissionsBlocked ? View.GONE : View.VISIBLE);
        retry.setVisibility(active ? View.VISIBLE : View.GONE);
        notices.setVisibility(active && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED ? View.VISIBLE : View.GONE);
        stop.setVisibility(active ? View.VISIBLE : View.GONE);
        update(hint, active ? "You can leave the app. After sleep, press Shift once, wait a moment, then type. If that fails, tap Reconnect now."
                : connectionAttempt != null ? "Press Shift once to wake it. Keep this screen open for a moment."
                : waiting ? "Check the name before you approve. Cancel to choose again."
                : permissionsBlocked ? "Nearby devices lets the app find your paired keyboard."
                : missingKeyboard ? "Return here after connecting. The app will check again automatically."
                : "You choose which keyboard to monitor. Other devices can stay connected.");
    }

    private void report(String value) {
        waiting = dialogLaunched = false;
        pendingAddress = null;
        pendingAttempt = null;
        connectionAttempt = null;
        allowConnect = false;
        missingKeyboard = false;
        problem = value;
        render();
    }

    private void begin() {
        if (permissionPrompt || waiting || Monitor.running || (picker != null && picker.isShowing())) return;
        checkWhenVisible = false;
        missingKeyboard = false;
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            permissionPrompt = true;
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
        } else {
            chooseKeyboard();
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        super.onRequestPermissionsResult(code, names, results);
        if (code != 1) return;
        permissionPrompt = false;
        if (isFinishing() || isDestroyed() || Monitor.running) return;
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsBlocked = true;
            report(NEARBY);
            return;
        }
        if (results.length == 0) {
            report("Setup paused. Tap Check again to continue.");
            return;
        }
        begin();
    }

    private void noKeyboard(String reason) {
        report(reason);
        missingKeyboard = true;
        render();
    }

    private void showPicker(AlertDialog.Builder builder) {
        picker = builder.create();
        picker.setOnDismissListener(dialog -> {
            if (picker == dialog) picker = null;
        });
        picker.show();
    }

    private void confirmKeyboard(BluetoothDevice device, boolean fromList) {
        try {
            boolean offline = !Target.connected(device);
            String name = fromList ? Target.label(device) : Target.displayName(device);
            showPicker(new AlertDialog.Builder(this)
                .setTitle(offline ? "Connect this keyboard?" : "Use this keyboard?")
                .setMessage(name + (offline
                        ? " is paired but offline. Press Shift to wake it. Android will try to connect it once you approve."
                        : " is connected.") + "\n\nOnly this keyboard will be monitored. Other devices can stay connected.")
                .setPositiveButton(offline ? "Connect" : "Use keyboard",
                        (dialog, which) -> authorize(device, offline))
                .setNegativeButton("Cancel", null));
        } catch (RuntimeException unavailable) {
            report("Could not check the keyboard. Check Bluetooth and Nearby devices access.");
        }
    }

    private void chooseKeyboard() {
        try {
            BluetoothAdapter adapter = getSystemService(BluetoothManager.class).getAdapter();
            if (adapter == null) {
                report("Android could not find Bluetooth on this device.");
                return;
            }
            if (!adapter.isEnabled()) {
                noKeyboard("Open Bluetooth settings, turn on Bluetooth and connect your keyboard.");
                return;
            }
            ArrayList<BluetoothDevice> choices = new ArrayList<>();
            ArrayList<BluetoothDevice> offline = new ArrayList<>();
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                if (!Target.candidate(this, device)) continue;
                if (!Target.connected(device)) offline.add(device);
                else if (Target.route(device) != Keyboard.Route.UNRESOLVED) choices.add(device);
            }
            if (choices.isEmpty()) choices.addAll(offline);
            if (choices.isEmpty()) {
                noKeyboard("Press Shift to wake your keyboard and tap Check again. "
                        + "If it still does not appear, tap Bluetooth settings and connect it.");
                return;
            }
            report(null);
            if (choices.size() == 1) {
                confirmKeyboard(choices.get(0), false);
                return;
            }
            String saved = Target.savedAddress(this);
            String[] labels = new String[choices.size()];
            for (int i = 0; i < choices.size(); i++) {
                BluetoothDevice option = choices.get(i);
                labels[i] = Target.label(option) + (Target.connected(option) ? "\nConnected" : "\nPaired, offline")
                        + (option.getAddress().equals(saved) ? " · Last selected" : "");
            }
            // Default dialog rows can truncate the address and transport on small screens.
            ArrayAdapter<String> rows = new ArrayAdapter<String>(
                    this, android.R.layout.simple_list_item_1, labels) {
                @Override public View getView(int position, View recycled, ViewGroup parent) {
                    TextView row = (TextView) super.getView(position, recycled, parent);
                    row.setSingleLine(false);
                    row.setEllipsize(null);
                    row.setPadding(dp(22), dp(12), dp(22), dp(12));
                    row.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    return row;
                }
            };
            showPicker(new AlertDialog.Builder(this).setTitle("Which keyboard should we monitor?")
                .setAdapter(rows, (dialog, i) -> confirmKeyboard(choices.get(i), true))
                .setNeutralButton("Bluetooth settings", (dialog, i) -> openSettings(false))
                .setNegativeButton("Cancel", null));
        } catch (RuntimeException failure) {
            report("Bluetooth unavailable. Check Nearby devices permission and try again.");
        }
    }

    private void authorize(BluetoothDevice device, boolean offline) {
        try {
            if (Monitor.running || waiting) return;
            if (device.getBondState() != BluetoothDevice.BOND_BONDED || !Target.candidate(this, device)
                    || (!offline && (!Target.connected(device) || Target.route(device) == Keyboard.Route.UNRESOLVED))) {
                noKeyboard("That keyboard is no longer available. Connect it and tap Check again.");
                return;
            }
            allowConnect = offline;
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
            problem = "Confirm " + Target.label(device) + " in the Android prompt.";
            render();
            Object attempt = pendingAttempt = new Object();
            timer.postDelayed(() -> {
                if (!isDestroyed() && !dialogLaunched && attempt == pendingAttempt) {
                    report("No prompt appeared. Check Bluetooth and Location, then tap Check again.");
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
                            report("Android could not show the prompt. Tap Check again to retry.");
                        }
                    }

                    @Override public void onAssociationCreated(AssociationInfo info) {
                        // Start from the visible activity result, after the system dialog closes.
                    }

                    @Override public void onFailure(CharSequence reason) {
                        if (!isDestroyed() && !isFinishing() && attempt == pendingAttempt) {
                            report("Wake your keyboard and tap Check again.");
                        }
                    }
                });
        } catch (RuntimeException failure) {
            report("Companion setup failed. Check Bluetooth and Location are on and retry.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 3 || pendingAddress == null) return;
        if (result != RESULT_OK || data == null) {
            report("Setup canceled. Tap Check again to restart setup.");
            return;
        }
        AssociationInfo info = data.getParcelableExtra(CompanionDeviceManager.EXTRA_ASSOCIATION,
                AssociationInfo.class);
        completeSelection(Target.approvedAddress(info));
    }

    private void completeSelection(String approved) {
        try {
            if (Monitor.running || pendingAddress == null) return;
            if (allowConnect) {
                allowConnect = false;
                BluetoothDevice selected = Target.bonded(this, pendingAddress);
                if (selected == null || !Keyboard.authorized(pendingAddress, selected.getAddress(), approved)
                        || !Target.candidate(this, selected) || !Target.associated(this, selected)
                        || selected.getBondState() != BluetoothDevice.BOND_BONDED) {
                    report("Keyboard approval could not be verified. Tap Check again.");
                    return;
                }
                if (!Target.connected(selected)) {
                    connectOnce(selected, approved);
                    return;
                }
            }
            if (Target.select(this, pendingAddress, approved)) {
                Monitor.message = "Monitoring is off";
                report(null);
                start(Monitor.START);
                return;
            }
            report("Keyboard approval could not be verified. Reconnect it and tap Check again.");
        } catch (RuntimeException failure) {
            report("Unable to verify Bluetooth access. Tap Check again to restart setup.");
        }
    }

    // Only an explicit Connect on a named, paired and approved keyboard gets one
    // request. Android accepts asynchronously. Keep setup blocked until a live
    // link is verified by Target.select, including its current authorization.
    private void connectOnce(BluetoothDevice selected, String approved) {
        dialogLaunched = false;
        pendingAttempt = null;
        waiting = true;
        problem = "Waiting for " + Target.displayName(selected);
        Object attempt = connectionAttempt = new Object();
        render();
        if (selected.connect() != BluetoothStatusCodes.SUCCESS) {
            noKeyboard("Android could not start the connection. Try Bluetooth settings.");
            return;
        }
        timer.postDelayed(new Runnable() {
            private int remaining = 24;
            @Override public void run() {
                if (attempt != connectionAttempt || isFinishing() || isDestroyed()) return;
                try {
                    if (Target.connected(selected)) {
                        connectionAttempt = null;
                        completeSelection(approved);
                    } else if (--remaining > 0) {
                        timer.postDelayed(this, 500);
                    } else {
                        noKeyboard("No response. Wake your keyboard and tap Check again, or use Bluetooth settings.");
                    }
                } catch (RuntimeException failure) {
                    report("Unable to check the keyboard. Check Nearby devices access.");
                }
            }
        }, 500);
    }

    private void start(String action) {
        try {
            startForegroundService(new Intent(this, Monitor.class).setAction(action));
        } catch (RuntimeException failure) {
            report("Android blocked monitoring. Open the app and check Nearby devices permission.");
        }
    }
}
