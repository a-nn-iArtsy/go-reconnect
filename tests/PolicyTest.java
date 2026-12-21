package local.shadow.goreconnect;

public final class PolicyTest {
    public static void main(String[] args) {
        assert Policy.matches("JLab GO Keys");
        assert Policy.matches("JLab GO Keyboard");
        assert !Policy.matches("JLab GO Mouse");
        assert !Policy.matches("JLab GO Keys Consumer Control");
        assert !Policy.matches(null);
        assert Policy.usable(true, true, true);
        assert !Policy.usable(false, true, true) : "Another GO Keys masks a dropped link";
        assert !Policy.usable(true, false, true) : "Disabled keyboard reported ready";
        assert !Policy.usable(true, true, false);
        Policy policy = new Policy();
        assert !policy.due(0) : "No active connection on cold start";
        policy.observe(100, true, true);
        for (long t = 200; t < 3600000; t += 100) {
            policy.observe(t, false, false);
            assert !policy.due(t) : "No requests while asleep";
        }
        long wake = 3600000;
        policy.observe(wake, true, false);
        policy.observe(wake + 400, true, false);
        assert !policy.due(wake + 749);
        assert policy.due(wake + 750) : "Repeated callbacks must not postpone recovery";
        policy.requested(wake + 750, true);
        for (long t = 751; t <= 3600000; t += 100) {
            policy.observe(wake + t, true, false);
            assert !policy.due(wake + t) : "Request must not repeat while registration stalls";
        }
        long t = 8000000;
        policy.observe(t, false, false);
        policy.observe(t + 100, true, false);
        policy.observe(t + 400, true, true);
        assert !policy.due(t + 2000) : "Native registration cancels recovery";
        policy.observe(t + 2100, true, false);
        policy.observe(t + 2300, false, false);
        assert !policy.due(t + 4000) : "Drop during grace cancels pending request";
        policy.observe(t + 5000, true, false);
        assert policy.due(t + 6000) : "Next real wake gets a new chance";
        policy.requested(t + 6000, true);
        policy.observe(t + 7000, false, false);
        policy.observe(t + 8000, true, false);
        assert !policy.due(t + 9000) : "A bouncing link must stay quiet";
        policy.observe(t + 90000, true, false);
        assert !policy.due(t + 90000) : "Cooldown expiry must not trigger a request";
        policy.observe(t + 100000, false, false);
        policy.requested(t + 100001, false);
        assert !policy.due(t + 200000) : "Manual reconnect is one shot";
        policy.observe(t + 200001, false, false);
        policy.requested(t + 200002, false);
        policy.observe(t + 200100, true, false);
        assert !policy.due(t + 200849);
        assert policy.due(t + 200850) : "Offline retry blocked the next real wake";
        policy.requested(t + 200850, true);
        policy.observe(t + 201000, false, false);
        policy.requested(t + 201001, false);
        policy.observe(t + 202000, true, false);
        assert !policy.due(t + 203000) : "Offline retry erased the live-link cooldown";
        System.out.println("GO identification, idle, wake, cancellation, flapping and manual retry passed");
    }
}
