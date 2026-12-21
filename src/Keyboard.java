package local.shadow.goreconnect;

/** Framework-independent picker and identity checks. No key events are used. */
final class Keyboard {
    enum Kind { KEYBOARD, UNKNOWN, OTHER }
    enum Route { BLE, CLASSIC, UNRESOLVED }
    enum Input { MATCH, UNVERIFIED, MISSING }

    static boolean eligible(Kind kind, String name, boolean linked, boolean matchedInput) {
        // A marketing name containing "keyboard" alone is not evidence of a keyboard.
        return kind == Kind.KEYBOARD || (kind == Kind.UNKNOWN
                && (Policy.matches(name) || (linked && matchedInput)));
    }

    static boolean sameName(String selected, String other) {
        return selected != null && other != null && !selected.trim().isEmpty()
                && (selected.trim().equalsIgnoreCase(other.trim())
                    || (Policy.matches(selected) && Policy.matches(other)));
    }

    static Route route(boolean supportsLE, boolean supportsClassic, boolean le, boolean classic) {
        if (supportsLE && !supportsClassic) return Route.BLE;
        if (supportsClassic && !supportsLE) return Route.CLASSIC;
        if (le == classic) return Route.UNRESOLVED;
        return le ? Route.BLE : Route.CLASSIC;
    }

    static boolean authorized(String selected, String bonded, String approved) {
        return selected != null && !selected.isEmpty() && selected.equalsIgnoreCase(bonded)
                && selected.equalsIgnoreCase(approved);
    }

    /** A descriptor is a hint, never a Bluetooth address or a unique device ID. */
    static final class Inputs {
        private final String selectedName;
        private int matches;
        private int total;
        private String descriptor;

        Inputs(String selectedName) { this.selectedName = selectedName; }

        void add(String name, String id) {
            total++;
            if (sameName(selectedName, name)) {
                matches++;
                descriptor = id;
            }
        }

        String binding(boolean conflictingPeer) {
            return !conflictingPeer && matches == 1 && descriptor != null && !descriptor.isEmpty()
                    ? descriptor : null;
        }

        Input result(String saved, boolean conflictingPeer) {
            if (conflictingPeer) return Input.UNVERIFIED;
            if (total == 0) return Input.MISSING;
            if (saved == null) return Input.UNVERIFIED;
            if (matches == 0) return Input.MISSING;
            return saved.equals(binding(false)) ? Input.MATCH : Input.UNVERIFIED;
        }
    }
}
