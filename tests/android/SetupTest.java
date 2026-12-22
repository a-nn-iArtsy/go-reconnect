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
public class SetupTest {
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
 void dialogShot(String name) throws Exception {
  View view=dialog().getWindow().getDecorView();
  view.measure(View.MeasureSpec.makeMeasureSpec(660,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1400,View.MeasureSpec.AT_MOST));
  int height=view.getMeasuredHeight();
  view.layout(0,0,660,height);
  Bitmap b=Bitmap.createBitmap(700,height+40,Bitmap.Config.ARGB_8888);
  Canvas canvas = new Canvas(b);
  canvas.drawColor(0xff070b12);canvas.translate(20,20);view.draw(canvas);
  try(java.io.FileOutputStream out=new java.io.FileOutputStream("build/checks/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,out);}
 }
 void shot(String name) throws Exception {
  View v = a.findViewById(android.R.id.content);
  v.measure(View.MeasureSpec.makeMeasureSpec(720,1073741824), View.MeasureSpec.makeMeasureSpec(1600,1073741824));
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
 AlertDialog dialog(){
  AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();
  assertNotNull(d); assertTrue(d.isShowing()); return d;
 }
 void approve() {
  dialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
  shadowOf(Looper.getMainLooper()).idle();
 }
 void confirm(String name){
  assertTrue(shadowOf(dialog()).getMessage().toString().contains(name));
  assertEquals("Use keyboard",dialog().getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
 }
 void noStart() {
  assertEquals("",Target.savedAddress(a));
  assertNull(shadowOf(app).getNextStartedService());
 }
 @Test public void permissionRecovery() throws Exception {
  launch();
  assertEquals(bt,shadowOf(a).getLastRequestedPermission().requestedPermissions[0]);
  a.onRequestPermissionsResult(1,new String[]{bt},new int[]{-1});
  see("Allow Nearby devices");
  tap("Open App info");assertEquals("android.settings.APPLICATION_DETAILS_SETTINGS",shadowOf(a).getNextStartedActivity().getAction());
  a.onPause();configure(true);a.onResume();
  confirm("JLab GO Keys");noStart();
 }
 @Test public void offline() throws Exception {
  configure(false);
  shadowOf(adapter).setBondedDevices(java.util.Collections.emptySet());launch();
  see("No keyboard found");shot("candidate-missing");noStart();
  tap("Bluetooth settings");assertEquals("android.settings.BLUETOOTH_SETTINGS",shadowOf(a).getNextStartedActivity().getAction());
  a.onPause();shadowOf(adapter).setBondedDevices(java.util.Collections.singleton(first));
  shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,true);a.onResume();
  confirm("JLab GO Keys");noStart();
  dialog().getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
  shadowOf(Looper.getMainLooper()).idle();noStart();
 }
 @Test public void pairedAndOffline() throws Exception {
  configure(false);launch();
  assertEquals("Connect",dialog().getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
  dialogShot("candidate-offline");
  assertEquals(0,shadowOf(first).getConnectCount());
  approve();
  assertEquals(0,shadowOf(first).getConnectCount());noStart();
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  shadowOf(cdm).addAssociation(addr);
  a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm.getMyAssociations().get(0)));
  assertEquals(1,shadowOf(first).getConnectCount());noStart();
  shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,true);
  shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(1));
  assertEquals(addr,Target.savedAddress(a));
  assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
  assertEquals(1,shadowOf(first).getConnectCount());
 }
 @Test public void pairedTimeout() {
  configure(false);launch();
  shadowOf(a.getSystemService(android.companion.CompanionDeviceManager.class)).addAssociation(addr);
  approve();assertEquals(1,shadowOf(first).getConnectCount());
  shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(14));
  assertEquals(1,shadowOf(first).getConnectCount());noStart();see("No response");
 }
 @Test public void wrongOfflineApproval() {
  configure(false);launch();approve();
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  shadowOf(cdm).addAssociation("02:00:00:00:88:99");
  a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm.getMyAssociations().get(0)));
  noStart();assertEquals(0,shadowOf(first).getConnectCount());
 }
 @Test public void lostConnection() {
  configure(true);launch();confirm("JLab GO Keys");
  shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
  approve();see("no longer available");noStart();
 }
 @Test public void multiple() throws Exception {
  configure(true);
  BluetoothDevice second=keyboard("02:00:00:00:33:44","GO Keys",true);
  BluetoothDevice other=keyboard("02:00:00:00:55:66","Headphones",true);
  shadowOf(adapter).setBondedDevices(new java.util.LinkedHashSet<>(java.util.Arrays.asList(first,second,other)));
  launch();AlertDialog list=dialog();ListView rows=list.getListView();
  assertEquals(2,rows.getCount());dialogShot("candidate-many");
  int i=rows.getItemAtPosition(0).toString().contains("33:44")?0:1;
  shadowOf(list).clickOnItem(i);
  shadowOf(Looper.getMainLooper()).idle();
  confirm("33:44");noStart();
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  shadowOf(cdm).addAssociation(second.getAddress());
  approve();assertEquals(second.getAddress(),Target.savedAddress(a));
  assertEquals(Monitor.START,shadowOf(app).getNextStartedService().getAction());
  assertTrue(Target.connected(first));assertTrue(Target.connected(other));
 }
 @Test public void wrongApproval() {
  configure(true);launch();approve();
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  shadowOf(cdm).addAssociation("02:00:00:00:88:99");
  a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm.getMyAssociations().get(0)));
  see("could not be verified");noStart();
 }
 @Test public void canceledApproval() {
  configure(true);launch();approve();
  a.onActivityResult(3,Activity.RESULT_CANCELED,null);see("Setup canceled");noStart();
 }
 @Test public void firstPermissionAndLateDisconnect() {
  configure(true); shadowOf(app).denyPermissions(bt); launch();
  shadowOf(app).grantPermissions(bt);
  a.onRequestPermissionsResult(1,new String[]{bt},new int[]{0});
  confirm("JLab GO Keys"); approve(); noStart();
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  shadowOf(cdm).addAssociation(addr);
  shadowOf(first).setConnected(BluetoothDevice.TRANSPORT_LE,false);
  a.onActivityResult(3,Activity.RESULT_OK,new Intent().putExtra(android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm.getMyAssociations().get(0)));
  see("could not be verified");noStart();
 }
 @Test public void nonKeyboardOnly() {
  configure(false);
  BluetoothDevice other=keyboard("02:00:00:00:55:66","Headphones",true);
  shadowOf(adapter).setBondedDevices(java.util.Collections.singleton(other));
  launch();see("No keyboard found");noStart();
 }
 @Test public void picker() throws Exception {
  configure(true);launch();confirm("JLab GO Keys");noStart();dialogShot("candidate-one");
  android.companion.CompanionDeviceManager cdm=a.getSystemService(android.companion.CompanionDeviceManager.class);
  approve();
  see("Approve your keyboard");
  assertNotNull(shadowOf(cdm).getLastAssociationRequest());
  noStart();
  shadowOf(cdm).addAssociation(addr);
  Intent approved=new Intent().putExtra(android.companion.CompanionDeviceManager.EXTRA_ASSOCIATION,cdm.getMyAssociations().get(0));
  a.onActivityResult(3, Activity.RESULT_OK, approved);
  assertEquals(addr,Target.savedAddress(a));
  Intent start=shadowOf(app).getNextStartedService();
  assertEquals(Monitor.START,start.getAction());
  Monitor service=Robolectric.buildService(Monitor.class).create().get();
  service.onStartCommand(start,0,1);
  assertTrue(Monitor.message,Monitor.running);
  a.onPause();a.onResume();
  see("Monitoring is on");see("JLab GO Keys");
  tap("Reconnect now");assertEquals(Monitor.RETRY,shadowOf(app).getNextStartedService().getAction());
  tap("Stop monitoring");assertNotNull(shadowOf(app).getNextStoppedService());
  service.onDestroy();assertFalse(Monitor.running);
 }
}
