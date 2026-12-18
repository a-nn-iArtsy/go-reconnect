package local.shadow.goreconnect;

import static local.shadow.goreconnect.Keyboard.Input.*;
import static local.shadow.goreconnect.Keyboard.Route.*;
import static local.shadow.goreconnect.Keyboard.Kind.*;

public final class KeyboardTest {
    public static void main(String[] args) {
        assert Keyboard.eligible(KEYBOARD, "MX Keys Mini", false, false);
        assert Keyboard.eligible(KEYBOARD, null, false, false);
        assert Keyboard.eligible(UNKNOWN, "GO Keys", false, false);
        assert Keyboard.eligible(UNKNOWN, "K380", true, true);
        assert !Keyboard.eligible(UNKNOWN, "K380", false, true);
        assert !Keyboard.eligible(UNKNOWN, "My Keyboard", true, false);
        assert !Keyboard.eligible(OTHER, "My Keyboard", true, true);
        assert !Keyboard.eligible(OTHER, "JLab GO Keys", true, true);
        assert !Keyboard.sameName("JLab GO Keys", "GO Keyboard");
        assert Keyboard.sameName("JLab GO Keyboard", "GO Keys");
        assert !Keyboard.sameName("GO Keys", "JLab GO Keys Consumer Control");
        assert Keyboard.sameName(" K380 ", "k380");
        assert !Keyboard.sameName("MX Keys", "MX Keys Mini");
        assert !Keyboard.sameName(null, null);
        assert !Keyboard.sameName("", "");
        assert Keyboard.route(true, false, false, false) == BLE;
        assert Keyboard.route(false, true, false, false) == CLASSIC;
        assert Keyboard.route(true, true, false, true) == CLASSIC;
        assert Keyboard.route(true, true, true, false) == BLE;
        assert Keyboard.route(true, true, true, true) == UNRESOLVED;
        assert Keyboard.route(true, true, false, false) == UNRESOLVED;
        assert !Keyboard.authorized(null, null, null);
        assert !Keyboard.authorized("AA", "AA", "BB");
        assert !Keyboard.authorized("AA", "BB", "AA");
        assert Keyboard.authorized("AA", "aa", "AA");

        Keyboard.Inputs input = new Keyboard.Inputs("MX Keys");
        assert input.result("descriptor-one", true) == UNVERIFIED;
        assert input.result("descriptor-one", false) == MISSING;
        input.add("Other", "descriptor-two");
        assert input.result("descriptor-one", false) == MISSING;
        input.add("MX Keys", "descriptor-one");
        assert input.result("descriptor-one", false) == MATCH;
        assert input.result(null, false) == UNVERIFIED;
        assert input.result("descriptor-two", false) == UNVERIFIED;
        assert input.result("descriptor-one", true) == UNVERIFIED;
        assert input.binding(true) == null;
        assert input.binding(false).equals("descriptor-one");
        input.add("MX Keys", "descriptor-one");
        assert input.result("descriptor-one", false) == UNVERIFIED;
        assert input.binding(false) == null;

        Keyboard.Inputs differentName = new Keyboard.Inputs("Keyboard 1");
        differentName.add("Generic HID", "device");
        assert differentName.result(null, false) == UNVERIFIED;
        Keyboard.Inputs jlab = new Keyboard.Inputs("JLab GO Keys");
        jlab.add("GO Keys", "d");
        assert jlab.result("d", false) == MATCH;
        jlab.add("JLab GO Keyboard", "other");
        assert jlab.result("d", false) == UNVERIFIED;
        // Mirror real wake events. A mismatched keyboard must never prove readiness.
        Policy policy = new Policy();
        Keyboard.Inputs unrelated = new Keyboard.Inputs("K380");
        unrelated.add("Unrelated keyboard", "other");
        policy.observe(0, false, unrelated.result("expected", false) != MISSING);
        assert !policy.due(3600000);
        policy.observe(3600000, true, unrelated.result("expected", false) != MISSING);
        assert policy.due(3600750);
        policy.observe(3600750, true, jlab.result("d", false) != MISSING);
        assert !policy.due(3600900) : "Uncertain keyboard identity must not provoke a request";
        Keyboard.Inputs noDescriptor = new Keyboard.Inputs("K380");
        noDescriptor.add("K380", "");
        assert noDescriptor.binding(false) == null;
        assert noDescriptor.result("stale", false) == UNVERIFIED;
        System.out.println("Selection, route, companion identity and ambiguous input checks passed");
    }
}
