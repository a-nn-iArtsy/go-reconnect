package local.shadow.goreconnect;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattConnectionSettings;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.content.Intent;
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
    static String message = "Monitoring is off";
    private static final String CHANNEL = "keyboard";
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Policy policy = new Policy();
    private final Runnable tick = this::check;
    private BluetoothDevice target;
    private BluetoothGatt passive;
    private boolean listenerAttempted;
    private long scheduledAt = Long.MAX_VALUE;
    private boolean stopped;
    private String lastNotice;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (intent != null && "stop".equals(intent.getAction())) {
            finishMonitoring("Monitoring stopped");
            return START_NOT_STICKY;
        }
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)
                != PackageManager.PERMISSION_GRANTED) {
            finishMonitoring("Allow Nearby devices, then tap Enable.");
            return START_NOT_STICKY;
        }
        try {
            getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Keyboard connection", NotificationManager.IMPORTANCE_LOW));
            startForeground(1, notice("Checking GO Keys"));
            lastNotice = null;
            if (!running) {
                target = Target.selected(this);
                if (target == null || !Target.associated(this, target)) {
                    finishMonitoring("Connect GO Keys, then tap Enable to confirm access.");
                    return START_NOT_STICKY;
                }
                running = true;
                getSystemService(InputManager.class).registerInputDeviceListener(this, main);
            }
            checkConnection(intent != null && RETRY.equals(intent.getAction()));
        } catch (RuntimeException failure) {
            finishMonitoring("Monitoring could not start. Check Bluetooth and tap Enable.");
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
            .setContentTitle("GO Reconnect").setContentText(detail).setContentIntent(open)
            .setOngoing(true).setOnlyAlertOnce(true)
            .addAction(new Notification.Action.Builder(null, "Stop", stop).build()).build();
    }

    private void show(String detail) {
        message = detail;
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
                show("Bluetooth is off. Waiting for you to turn it on.");
                schedule(5000);
                return;
            }
            if (target.getBondState() != BluetoothDevice.BOND_BONDED || !Target.associated(this, target)) {
                finishMonitoring("GO Keys authorization lost. Connect it and tap Enable again.");
                return;
            }
            long now = SystemClock.elapsedRealtime();
            // One Android-managed auto-connect registration survives ordinary sleep.
            if (passive == null && (!listenerAttempted || manual)
                    && target.getType() != BluetoothDevice.DEVICE_TYPE_CLASSIC) {
                listenerAttempted = true;
                armWakeListener();
            }
            boolean linked = Target.linked(target);
            boolean present = Target.keyboardPresent(this, linked);
            policy.observe(now, linked, present);
            if (manual || policy.due(now)) {
                policy.requested(now);
                int result = target.connect();
                show(result == BluetoothStatusCodes.SUCCESS
                    ? "Reconnect requested once · Waiting for GO Keys"
                    : "Android returned " + result + " · Tap Reconnect now to try again");
                schedule(2000);
                return;
            }
            if (present) {
                show("GO Keys · " + Target.suffix(target) + " · Keyboard connected");
            } else if (!linked) {
                show(passive != null ? "Waiting for GO Keys · Tap a key to wake"
                    : "Wake GO Keys and tap Reconnect now");
            } else {
                show("Bluetooth linked · Waiting for keyboard input device");
            }
            schedule(policy.delay(now));
        } catch (SecurityException ex) {
            finishMonitoring("Bluetooth access lost. Tap Enable to authorize GO Keys.");
        } catch (RuntimeException failure) {
            show("Bluetooth temporarily unavailable. Retrying.");
            schedule(10000);
        }
    }

    // Keep one passive LE client. Android handles the radio and reports the return.
    private void armWakeListener() {
        BluetoothGattConnectionSettings settings = new BluetoothGattConnectionSettings.Builder()
            .setTransport(BluetoothDevice.TRANSPORT_LE).setAutoConnectEnabled(true)
            .setAutomaticMtuEnabled(false).build();
        try {
            passive = target.connectGatt(settings, getMainExecutor(), new BluetoothGattCallback() {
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
        if (!stopped) message = "Monitoring stopped";
        stopped = true;
        running = false;
        main.removeCallbacksAndMessages(null);
        getSystemService(InputManager.class).unregisterInputDeviceListener(this);
        releaseClient();
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
