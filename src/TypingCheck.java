package local.shadow.goreconnect;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.widget.TextView;

/** A focused, local exercise. Only the length of the matched prefix is kept. */
final class TypingCheck extends TextView {
    private static final String WORD = "hello";
    private int progress;
    Runnable onSuccess;
    private final Runnable clear = this::reset;

    TypingCheck(Context context) {
        super(context);
        setVisibility(GONE);
        setFocusableInTouchMode(true);
        setSaveEnabled(false);
        setGravity(Gravity.CENTER);
        setTextSize(19);
        setTextColor(0xff84ffde);
        setMinWidth(dp(280));
        setMaxWidth(dp(430));
        setMinHeight(dp(106));
        setPadding(dp(16), dp(14), dp(16), dp(14));
        setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        setOnFocusChangeListener((v, focused) -> reset());
        setOnClickListener(v -> { requestFocus(); reset(); });
        reset();
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    void showTest(boolean visible) {
        if (visible == (getVisibility() == VISIBLE)) return;
        setVisibility(visible ? VISIBLE : GONE);
        if (visible) requestFocus();
        reset();
    }

    void reset() {
        removeCallbacks(clear);
        progress = 0;
        GradientDrawable box = new GradientDrawable();
        box.setColor(0xff10232c);
        box.setCornerRadius(dp(18));
        box.setStroke(dp(2), isFocused() ? 0xff68ffda : 0xff467478);
        setBackground(box);
        display(isFocused() ? "Type “hello” here" : "Tap here to test typing");
    }

    private void display(String prompt) {
        String prefix = WORD.substring(0, progress);
        setText(prompt + "\n" + prefix + "＿".repeat(WORD.length() - progress));
    }

    static boolean selectedKeyboard(Context context, KeyEvent event) {
        if (!event.isFromSource(InputDevice.SOURCE_KEYBOARD)) return false;
        InputDevice input = context.getSystemService(android.hardware.input.InputManager.class)
                .getInputDevice(event.getDeviceId());
        String expected = context.getSharedPreferences("keyboard", 0).getString("descriptor", "");
        return input != null && input.isExternal() && !input.isVirtual() && input.isEnabled()
                && !expected.isEmpty() && expected.equals(input.getDescriptor());
    }

    @Override public boolean onKeyDown(int code, KeyEvent event) {
        if (!isFocused() || !isShown() || !Monitor.running
                || Monitor.connection != Monitor.Connection.READY
                || event.isCtrlPressed() || event.isAltPressed() || event.isMetaPressed()
                || (code != KeyEvent.KEYCODE_DEL && !event.isPrintingKey())) {
            return super.onKeyDown(code, event);
        }
        if (event.getRepeatCount() != 0) return true;
        if (!selectedKeyboard(getContext(), event)) {
            reset();
            display("Use the selected keyboard");
            return true;
        }
        removeCallbacks(clear);
        if (progress == WORD.length()) progress = 0;
        if (code == KeyEvent.KEYCODE_DEL) {
            progress = Math.max(0, progress - 1);
        } else {
            int letter = Character.toLowerCase(event.getUnicodeChar());
            if (letter != WORD.charAt(progress)) {
                progress = letter == WORD.charAt(0) ? 1 : 0;
                display("Try “hello” again");
                postDelayed(clear, 12000);
                return true;
            }
            progress++;
        }
        boolean done = progress == WORD.length();
        display(done ? "✓ Typing works!" : "Type “hello” here");
        postDelayed(clear, done ? 7000 : 12000);
        if (done && onSuccess != null) onSuccess.run();
        return true;
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(clear);
        super.onDetachedFromWindow();
    }
}
