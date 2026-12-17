package local.shadow.goreconnect;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.companion.AssociationInfo;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.hardware.input.InputManager;
import android.view.InputDevice;

final class Target {
    static BluetoothDevice selected(Context context) {
        String address = context.getSharedPreferences("keyboard", 0).getString("selected", "");
        for (BluetoothDevice device : context.getSystemService(BluetoothManager.class)
                .getAdapter().getBondedDevices()) {
            if (device.getAddress().equals(address) && Policy.matches(device.getName())) {
                return device;
            }
        }
        return null;
    }

    static boolean associated(Context context, BluetoothDevice device) {
        for (AssociationInfo info : context.getSystemService(CompanionDeviceManager.class)
                .getMyAssociations()) {
            if (info.getDeviceMacAddress() != null &&
                    device.getAddress().equalsIgnoreCase(info.getDeviceMacAddress().toString())) {
                return true;
            }
        }
        return false;
    }

    static boolean linked(BluetoothDevice device) {
        int type = device.getType();
        return (type != BluetoothDevice.DEVICE_TYPE_CLASSIC
                && device.isConnected(BluetoothDevice.TRANSPORT_LE))
            || (type != BluetoothDevice.DEVICE_TYPE_LE
                && device.isConnected(BluetoothDevice.TRANSPORT_BREDR));
    }

    static String suffix(BluetoothDevice device) {
        String address = device.getAddress();
        return address.substring(address.length() - 5);
    }

    static boolean keyboardPresent(Context context, boolean linked) {
        if (!linked) return false;
        InputManager manager = context.getSystemService(InputManager.class);
        for (int id : manager.getInputDeviceIds()) {
            InputDevice input = manager.getInputDevice(id);
            if (input != null && input.isExternal() && !input.isVirtual()
                    && input.supportsSource(InputDevice.SOURCE_KEYBOARD)
                    && Policy.usable(linked, input.isEnabled(), Policy.matches(input.getName()))) {
                return true;
            }
        }
        return false;
    }
}
