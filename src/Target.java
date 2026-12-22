package local.shadow.goreconnect;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.companion.AssociationInfo;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.input.InputManager;
import android.view.InputDevice;

/** An immutable snapshot of the one device selected for a monitoring session. */
final class Target {
    final BluetoothDevice device;
    final Keyboard.Route route;
    final String label;
    private final String descriptor;

    private Target(BluetoothDevice device, Keyboard.Route route, String descriptor) {
        this.device = device;
        this.route = route;
        this.label = displayName(device);
        this.descriptor = descriptor;
    }

    static BluetoothDevice bonded(Context context, String address) {
        for (BluetoothDevice device : context.getSystemService(BluetoothManager.class)
                .getAdapter().getBondedDevices()) {
            if (device.getAddress().equalsIgnoreCase(address)) return device;
        }
        return null;
    }

    static String approvedAddress(AssociationInfo info) {
        return info == null || info.getDeviceMacAddress() == null ? null
                : info.getDeviceMacAddress().toString();
    }

    static boolean associated(Context context, BluetoothDevice device) {
        for (AssociationInfo info : context.getSystemService(CompanionDeviceManager.class)
                .getMyAssociations()) {
            if (device.getAddress().equalsIgnoreCase(approvedAddress(info))) return true;
        }
        return false;
    }

    private static Keyboard.Kind kind(BluetoothDevice device) {
        BluetoothClass cls = device.getBluetoothClass();
        if (cls == null) return Keyboard.Kind.UNKNOWN;
        int code = cls.getDeviceClass();
        if (code == BluetoothClass.Device.PERIPHERAL_KEYBOARD
                || code == BluetoothClass.Device.PERIPHERAL_KEYBOARD_POINTING) {
            return Keyboard.Kind.KEYBOARD;
        }
        if (code == 0 || code == BluetoothClass.Device.PERIPHERAL_NON_KEYBOARD_NON_POINTING
                || cls.getMajorDeviceClass() == BluetoothClass.Device.Major.UNCATEGORIZED) {
            return Keyboard.Kind.UNKNOWN;
        }
        return Keyboard.Kind.OTHER;
    }

    static boolean candidate(Context context, BluetoothDevice device) {
        Keyboard.Kind kind = kind(device);
        String name = device.getName();
        if (Keyboard.eligible(kind, name, false, false)) return true;
        if (kind != Keyboard.Kind.UNKNOWN || !connected(device)) return false;
        return Keyboard.eligible(kind, name, true, inputs(context, name).binding(false) != null);
    }

    // A live Bluetooth link alone is insufficient. Require an unambiguous,
    // enabled external typing device too. Neither signal proves a key was pressed.
    static String readyDescriptor(Context context, BluetoothDevice device) {
        if (device.getBondState() != BluetoothDevice.BOND_BONDED || !connected(device)
                || kind(device) == Keyboard.Kind.OTHER || route(device) == Keyboard.Route.UNRESOLVED) {
            return null;
        }
        return inputs(context, device.getName()).binding(conflictingPeer(context, device));
    }

    static boolean connected(BluetoothDevice device) {
        int type = device.getType();
        return (type != BluetoothDevice.DEVICE_TYPE_CLASSIC
                && device.isConnected(BluetoothDevice.TRANSPORT_LE))
            || (type != BluetoothDevice.DEVICE_TYPE_LE
                && device.isConnected(BluetoothDevice.TRANSPORT_BREDR));
    }

    static Keyboard.Route route(BluetoothDevice device) {
        int type = device.getType();
        boolean le = type != BluetoothDevice.DEVICE_TYPE_CLASSIC;
        boolean classic = type != BluetoothDevice.DEVICE_TYPE_LE;
        return Keyboard.route(le, classic, le && device.isConnected(BluetoothDevice.TRANSPORT_LE),
                classic && device.isConnected(BluetoothDevice.TRANSPORT_BREDR));
    }

    boolean linked() {
        return device.isConnected(route == Keyboard.Route.BLE
                ? BluetoothDevice.TRANSPORT_LE : BluetoothDevice.TRANSPORT_BREDR);
    }

    static String displayName(BluetoothDevice device) {
        String name = device.getName();
        if (name == null || name.trim().isEmpty()) name = "Keyboard";
        return name.replaceAll("[\\p{Cc}\\p{Cf}]", " ").trim();
    }

    static String label(BluetoothDevice device) {
        String address = device.getAddress();
        return displayName(device) + " · " + address.substring(address.length() - 5);
    }

    private static Keyboard.Inputs inputs(Context context, String name) {
        Keyboard.Inputs inputs = new Keyboard.Inputs(name);
        InputManager manager = context.getSystemService(InputManager.class);
        for (int id : manager.getInputDeviceIds()) {
            InputDevice input = manager.getInputDevice(id);
            if (input != null && input.isExternal() && !input.isVirtual() && input.isEnabled()
                    && input.supportsSource(InputDevice.SOURCE_KEYBOARD)
                    && input.getKeyboardType() == InputDevice.KEYBOARD_TYPE_ALPHABETIC) {
                inputs.add(input.getName(), input.getDescriptor());
            }
        }
        return inputs;
    }

    private static boolean conflictingPeer(Context context, BluetoothDevice selected) {
        String name = selected.getName();
        for (BluetoothDevice device : context.getSystemService(BluetoothManager.class)
                .getAdapter().getBondedDevices()) {
            if (!selected.equals(device) && Keyboard.sameName(name, device.getName())
                    && connected(device)) return true;
        }
        return false;
    }

    Keyboard.Input inputState(Context context) {
        return inputs(context, device.getName()).result(descriptor, conflictingPeer(context, device));
    }

    static String savedAddress(Context context) {
        return context.getSharedPreferences("keyboard", 0).getString("selected", "");
    }

    // Check the selected bond, prompt result and live association before committing any state.
    static boolean select(Context context, String address, String approved) {
        BluetoothDevice device = bonded(context, address);
        if (device == null || !Keyboard.authorized(address, device.getAddress(), approved)
                || !associated(context, device)) return false;
        String descriptor = readyDescriptor(context, device);
        if (descriptor == null) return false;
        Keyboard.Route route = route(device);
        if (!connected(device) || route == Keyboard.Route.UNRESOLVED) return false;
        SharedPreferences prefs = context.getSharedPreferences("keyboard", 0);
        prefs.edit().putString("selected", address).putString("descriptor", descriptor)
                .putString("route", route.name()).apply();
        return true;
    }

    boolean readyToStart(Context context) {
        return descriptor != null && descriptor.equals(readyDescriptor(context, device))
                && route == route(device);
    }

    static Target selected(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("keyboard", 0);
        BluetoothDevice device = bonded(context, savedAddress(context));
        if (device == null || kind(device) == Keyboard.Kind.OTHER) return null;
        String route = prefs.getString("route", "");
        if (Keyboard.Route.BLE.name().equals(route)
                && device.getType() != BluetoothDevice.DEVICE_TYPE_CLASSIC) {
            return new Target(device, Keyboard.Route.BLE, prefs.getString("descriptor", null));
        }
        if (Keyboard.Route.CLASSIC.name().equals(route)
                && device.getType() != BluetoothDevice.DEVICE_TYPE_LE) {
            return new Target(device, Keyboard.Route.CLASSIC, prefs.getString("descriptor", null));
        }
        return null;
    }
}
