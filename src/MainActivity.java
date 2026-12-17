package local.shadow.goreconnect;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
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
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;

public final class MainActivity extends Activity {
    private final Handler timer = new Handler(Looper.getMainLooper());
    private TextView status;
    private Button enable;
    private Button retry;
    private boolean waiting;
    private final Runnable refresh = new Runnable() {
        public void run() {
            render();
            timer.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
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
        text(content, "JLAB GO KEYS", 13, 0xff68ffda).setLetterSpacing(0.15f);
        text(content, "GO Reconnect", 32, 0xffffffff).setTypeface(Typeface.DEFAULT_BOLD);
        status = text(content, "", 18, 0xffd9e2fc);
        status.setMinLines(2);
        enable = button(content, "Enable", 0xff68ffda, 0xff001e19);
        enable.setOnClickListener(v -> {
            if (Monitor.running) {
                stopService(new Intent(this, Monitor.class));
            } else {
                begin();
            }
        });
        retry = button(content, "Reconnect now", 0xff212d44, 0xffffffff);
        retry.setOnClickListener(v -> start(Monitor.RETRY));
        text(content, "Connect your keyboard once, then enable monitoring. When it sleeps, "
                + "tap a key to wake it, then type when the keyboard is ready.", 16, 0xffa8b8d3);
        text(content, "Runs on this tablet. No typing is recorded.", 14, 0xff88a5be);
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
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(260), dp(56));
        params.setMargins(0, dp(8), 0, dp(8));
        parent.addView(button, params);
        return button;
    }

    @Override protected void onResume() {
        super.onResume();
        refresh.run();
    }

    @Override protected void onPause() {
        timer.removeCallbacks(refresh);
        super.onPause();
    }

    private void render() {
        status.setText(Monitor.message);
        enable.setText(Monitor.running ? "Stop monitoring" : "Enable");
        enable.setEnabled(!waiting);
        retry.setVisibility(Monitor.running ? View.VISIBLE : View.GONE);
    }

    private void report(String value) {
        waiting = false;
        Monitor.message = value;
        render();
    }

    private void begin() {
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 1);
        } else if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED && !getPreferences(0).getBoolean("asked", false)) {
            getPreferences(0).edit().putBoolean("asked", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        } else {
            chooseKeyboard();
        }
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        super.onRequestPermissionsResult(code, names, results);
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            report("Allow Nearby devices in App info → Permissions, then tap Enable.");
            return;
        }
        begin();
    }

    private void chooseKeyboard() {
        try {
            BluetoothAdapter adapter = getSystemService(BluetoothManager.class).getAdapter();
            if (adapter == null || !adapter.isEnabled()) {
                report("Turn on Bluetooth, then tap Enable.");
                return;
            }
            ArrayList<BluetoothDevice> choices = new ArrayList<>();
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                if (Policy.matches(device.getName())) choices.add(device);
            }
            BluetoothDevice saved = Target.selected(this);
            if (saved != null && Target.associated(this, saved)
                    && (Target.linked(saved) || choices.stream().noneMatch(Target::linked))) {
                authorize(saved);
            } else if (choices.isEmpty()) {
                report("Pair JLab GO Keys in Bluetooth settings first, then tap Enable.");
            } else if (choices.size() == 1) {
                authorize(choices.get(0));
            } else {
                String[] labels = new String[choices.size()];
                for (int i = 0; i < choices.size(); i++) {
                    BluetoothDevice option = choices.get(i);
                    labels[i] = "GO Keys · " + Target.suffix(option)
                        + (Target.linked(option) ? " · Connected" : "")
                        + (Target.associated(this, option) ? " · Saved" : "");
                }
                new AlertDialog.Builder(this).setTitle("Choose your keyboard")
                    .setItems(labels, (dialog, i) -> authorize(choices.get(i))).show();
            }
        } catch (RuntimeException failure) {
            report("Bluetooth unavailable. Check Nearby devices permission and try again.");
        }
    }

    private void authorize(BluetoothDevice device) {
        try {
            getSharedPreferences("keyboard", 0).edit().putString("selected", device.getAddress()).apply();
            if (Target.associated(this, device)) {
                start(Monitor.START);
                return;
            }
            BluetoothDeviceFilter filter = new BluetoothDeviceFilter.Builder()
                .setAddress(device.getAddress()).build();
            AssociationRequest request = new AssociationRequest.Builder().setSingleDevice(true)
                .addDeviceFilter(filter).build();
            waiting = true;
            Monitor.message = "Confirm JLab GO Keys in the Android prompt.";
            render();
            getSystemService(CompanionDeviceManager.class).associate(request, getMainExecutor(),
                new CompanionDeviceManager.Callback() {
                    @Override public void onAssociationPending(IntentSender dialog) {
                        if (isDestroyed()) return;
                        try {
                            startIntentSenderForResult(dialog, 3, null, 0, 0, 0);
                        } catch (IntentSender.SendIntentException e) {
                            report("Android could not show the prompt. Tap Enable to retry.");
                        }
                    }

                    @Override public void onAssociationCreated(AssociationInfo info) {
                        // Start from the visible activity result, after the system dialog closes.
                    }

                    @Override public void onFailure(CharSequence reason) {
                        if (!isDestroyed()) report("Setup paused. Wake GO Keys and tap Enable again.");
                    }
                });
        } catch (RuntimeException failure) {
            report("Companion setup failed. Check Bluetooth and Location are on and retry.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 3) return;
        waiting = false;
        if (result == RESULT_OK) start(Monitor.START);
        else report("Setup canceled. Tap Enable to try again.");
    }

    private void start(String action) {
        try {
            startForegroundService(new Intent(this, Monitor.class).setAction(action));
        } catch (RuntimeException failure) {
            report("Android blocked monitoring. Open the app and check Nearby devices permission.");
        }
    }
}
