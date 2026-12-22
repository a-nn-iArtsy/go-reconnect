package local.shadow.goreconnect;
import android.app.*;
import android.content.*;
import android.bluetooth.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.Manifest;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=37,manifest=Config.NONE,qualifiers="w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ReadySetupTest {
    MainActivity a;
    Application app;
    final String bt = Manifest.permission.BLUETOOTH_CONNECT;
    void launch() {
        app = RuntimeEnvironment.getApplication();
        a = Robolectric.buildActivity(MainActivity.class).setup().get();
    }

    TextView find(View v,String label) {
        if(v.getVisibility()!=View.VISIBLE) return null;
        if(v instanceof TextView && (!buttonOnly || v instanceof Button) && ((TextView)v).getText().toString().contains(label)) return (TextView)v;
        if(v instanceof ViewGroup) for(int i=0;i<((ViewGroup)v).getChildCount();i++) {
            TextView t=find(((ViewGroup)v).getChildAt(i),label);if(t!=null)return t;
        }
        return null;
    }

    TextView see(String label) {
        TextView t=find(a.findViewById(android.R.id.content),label);
        assertNotNull(label,t);return t;
    }

    boolean buttonOnly;
    void tap(String label) {
        buttonOnly=true;
        TextView t = see(label);assertTrue(label,t instanceof Button && t.performClick());buttonOnly=false;
    }

    void shot(String name) throws Exception {
        View v = a.findViewById(android.R.id.content);
        v.measure(View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1600,View.MeasureSpec.EXACTLY));
        v.layout(0,0,720,1600);
        Bitmap b=Bitmap.createBitmap(720,1600,Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(b));
        try(java.io.FileOutputStream f=new java.io.FileOutputStream("build/checks/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,f);}
    }

    BluetoothAdapter adapter;
    BluetoothDevice first;
    final String addr = "02:00:00:00:11:22";
    BluetoothDevice keyboard(String address,String name,boolean connected) {
        BluetoothDevice d=adapter.getRemoteDevice(address);
        ShadowBluetoothDevice dev=shadowOf(d);
        dev.setName(name);dev.setType(BluetoothDevice.DEVICE_TYPE_LE);
        dev.setBondState(BluetoothDevice.BOND_BONDED);
        dev.setConnected(BluetoothDevice.TRANSPORT_LE,connected);
        return d;
    }

    void configure(boolean online) {
        app=RuntimeEnvironment.getApplication();
        shadowOf(app).grantPermissions(bt);
        adapter=BluetoothAdapter.getDefaultAdapter();
        shadowOf(adapter).setEnabled(true);
        first=keyboard(addr,"JLab GO Keys",online);
        shadowOf(adapter).setBondedDevices(java.util.Collections.singleton(first));
    }

    private void addInput(int id, String name) {
        InputDevice d=InputDeviceBuilder.newBuilder().setId(id).setName(name)
                .setExternal(true).setDescriptor("keyboard-"+id)
                .setSources(InputDevice.SOURCE_KEYBOARD)
                .setKeyboardType(InputDevice.KEYBOARD_TYPE_ALPHABETIC).build();
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).addInputDevice(d);
    }
    private void noStart() {
        assertNull(shadowOf(app).getNextStartedService());
        assertEquals("",Target.savedAddress(a));
    }
    private void tick() {
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(1100));
    }
    private void noButton() {
        assertNull(find(a.findViewById(android.R.id.content),"Start monitoring"));
        noStart();
    }
    private android.companion.CompanionDeviceManager cdm() {
        return a.getSystemService(android.companion.CompanionDeviceManager.class);
    }

    @Test public void needsPermission() throws Exception {
        launch(); see("Check my keyboard"); noButton();
        tap("Check my keyboard");
        assertEquals(bt,shadowOf(a).getLastRequestedPermission().requestedPermissions[0]);
        a.onRequestPermissionsResult(1,new String[]{bt},new int[]{-1});
        tap("Open App info");
        assertEquals("android.settings.APPLICATION_DETAILS_SETTINGS",shadowOf(a).getNextStartedActivity().getAction());
        noStart();
    }

    @Test public void offlineAndReturnFromSettings() throws Exception {
        configure(false);
        launch();see("Connect your keyboard");noButton();shot("connect");
        tap("Bluetooth settings");
        assertEquals("android.settings.BLUETOOTH_SETTINGS",shadowOf(a).getNextStartedActivity().getAction());
        a.onPause();
        shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,true);
        addInput(7,"GO Keys");a.onResume();
        see("Start monitoring");see("JLab GO Keys");noStart();shot("ready");
        shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
        tick(); noButton();
    }

    @Test public void linkedWithoutKeyboardInput() {
        configure(true); launch(); see("Check your keyboard"); noButton();
        addInput(7,"Other keyboard");tick();noButton();
    }

    @Test public void approvalCannotRaceDisconnect() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); tap("Start monitoring");
        shadowOf(cdm()).addAssociation(addr);
        shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        noButton();
    }

    @Test public void committedOnlyAfterTap() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); shadowOf(cdm()).addAssociation(addr);
        noStart();
        tap("Start monitoring");
        assertEquals(addr,Target.savedAddress(a));
        assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
    }

    @Test public void wrongApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); tap("Start monitoring");
        shadowOf(cdm()).addAssociation("02:00:00:00:11:33");
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        noStart();
    }

    @Test public void canceledApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); tap("Start monitoring");
        a.onActivityResult(3,Activity.RESULT_CANCELED,null);noStart();see("Start monitoring");
    }

    @Test public void conflict() {
        configure(true);
        addInput(7,"GO Keys");
        BluetoothDevice second=keyboard("02:00:00:00:33:44","GO Keys",true);
        shadowOf(adapter).setBondedDevices(new java.util.LinkedHashSet<>(java.util.Arrays.asList(first,second)));
        launch();noButton();
    }

    @Test public void multiple() {
        configure(true);
        addInput(7,"GO Keys");
        addInput(9,"Desk Keys");
        BluetoothDevice second=keyboard("02:00:00:00:33:44","Desk Keys",true);
        shadowOf(adapter).setBondedDevices(new java.util.LinkedHashSet<>(java.util.Arrays.asList(first,second)));
        launch();see("Which keyboard");noStart();
        shadowOf(cdm()).addAssociation(second.getAddress());
        tap("Monitor Desk Keys");
        assertEquals(second.getAddress(),Target.savedAddress(a));
    }

    @Test public void linkedButInputRemoved() {
        configure(true);
        addInput(7,"GO Keys");
        launch();see("Start monitoring");
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        tick();noButton();
    }

    @Test public void staleStartTapRechecksInput() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        shadowOf(cdm()).addAssociation(addr);
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        tap("Start monitoring");noButton();
    }

    @Test public void inputLostDuringApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        tap("Start monitoring");
        shadowOf(cdm()).addAssociation(addr);
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        noButton();
    }

    @Test public void inputAppearsWhileVisible() {
        configure(true);
        launch();noButton();
        addInput(7,"GO Keys");tick();see("Start monitoring");noStart();
    }

    @Test public void bluetoothOff() {
        configure(true);
        addInput(7,"GO Keys");
        shadowOf(adapter).setEnabled(false);
        launch();see("Turn on Bluetooth");noButton();
    }

    @Test public void revokedAccess() {
        configure(true);
        addInput(7,"GO Keys");
        launch();see("Start monitoring");
        shadowOf(app).denyPermissions(bt);tick();see("Check my keyboard");noButton();
    }

    @Test public void serviceChecksBeforeStarting() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        shadowOf(cdm()).addAssociation(addr);
        tap("Start monitoring");
        Target t=Target.selected(a);
        assertTrue(t.readyToStart(a));
        shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
        assertFalse(t.readyToStart(a));
    }

    @Test public void successfulAndroidApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        tap("Start monitoring");
        noStart();
        shadowOf(cdm()).addAssociation(addr);
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        assertEquals(addr,Target.savedAddress(a));
        assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
    }
}
