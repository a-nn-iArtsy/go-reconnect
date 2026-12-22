package local.shadow.goreconnect;

import android.os.SystemClock;
import java.util.Locale;

/** Foreground exercise only. A quiet interval cannot prove hardware sleep. */
final class WakeTest {
    enum Stage { OFFER, COUNTING, INTERRUPTED, WAKE, FINISHED, SKIPPED }
    private static final long DURATION = 300_000;
    Stage stage = Stage.OFFER;
    private long end;

    void start() {
        end = SystemClock.elapsedRealtime() + DURATION;
        stage = Stage.COUNTING;
    }

    void advance() {
        if (stage == Stage.COUNTING && SystemClock.elapsedRealtime() >= end) stage = Stage.WAKE;
    }

    boolean interrupt() {
        advance();
        if (stage != Stage.COUNTING) return false;
        stage = Stage.INTERRUPTED;
        return true;
    }

    String clock() {
        long seconds = Math.max(0, end - SystemClock.elapsedRealtime() + 999) / 1000;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    boolean keepAwake() {
        return stage == Stage.COUNTING
                || (stage == Stage.WAKE && SystemClock.elapsedRealtime() < end + 60_000);
    }
}
