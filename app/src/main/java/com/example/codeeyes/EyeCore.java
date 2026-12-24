package com.example.codeeyes;

/** Математика глаза: для каждой клетки решает, какой символ и какого цвета. */
public class EyeCore {
    public static final String[] NAMES = {"Радуга", "Неон", "Матрица", "Огонь", "Полосы"};
    private static final String CODE =
            "if(x>0){eye.follow(touch);}const iris=0xFF;for(i=0;i<n;i++)look();return pupil;";

    public static final int COLS = 64;

    public int style;
    public float lookX, lookY;   // куда смотрит глаз, -1..1
    public float open = 1f;      // 1 открыт, 0 закрыт
    public float time;           // секунды

    public final char[] chars = new char[COLS];
    public final int[] colors = new int[COLS];

    /** row: от 0 до rows-1. Высота клетки равна 1.6 ширины. */
    public void fillRow(int row, int rows) {
        float halfW = COLS / 2f;
        float halfH = halfW * 0.56f;             // в ширинах клетки
        float y = (row - (rows - 1) / 2f) * 1.6f;
        for (int col = 0; col < COLS; col++) {
            chars[col] = ' ';
            colors[col] = 0;
            float x = col - (COLS - 1) / 2f;
            float nx = x / (halfW - 1);
            if (Math.abs(nx) >= 1) continue;
            float lid = halfH * (float) Math.pow(1 - nx * nx, 0.8) * Math.max(open, 0.06f);
            if (Math.abs(y) > lid + 0.8f) continue;

            float cx = lookX * halfW * 0.34f, cy = lookY * halfH * 0.32f;
            float d = (float) Math.hypot(x - cx, y - cy) / (halfH * 0.78f); // 1 = край радужки
            char c = CODE.charAt(Math.floorMod(col + row * 17 + (int) (time * 3), CODE.length()));
            float hue = hueFor(d);
            int color;

            if (Math.abs(y) > lid - 1.1f) {                       // веки
                color = hsv(hue, sat(), 0.95f);
                c = '=';
            } else if (Math.hypot(x - cx + halfH * 0.22f, y - cy + halfH * 0.22f) < 1.7f) {
                color = 0xFFFFFFFF;                               // блик
                c = '@';
            } else if (d < 0.42f) {                               // зрачок
                continue;
            } else if (d < 1f) {                                  // радужка
                color = hsv(hue, sat(), 1f - (d - 0.42f) * 0.6f);
            } else {                                              // белок
                float v = 0.55f - Math.abs(nx) * 0.3f;
                color = hsv(hue, 0.08f, v);
            }
            if (style == 4 && row % 2 == 1) continue;
            if (style == 2) c = ((col * 31 + row * 7 + (int) (time * 8)) % 5 < 2) ? '1' : '0';
            chars[col] = c;
            colors[col] = color;
        }
    }

    private float sat() { return style == 4 ? 0.55f : 0.9f; }

    private float hueFor(float d) {
        switch (style) {
            case 1: return 290 + 25 * (float) Math.sin(time);
            case 2: return 125;
            case 3: return 5 + 45 * Math.max(0, 1.3f - d) + 6 * (float) Math.sin(time * 4 + d * 9);
            case 4: return 210 + d * 40;
            default: return time * 40 + d * 30;
        }
    }

    static int hsv(float h, float s, float v) {
        h = ((h % 360) + 360) % 360 / 60f;
        v = Math.max(0, Math.min(1, v));
        float c = v * s, x = c * (1 - Math.abs(h % 2 - 1)), m = v - c;
        float r = 0, g = 0, b = 0;
        if (h < 1) { r = c; g = x; }
        else if (h < 2) { r = x; g = c; }
        else if (h < 3) { g = c; b = x; }
        else if (h < 4) { g = x; b = c; }
        else if (h < 5) { r = x; b = c; }
        else { r = c; b = x; }
        return 0xFF000000 | (int) ((r + m) * 255) << 16 | (int) ((g + m) * 255) << 8 | (int) ((b + m) * 255);
    }
}
