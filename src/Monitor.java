package local.shadow.goreconnect;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattConnectionSettings;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.hardware.input.InputManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;

public final class Monitor extends Service implements InputManager.InputDeviceListener {
    static final String START = "start";
    static final String RETRY = "retry";
    static boolean running;
    enum Connection { CHECKING, OFF, WAITING, READY }
    static Connection connection = Connection.CHECKING;
    static String message = "Auto-reconnect is off";
    private static final String CHANNEL = "keyboard";
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Policy policy = new Policy();
    private final Runnable tick = this::check;
    private Target target;
    private boolean watching;
    // Bluetooth broadcasts are a hint only. Always re-read the selected link and
    // companion authorization, never act on a transport or state supplied by an intent.
    private final BroadcastReceiver changes = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (stopped || target == null) return;
            if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())) {
                schedule(100);
                return;
            }
            BluetoothDevice changed = intent.getParcelableExtra(
                    BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class);
            if (target.device.equals(changed)) schedule(100);
        }
    };
    private BluetoothGatt passive;
    private boolean listenerAttempted;
    private long scheduledAt = Long.MAX_VALUE;
    private boolean stopped;
    private String lastNotice;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && "stop".equals(intent.getAction())) {
            finishMonitoring("Auto-reconnect stopped");
            return START_NOT_STICKY;
        }
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            finishMonitoring("Allow Nearby devices to choose a keyboard.");
            return START_NOT_STICKY;
        }
        try {
            getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Keyboard connection", NotificationManager.IMPORTANCE_LOW));
            startForeground(1, notice("Checking keyboard"));
            lastNotice = null;
            if (!running) {
                target = Target.selected(this);
                // Only gate a new session. A restarted monitor must survive normal sleep.
                if (target == null || !Target.associated(this, target.device)
                        || (intent != null && START.equals(intent.getAction()) && !target.readyToStart(this))) {
                    finishMonitoring("Check your keyboard connection and try again.");
                    return START_NOT_STICKY;
                }
                IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED);
                filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED);
                filter.addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
                filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
                // Android's Bluetooth stack runs in a separate privileged process.
                registerReceiver(changes, filter, RECEIVER_EXPORTED);
                watching = true;
                running = true;
                getSystemService(InputManager.class).registerInputDeviceListener(this, main);
            }
            checkConnection(intent != null && RETRY.equals(intent.getAction()));
        } catch (RuntimeException failure) {
            finishMonitoring("Auto-reconnect could not start. Check Bluetooth and choose your keyboard again.");
        }
        return stopped ? START_NOT_STICKY : START_STICKY;
    }

    private Notification notice(String detail) {
        PendingIntent open = PendingIntent.getActivity(this, 0,
            new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 1,
            new Intent(this, Monitor.class).setAction("stop"), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle(target == null ? "GO Reconnect" : "GO Reconnect · " + target.label)
            .setContentText(detail).setContentIntent(open)
            .setOngoing(true).setOnlyAlertOnce(true)
            .addAction(new Notification.Action.Builder(null, "Stop", stop).build()).build();
    }

    private void show(Connection state, String detail) {
        connection = state;
        message = target == null ? detail : target.label + "\n" + detail;
        if (!detail.equals(lastNotice)) {
            getSystemService(NotificationManager.class).notify(1, notice(detail));
            lastNotice = detail;
        }
    }

    private void schedule(long delay) {
        long when = SystemClock.uptimeMillis() + delay;
        if (stopped || scheduledAt <= when) return;
        main.removeCallbacks(tick);
        scheduledAt = when;
        main.postAtTime(tick, when);
    }

    private void check() {
        scheduledAt = Long.MAX_VALUE;
        checkConnection(false);
    }

    private void checkConnection(boolean manual) {
        if (stopped) return;
        try {
            if (!getSystemService(BluetoothManager.class).getAdapter().isEnabled()) {
                releaseClient();
                listenerAttempted = false;
                policy.observe(SystemClock.elapsedRealtime(), false, false);
                show(Connection.OFF, "Bluetooth is off. Turn it on in Bluetooth settings.");
                schedule(5000);
                return;
            }
            if (target.device.getBondState() != BluetoothDevice.BOND_BONDED
                    || !target.device.getAddress().equals(Target.savedAddress(this))
                    || !Target.associated(this, target.device)) {
                finishMonitoring("Keyboard access lost. Check pairing and choose your keyboard again.");
                return;
            }
            long now = SystemClock.elapsedRealtime();
            // One Android-managed auto-connect registration survives ordinary sleep.
            if (passive == null && (!listenerAttempted || manual)
                    && target.route == Keyboard.Route.BLE) {
                listenerAttempted = true;
                armWakeListener();
            }
            boolean linked = target.linked();
            Keyboard.Input input = linked ? target.inputState(this) : Keyboard.Input.MISSING;
            policy.observe(now, linked, input != Keyboard.Input.MISSING);
            if (manual || policy.due(now)) {
                // Recheck after enumerating inputs. A dropped link cancels the due
                // request rather than running a tight deadline loop while offline.
                if (!manual && !target.linked()) {
                    policy.observe(now, false, false);
                    schedule(100);
                    return;
                }
                policy.requested(now, linked);
                int result = target.device.connect();
                show(result == BluetoothStatusCodes.SUCCESS ? Connection.CHECKING : Connection.WAITING,
                    result == BluetoothStatusCodes.SUCCESS
                    ? "Connection requested. Waiting for your keyboard…"
                    : "Couldn’t connect. Press Shift, then try again.");
                schedule(2000);
                return;
            }
            if (!linked) {
                show(Connection.WAITING, "Press Shift to wake your keyboard. Give it a moment to reconnect.");
            } else if (input == Keyboard.Input.MATCH) {
                show(Connection.READY, "Connected");
            } else if (input == Keyboard.Input.UNVERIFIED) {
                show(Connection.WAITING, "Bluetooth is connected. Android can’t identify the keyboard. Check for a second keyboard.");
            } else {
                show(Connection.WAITING, "Bluetooth is connected. Waiting for Android to enable typing.");
            }
            schedule(policy.delay(now));
        } catch (SecurityException ex) {
            finishMonitoring("Bluetooth access lost. Check Nearby devices and choose your keyboard again.");
        } catch (RuntimeException failure) {
            show(Connection.CHECKING, "Bluetooth temporarily unavailable. Retrying.");
            schedule(10000);
        }
    }

    // Keep one passive LE client. Android handles the radio and reports the return.
    private void armWakeListener() {
        BluetoothGattConnectionSettings settings = new BluetoothGattConnectionSettings.Builder()
            .setTransport(BluetoothDevice.TRANSPORT_LE).setAutoConnectEnabled(true)
            .setAutomaticMtuEnabled(false).build();
        try {
            passive = target.device.connectGatt(settings, getMainExecutor(), new BluetoothGattCallback() {
                @Override public void onConnectionStateChange(BluetoothGatt client, int status, int state) {
                    if (stopped || client != passive) return;
                    if (state == BluetoothProfile.STATE_DISCONNECTED) {
                        policy.observe(SystemClock.elapsedRealtime(), false, false);
                        // A failed client registration needs explicit user action.
                        if (status == BluetoothGatt.GATT_FAILURE) releaseClient();
                    }
                    schedule(100);
                }
            });
        } catch (SecurityException denied) {
            throw denied;
        } catch (RuntimeException unavailable) {
            // Allow a manual retry without starting a background registration loop.
            passive = null;
        }
    }

    private void releaseClient() {
        BluetoothGatt previous = passive;
        passive = null;
        if (previous != null) {
            try { previous.close(); } catch (SecurityException revoked) { /* Permission withdrawn. */ }
        }
    }

    @Override public void onInputDeviceAdded(int id) { schedule(100); }
    @Override public void onInputDeviceRemoved(int id) { schedule(100); }
    @Override public void onInputDeviceChanged(int id) { schedule(100); }

    private void finishMonitoring(String reason) {
        stopped = true;
        main.removeCallbacks(tick);
        releaseClient();
        message = reason;
        stopSelf();
    }

    @Override public void onDestroy() {
        if (!stopped) message = "Auto-reconnect stopped";
        stopped = true;
        running = false;
        connection = Connection.CHECKING;
        main.removeCallbacksAndMessages(null);
        if (watching) unregisterReceiver(changes);
        getSystemService(InputManager.class).unregisterInputDeviceListener(this);
        releaseClient();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
