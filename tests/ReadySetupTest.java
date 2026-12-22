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
        // Load the same packaged artwork Android sees. Build the APK before these tests.
        org.robolectric.util.ReflectionHelpers.callInstanceMethod(app.getAssets(), "addAssetPath",
                org.robolectric.util.ReflectionHelpers.ClassParameter.from(String.class,
                    new java.io.File("build/GO-Reconnect.apk").getAbsolutePath()));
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
        assertNull(find(a.findViewById(android.R.id.content),"Use JLab GO Keys"));
        noStart();
    }
    private android.companion.CompanionDeviceManager cdm() {
        return a.getSystemService(android.companion.CompanionDeviceManager.class);
    }

    @Test public void needsPermission() throws Exception {
        launch(); see("Set up auto-reconnect"); noButton();
        tap("Set up auto-reconnect");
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
        see("Use JLab GO Keys");see("JLab GO Keys");noStart();shot("ready");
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
        launch(); tap("Use JLab GO Keys");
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
        tap("Use JLab GO Keys");
        assertEquals(addr,Target.savedAddress(a));
        assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
    }

    @Test public void wrongApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); tap("Use JLab GO Keys");
        shadowOf(cdm()).addAssociation("02:00:00:00:11:33");
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        noStart();
    }

    @Test public void canceledApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch(); tap("Use JLab GO Keys");
        a.onActivityResult(3,Activity.RESULT_CANCELED,null);noStart();see("Use JLab GO Keys");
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
        tap("Use Desk Keys");
        assertEquals(second.getAddress(),Target.savedAddress(a));
    }

    @Test public void linkedButInputRemoved() {
        configure(true);
        addInput(7,"GO Keys");
        launch();see("Use JLab GO Keys");
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        tick();noButton();
    }

    @Test public void staleStartTapRechecksInput() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        shadowOf(cdm()).addAssociation(addr);
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        tap("Use JLab GO Keys");noButton();
    }

    @Test public void inputLostDuringApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        tap("Use JLab GO Keys");
        shadowOf(cdm()).addAssociation(addr);
        shadowOf(app.getSystemService(android.hardware.input.InputManager.class)).removeInputDevice(7);
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        noButton();
    }

    @Test public void inputAppearsWhileVisible() {
        configure(true);
        launch();noButton();
        addInput(7,"GO Keys");tick();see("Use JLab GO Keys");noStart();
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
        launch();see("Use JLab GO Keys");
        shadowOf(app).denyPermissions(bt);tick();see("Set up auto-reconnect");noButton();
    }

    @Test public void serviceChecksBeforeStarting() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        shadowOf(cdm()).addAssociation(addr);
        tap("Use JLab GO Keys");
        Target t=Target.selected(a);
        assertTrue(t.readyToStart(a));
        shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
        assertFalse(t.readyToStart(a));
    }

    private void activeScreen() {
        configure(true);
        addInput(7,"GO Keys");
        app.getSharedPreferences("keyboard", 0).edit().putString("descriptor","keyboard-7").apply();
        Monitor.running=true;
        Monitor.connection=Monitor.Connection.READY;
        Monitor.message="JLab GO Keys\nConnected";
        launch();
    }
    @After public void finishTest() {
        Monitor.running=false;
        Monitor.connection=Monitor.Connection.CHECKING;
        Monitor.message="Auto-reconnect is off";
    }
    private void type(String letters, int id) {
        for(char c : letters.toCharArray()) {
            int code = KeyEvent.KEYCODE_A + c - 'a';
            long t=SystemClock.uptimeMillis();
            KeyEvent k = new KeyEvent(t,t,KeyEvent.ACTION_DOWN,code,0,0,id,0,0,InputDevice.SOURCE_KEYBOARD);
            assertTrue(a.dispatchKeyEvent(k));
            a.dispatchKeyEvent(KeyEvent.changeAction(k,KeyEvent.ACTION_UP));
        }
    }
    private void hidden(String label) {
        assertNull(label,find(a.findViewById(android.R.id.content),label));
    }
    @Test public void activeTestDoesNotLoseProgressOnRefresh() throws Exception {
        activeScreen();
        see("Auto-reconnect is on");
        hidden("Try reconnecting"); hidden("Turn off auto-reconnect"); hidden("Bluetooth settings");
        hidden("Allow notifications");
        see("Type “hello” here");shot("typing");
        type("he",7);tick();see("he＿");
        type("llo",7);see("Typing works!");shot("success");
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(8));
        hidden("Typing works!");
        assertNull(shadowOf(app).getNextStartedService());
    }
    @Test public void wrongKeyboardAndTypingMistakesCannotPass() {
        activeScreen();
        addInput(8,"Second keyboard");
        type("hello",8);see("Use the selected keyboard");hidden("Typing works!");
        type("hxllo",7);hidden("Typing works!");see("Try “hello” again");
        type("he",7);a.onPause();a.onResume();type("llo",7);hidden("Typing works!");
        type("hello",7);see("Typing works!");
        Monitor.connection=Monitor.Connection.WAITING;tick();hidden("Typing works!");
        Monitor.connection=Monitor.Connection.READY;tick();see("Type “hello” here");hidden("Typing works!");
    }
    @Test public void optionalActionsHaveHelpAndOneShotRetry() throws Exception {
        activeScreen();
        tap("Help & options");
        see("Ask Android to connect once");see("Your keyboard stays paired");
        see("Allow notifications");see("Bluetooth settings");hidden("Type “hello” here");shot("options");
        tap("Try reconnecting");
        assertEquals(Monitor.RETRY,shadowOf(app).getNextStartedService().getAction());
        assertNull(shadowOf(app).getNextStartedService());
        see("Type “hello” here");
        tap("Help & options");tap("Close options");see("Type “hello” here");
        Monitor.connection=Monitor.Connection.OFF;tick();see("Bluetooth settings");hidden("Try reconnecting");
        Monitor.connection=Monitor.Connection.WAITING;tick();see("Try reconnecting");hidden("Bluetooth settings");
    }

    @Test public void firstSetupContinuesForOneKeyboardOnly() {
        configure(true);addInput(7,"GO Keys");
        shadowOf(app).denyPermissions(bt);
        launch();shadowOf(cdm()).addAssociation(addr);
        tap("Set up auto-reconnect");
        shadowOf(app).grantPermissions(bt);
        a.onRequestPermissionsResult(1,new String[]{bt},new int[]{0});
        assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
        assertNull(shadowOf(app).getNextStartedService());
    }
    @Test public void appHasPackagedBrandAnimation() {
        launch();
        android.graphics.drawable.AnimatedImageDrawable brand =
                org.robolectric.util.ReflectionHelpers.getField(a, "animation");
        assertNotNull("Packaged animation", brand);
        assertEquals(0,brand.getRepeatCount());
    }
    @Test public void firstSetupWithMultipleDevicesDoesNotSelectOne() {
        configure(true);addInput(7,"GO Keys");addInput(9,"Desk Keys");
        BluetoothDevice second=keyboard("02:00:00:00:33:44","Desk Keys",true);
        shadowOf(adapter).setBondedDevices(java.util.Set.of(first,second));
        shadowOf(app).denyPermissions(bt);
        launch();tap("Set up auto-reconnect");
        shadowOf(app).grantPermissions(bt);
        a.onRequestPermissionsResult(1,new String[]{bt},new int[]{0});
        see("Which keyboard?");noStart();
    }
    @Test public void skipAndProjectLinks() throws Exception {
        activeScreen();tap("No thanks");
        see("Setup complete!");see("Auto-reconnect is on");shot("finish");
        hidden("Start 5-minute test");
        tap("Official GitHub repository");
        assertEquals("https://github.com/a-nn-iArtsy/go-reconnect",shadowOf(a).getNextStartedActivity().getDataString());
        tap("Send feedback on GitHub");
        assertEquals("https://github.com/a-nn-iArtsy/go-reconnect/issues/new/choose",shadowOf(a).getNextStartedActivity().getDataString());
        tap("Help & options");tap("Test my keyboard");see("Start 5-minute test");
    }
    @Test public void countFiveMinutesAndCheckTyping() throws Exception {
        activeScreen();tap("Start 5-minute test");see("5:00");shot("timer");
        hidden("Try reconnecting");hidden("Type “hello” here");
        Monitor.connection=Monitor.Connection.WAITING;
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(299));
        see("0:01");hidden("Try reconnecting");hidden("Five minutes are up");
        tick();see("Five minutes are up");hidden("Typing works!");
        Monitor.connection=Monitor.Connection.READY;tick();shot("wake");
        type("hello",7);see("Typing works!");see("Official GitHub repository");
        assertNull(shadowOf(app).getNextStartedService());
    }
    @Test public void interruptOnlySelectedKeyboardAndResetOrFinish() throws Exception {
        activeScreen();addInput(8,"Desk Keys");tap("Start 5-minute test");
        long now = SystemClock.uptimeMillis();
        a.dispatchKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_X,0,0,8,0,0,InputDevice.SOURCE_KEYBOARD));
        tick();see("4:59");
        type("x",7);see("Reset the timer?");shot("reset");
        tap("Yes, reset timer");see("5:00");
        a.onPause();a.onResume();see("Wake test interrupted");
        tap("No, finish setup");see("Setup complete!");hidden("5:00");
        assertTrue(Monitor.running);
    }
    @Test public void stopReleasesCountdownAndBluetoothOffDoesNotPass() {
        activeScreen();tap("Start 5-minute test");
        assertTrue(see("5:00").getKeepScreenOn());
        Monitor.connection=Monitor.Connection.OFF;tick();
        see("Wake test interrupted");hidden("Five minutes are up");
        tap("No, finish setup");see("Bluetooth settings");
        Monitor.running=false;tick();hidden("Reset the timer?");hidden("Setup complete!");
    }

    @Test public void successfulAndroidApproval() {
        configure(true);
        addInput(7,"GO Keys");
        launch();
        tap("Use JLab GO Keys");
        noStart();
        shadowOf(cdm()).addAssociation(addr);
        a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(
                android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm().getMyAssociations().get(0)));
        assertEquals(addr,Target.savedAddress(a));
        assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
    }
}
