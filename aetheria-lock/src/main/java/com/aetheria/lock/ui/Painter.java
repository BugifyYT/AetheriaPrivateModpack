package com.aetheria.lock.ui;

import com.aetheria.lock.ui.Canvas.Art;
import com.aetheria.lock.ui.Canvas.Font;

/** All of the Aetheria look. Plain Java, so the same code drives the game and the offline preview. */
public final class Painter {
    public static final int CREAM = 0xF7EFE4;
    public static final int GOLD = 0xFFDA8C;
    public static final int INK = 0x251C3D;
    public static final int MUTED = 0xC9CBE0;
    public static final int NIGHT = 0x101A36;

    /** Waterfalls in background-texture pixels: left, right, top, bottom. */
    private static final int[][] FALLS = {
            {1312, 1344, 505, 745}, {1354, 1386, 505, 765}, {1498, 1526, 590, 830}, {1761, 1788, 525, 645}};

    private Painter() {
    }

    public enum Style { PRIMARY, GLASS, NAV, CREDIT }

    public static int argb(int rgb, float alpha) {
        int a = Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f);
        return a << 24 | (rgb & 0xFFFFFF);
    }

    public static int mix(int from, int to, float amount) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = from >> shift & 0xFF, b = to >> shift & 0xFF;
            result |= Math.round(a + (b - a) * amount) << shift;
        }
        return result;
    }

    /** Cubic ease-out progress of an entrance that starts {@code delay} ms after the menu appears. */
    public static float ease(long age, int delay) {
        float t = Math.max(0f, Math.min(1f, (age - delay) / 600f));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    public static void scene(Canvas c, int width, int height, long time) {
        c.fill(0, 0, width, height, argb(NIGHT, 1));
        float s = Math.max((float) width / Art.BACKGROUND.width, (float) height / Art.BACKGROUND.height);
        int w = (int) Math.ceil(Art.BACKGROUND.width * s), h = (int) Math.ceil(Art.BACKGROUND.height * s);
        int x = Math.round((width - w) * 0.44f), y = Math.round((height - h) * 0.5f);
        c.image(Art.BACKGROUND, x, y, w, h, 0xFFFFFFFF);
        sunGlow(c, x + Math.round(1123 * s), y + Math.round(436 * s), s, time);
        waterfalls(c, x, y, s, time);
        fireflies(c, width, height, time);
    }

    private static void sunGlow(Canvas c, int cx, int cy, float s, long time) {
        float pulse = 0.5f + 0.5f * (float) Math.sin(time / 1400.0);
        for (int ring = 1; ring <= 5; ring++) {
            int r = Math.round((38 + ring * 9 + pulse * 6) * s);
            c.fill(cx - r, cy - r, cx + r, cy + r, argb(0xFFF2C4, 0.012f + 0.010f * pulse));
        }
    }

    private static void waterfalls(Canvas c, int x, int y, float s, long time) {
        for (int f = 0; f < FALLS.length; f++) {
            int[] fall = FALLS[f];
            int length = fall[3] - fall[2];
            for (int i = 0; i < 9; i++) {
                float seed = hash(f * 31 + i);
                float travel = frac(time / (1700f + 700f * hash(i * 7 + f)) + seed);
                int bx = fall[0] + Math.round(hash(i * 13 + f * 5) * (fall[1] - fall[0] - 3));
                int by = fall[2] + Math.round(travel * travel * (length - 26));
                float alpha = 0.55f * (float) Math.sin(travel * Math.PI);
                c.fill(x + Math.round(bx * s), y + Math.round(by * s), x + Math.round((bx + 3) * s),
                        y + Math.round((by + 12 + 14 * travel) * s), argb(0xF4F8FF, alpha));
            }
        }
    }

    private static void fireflies(Canvas c, int width, int height, long time) {
        for (int i = 0; i < 46; i++) {
            float life = frac(time / (9000f + 9000f * hash(i)) + hash(i + 101));
            float px = hash(i + 7) * width + (float) Math.sin(time / 1900.0 + i) * 22;
            float py = height * (1.02f - 0.15f * hash(i + 53)) - life * height * 0.42f;
            float twinkle = 0.65f + 0.35f * (float) Math.sin(time / 320.0 + i * 1.7);
            float alpha = twinkle * (float) Math.sin(life * Math.PI);
            int size = 3 + Math.round(hash(i + 211) * 5);
            int x = Math.round(px), y = Math.round(py);
            c.fill(x - size, y - size, x + size * 2, y + size * 2, argb(GOLD, alpha * 0.14f));
            c.fill(x, y, x + size, y + size, argb(0xFFE7A3, alpha));
        }
    }

    public static void navigation(Canvas c, int width, long age) {
        float in = ease(age, 0);
        for (int i = 0; i < 14; i++) {
            c.fill(0, i * 6, width, (i + 1) * 6, argb(NIGHT, 0.55f * (1f - i / 14f)));
        }
        c.image(Art.MARK, 25, 14, 22, 20, argb(0xFFFFFF, in));
        int homeWidth = c.textWidth("Home", Font.BUTTON);
        c.text("Home", Font.BUTTON, 68, Font.BUTTON.baseline(24), argb(0xFFFFFF, in));
        sparkle(c, 68 + homeWidth / 2, 41, argb(GOLD, in));
    }

    /** The little four-point star under every navigation tab. */
    private static void sparkle(Canvas c, int cx, int cy, int argb) {
        c.fill(cx - 1, cy - 4, cx + 1, cy + 4, argb);
        c.fill(cx - 4, cy - 1, cx + 4, cy + 1, argb);
        c.fill(cx - 2, cy - 2, cx + 2, cy + 2, argb);
    }

    public static void hero(Canvas c, Layout layout, String info, long age) {
        float title = ease(age, 100), line = ease(age, 220);
        int top = layout.height() - 332 + Math.round((1 - title) * 24);
        c.image(Art.WORDMARK, 56, top, Art.WORDMARK.width, Art.WORDMARK.height, argb(0xFFFFFF, title));
        int y = Font.BODY.baseline(layout.height() - 144) + Math.round((1 - line) * 14);
        if (line > 0.03f) c.text(info, Font.BODY, 56, y, argb(0xE6E3F0, line));
    }

    public static void button(Canvas c, Style style, String label, int x, int y, int w, int h,
                              float hover, boolean focused, boolean active, float alpha) {
        if (alpha <= 0.03f) return;
        float lit = active ? Math.max(hover, focused ? 1f : 0f) : 0f;
        if (style == Style.NAV || style == Style.CREDIT) {
            Font font = style == Style.NAV ? Font.BUTTON : Font.SMALL;
            int color = mix(MUTED, 0xFFFFFF, lit);
            int tx = x + (w - c.textWidth(label, font)) / 2;
            c.text(label, font, tx, font.baseline(y + h / 2), argb(color, alpha));
            if (style == Style.NAV) {
                sparkle(c, tx + c.textWidth(label, font) / 2, y + h - 1, argb(GOLD, alpha));
            }
            if (lit > 0.03f) c.fill(tx, y + h - 5, tx + c.textWidth(label, font), y + h - 4, argb(GOLD, lit * alpha));
            return;
        }
        int top = y - Math.round(lit * 3);
        if (style == Style.PRIMARY) {
            if (active) {
                for (int ring = 3; ring >= 1; ring--) {
                    int g = ring * 4;
                    rounded(c, x - g, top - g, w + g * 2, h + g * 2, 10 + g, argb(GOLD, (0.05f + 0.07f * lit) * alpha));
                }
            }
            int fill = active ? mix(GOLD, 0xFFE9B8, lit) : 0x4A4A66;
            rounded(c, x, top, w, h, 10, argb(fill, alpha));
        } else {
            rounded(c, x, top, w, h, 10, argb(mix(0xB9C4F0, GOLD, lit), (0.35f + 0.35f * lit) * alpha));
            rounded(c, x + 1, top + 1, w - 2, h - 2, 9, argb(mix(0x17213F, 0x2B3560, lit), 0.88f * alpha));
        }
        int color = style == Style.PRIMARY ? (active ? INK : 0xB5B3C8) : (active ? CREAM : 0x8E8FA8);
        c.text(label, Font.BUTTON, x + (w - c.textWidth(label, Font.BUTTON)) / 2,
                Font.BUTTON.baseline(top + h / 2), argb(color, alpha));
    }

    private static void rounded(Canvas c, int x, int y, int w, int h, int radius, int argb) {
        for (int row = 0; row < radius; row++) {
            double dy = radius - row - 0.5;
            int inset = (int) Math.round(radius - Math.sqrt(radius * (double) radius - dy * dy));
            c.fill(x + inset, y + row, x + w - inset, y + row + 1, argb);
            c.fill(x + inset, y + h - row - 1, x + w - inset, y + h - row, argb);
        }
        c.fill(x, y + radius, x + w, y + h - radius, argb);
    }

    private static float frac(float value) {
        return value - (float) Math.floor(value);
    }

    private static float hash(int n) {
        return frac((float) Math.sin(n * 127.1 + 311.7) * 43758.547f);
    }
}
