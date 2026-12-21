package local.shadow.goreconnect;

import java.util.Locale;

/** Only time and keyboard availability affect recovery. No input events are read. */
final class Policy {
    static boolean matches(String name) {
        if (name == null) return false;
        String normalized = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        return normalized.equals("jlabgokeys") || normalized.equals("jlabgokeyboard")
            || normalized.equals("gokeys");
    }

    static boolean usable(boolean linked, boolean enabled, boolean namedInput) {
        return linked && enabled && namedInput;
    }

    private static final long NO_REQUEST = Long.MAX_VALUE;
    private long next = NO_REQUEST;
    private long allowedAfter;
    private boolean missingInput;

    // Only a live link with a missing keyboard profile can trigger a request.
    // Repeated callbacks for that same state must not restart the timer.
    void observe(long now, boolean linked, boolean registered) {
        if (!linked || registered) {
            missingInput = false;
            next = NO_REQUEST;
        } else if (!missingInput) {
            missingInput = true;
            // Allow Android to finish registration. Ignore rapid link flapping.
            if (now >= allowedAfter) next = now + 750;
        }
    }

    long delay(long now) {
        // This watchdog only checks state. It never creates a request by itself.
        return next == NO_REQUEST ? 120000 : Math.max(1, next - now);
    }

    boolean due(long now) {
        return next != NO_REQUEST && now >= next;
    }

    // An explicit request while offline is not an attempt on the next live link.
    // Keep any existing cooldown from a previous live link.
    void requested(long now, boolean linked) {
        if (!linked) return;
        next = NO_REQUEST;
        allowedAfter = now + 60000;
    }
}
