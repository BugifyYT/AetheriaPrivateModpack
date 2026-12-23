package com.aetheria.lock.ui;

/**
 * Maps the launcher's 1919x1032 home screen onto any window. Positions are anchored to the
 * window edges, and everything is scaled uniformly with a floor so small windows stay readable.
 */
public record Layout(float scale, int width, int height) {
    public static final float MIN_PIXELS_PER_UNIT = 0.65f;

    /** @param pixelsPerUnit framebuffer pixels per design unit */
    public static float pixelsPerUnit(int framebufferWidth, int framebufferHeight) {
        return Math.max(MIN_PIXELS_PER_UNIT, Math.min(framebufferWidth / 1919f, framebufferHeight / 1032f));
    }

    public static Layout of(int guiWidth, int guiHeight, double guiScale) {
        float ppu = pixelsPerUnit((int) Math.round(guiWidth * guiScale), (int) Math.round(guiHeight * guiScale));
        float scale = (float) (ppu / guiScale); // GUI units per design unit
        return new Layout(scale, Math.round(guiWidth / scale), Math.round(guiHeight / scale));
    }

    public int toGui(int design) {
        return Math.round(design * scale);
    }

    public int buttonTop() {
        return height - 110;
    }
}
