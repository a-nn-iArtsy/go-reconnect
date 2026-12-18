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
    private Button enable;
    private Button retry;
    private boolean waiting;
    private String pendingAddress;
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
        text(content, "PAIRED KEYBOARDS · 0.4 PREVIEW", 13, 0xff68ffda).setLetterSpacing(0.15f);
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
        text(content, "Connect your keyboard in Bluetooth settings, then tap Enable. "
                + "To change keyboards, stop monitoring and enable again. When it sleeps, "
                + "tap any key to wake it and give it a moment before typing.", 16, 0xffa8b8d3);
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

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (dialogLaunched) state.putString("pending", pendingAddress);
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
        waiting = dialogLaunched = false;
        pendingAddress = null;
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
                if (Target.candidate(this, device)) choices.add(device);
            }
            if (choices.isEmpty()) {
                report("No paired keyboard identified. Connect a keyboard in Bluetooth settings, "
                        + "wake it and try again. Some keyboards don’t identify their type.");
                return;
            }
            String saved = Target.savedAddress(this);
            String[] labels = new String[choices.size()];
            for (int i = 0; i < choices.size(); i++) {
                BluetoothDevice option = choices.get(i);
                Keyboard.Route route = Target.route(option);
                String transport = route == Keyboard.Route.BLE ? "BLE"
                        : route == Keyboard.Route.CLASSIC ? "Classic" : "Connect first";
                labels[i] = Target.label(option) + "\n" + transport
                        + (Target.connected(option) ? " · Connected" : " · Offline")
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
            new AlertDialog.Builder(this).setTitle("Choose one paired keyboard")
                .setAdapter(rows, (dialog, i) -> authorize(choices.get(i)))
                .setNegativeButton("Cancel", null).show();
        } catch (RuntimeException failure) {
            report("Bluetooth unavailable. Check Nearby devices permission and try again.");
        }
    }

    private void authorize(BluetoothDevice device) {
        try {
            if (Monitor.running || waiting) return;
            if (Target.route(device) == Keyboard.Route.UNRESOLVED) {
                report("Connect the keyboard on one Bluetooth transport, then tap Enable again.");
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
            Monitor.message = "Confirm " + Target.label(device) + " in the Android prompt.";
            render();
            getSystemService(CompanionDeviceManager.class).associate(request, getMainExecutor(),
                new CompanionDeviceManager.Callback() {
                    @Override public void onAssociationPending(IntentSender dialog) {
                        if (isDestroyed() || isFinishing() || !device.getAddress().equals(pendingAddress)) return;
                        try {
                            startIntentSenderForResult(dialog, 3, null, 0, 0, 0);
                            dialogLaunched = true;
                        } catch (IntentSender.SendIntentException e) {
                            report("Android could not show the prompt. Tap Enable to retry.");
                        }
                    }

                    @Override public void onAssociationCreated(AssociationInfo info) {
                        // Start from the visible activity result, after the system dialog closes.
                    }

                    @Override public void onFailure(CharSequence reason) {
                        if (!isDestroyed() && device.getAddress().equals(pendingAddress)) {
                            report("Setup paused. Wake your keyboard and tap Enable again.");
                        }
                    }
                });
        } catch (RuntimeException failure) {
            report("Companion setup failed. Check Bluetooth and Location are on and retry.");
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 3) return;
        if (result != RESULT_OK || data == null) {
            report("Setup canceled. Tap Enable to try again.");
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
                report("Starting monitoring…");
                start(Monitor.START);
                return;
            }
            report("Keyboard approval could not be verified. Reconnect it and tap Enable.");
        } catch (RuntimeException failure) {
            report("Unable to verify Bluetooth access. Tap Enable to try again.");
        }
    }

    private void start(String action) {
        try {
            startForegroundService(new Intent(this, Monitor.class).setAction(action));
        } catch (RuntimeException failure) {
            report("Android blocked monitoring. Open the app and check Nearby devices permission.");
        }
    }
}
