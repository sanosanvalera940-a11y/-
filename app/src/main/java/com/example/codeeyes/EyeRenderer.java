package com.example.codeeyes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.SystemClock;

/** Рисует глаз и плавно поворачивает зрачок к пальцу. */
public class EyeRenderer {
    public final EyeCore core = new EyeCore();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final long start = SystemClock.uptimeMillis();
    private float targetX, targetY;
    private long lastTouch;
    private float width = 1, height = 1;

    public EyeRenderer() {
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
    }

    public void touch(float x, float y) {
        float reach = width * 0.45f;
        targetX = (x - width / 2) / reach;
        targetY = (y - height / 2) / reach;
        float len = (float) Math.hypot(targetX, targetY);
        if (len > 1) { targetX /= len; targetY /= len; }
        lastTouch = SystemClock.uptimeMillis();
    }

    public void draw(Canvas canvas, int w, int h) {
        width = w;
        height = h;
        long now = SystemClock.uptimeMillis();
        core.time = (now - start) / 1000f;

        if (now - lastTouch > 4000) {   // без пальца глаз осматривается сам
            targetX = 0.6f * (float) Math.sin(core.time * 0.7);
            targetY = 0.4f * (float) Math.sin(core.time * 1.1);
        }
        core.lookX += (targetX - core.lookX) * 0.2f;
        core.lookY += (targetY - core.lookY) * 0.2f;

        float blink = core.time % 4.5f;  // моргание
        core.open = blink < 0.22f ? Math.abs(blink - 0.11f) / 0.11f : 1f;

        canvas.drawColor(0xFF000000);
        float size = 100;
        paint.setTextSize(size);
        float charW100 = paint.measureText("0");
        float cellW = Math.min(w, h) * 0.98f / EyeCore.COLS;
        paint.setTextSize(size * cellW / charW100);
        float cellH = cellW * 1.6f;
        int rows = (int) (EyeCore.COLS * 0.56f / 1.6f) + 3;
        float left = (w - cellW * EyeCore.COLS) / 2;
        float top = (h - cellH * rows) / 2 + cellH * 0.8f;

        for (int row = 0; row < rows; row++) {
            core.fillRow(row, rows);
            int from = 0;               // одинаковые цвета рисуем одним куском
            for (int col = 1; col <= EyeCore.COLS; col++) {
                if (col < EyeCore.COLS && core.colors[col] == core.colors[from]) continue;
                if (core.colors[from] != 0) {
                    paint.setColor(core.colors[from]);
                    canvas.drawText(core.chars, from, col - from,
                            left + from * cellW, top + row * cellH, paint);
                }
                from = col;
            }
        }
    }
}
