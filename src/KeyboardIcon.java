package local.shadow.goreconnect;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/** Decorative cue. The heading always names the current state in text. */
final class KeyboardIcon extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean ready;

    KeyboardIcon(Context context) {
        super(context);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(2.5f);
    }

    void setReady(boolean value) {
        if (ready != value) {
            ready = value;
            invalidate();
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.save();
        canvas.scale(getWidth() / 98f, getHeight() / 78f);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(ready ? 0xff0d302e : 0xff15233b);
        canvas.drawRoundRect(5, 14, 89, 62, 10, 10, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(ready ? 0xff68ffda : 0xffa2c7ff);
        canvas.drawRoundRect(5, 14, 89, 62, 10, 10, paint);
        for (int y = 28; y <= 38; y += 10) {
            for (int x = 17; x < 80; x += 11) canvas.drawLine(x, y, x + 4, y, paint);
        }
        canvas.drawLine(32, 49, 62, 49, paint);
        if (ready) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff070b12);
            canvas.drawCircle(81, 56, 16, paint);
            paint.setColor(0xff68ffda);
            canvas.drawCircle(81, 56, 13, paint);
            paint.setColor(0xff062222);
            canvas.drawLine(75, 56, 79, 60, paint);
            canvas.drawLine(79, 60, 87, 52, paint);
        }
        canvas.restore();
    }
}
