package com.aetheria.lock.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** {@link Canvas} on top of Minecraft's GUI renderer. The caller has already scaled the matrices. */
final class GameCanvas implements Canvas {
    private static final float[] OVERSAMPLE = {0.75f, 1f, 1.25f, 1.5f, 2f};

    private final DrawContext context;
    private final int fontVariant;

    GameCanvas(DrawContext context, float pixelsPerUnit) {
        this.context = context;
        int best = 0;
        for (int i = 1; i < OVERSAMPLE.length; i++) {
            if (Math.abs(OVERSAMPLE[i] - pixelsPerUnit) < Math.abs(OVERSAMPLE[best] - pixelsPerUnit)) best = i;
        }
        this.fontVariant = best;
    }

    @Override
    public void fill(int x0, int y0, int x1, int y1, int argb) {
        context.fill(x0, y0, x1, y1, argb);
    }

    @Override
    public void image(Art art, int x, int y, int width, int height, int argb) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED,
                Identifier.of("aetherialock", "textures/" + art.file + ".png"),
                x, y, 0f, 0f, width, height, art.width, art.height, art.width, art.height, argb);
    }

    @Override
    public void text(String text, Font font, int x, int baseline, int argb) {
        // Minecraft puts the baseline 7 units below the y it is given.
        context.drawText(MinecraftClient.getInstance().textRenderer, styled(text, font), x, baseline - 7, argb, false);
    }

    @Override
    public int textWidth(String text, Font font) {
        return MinecraftClient.getInstance().textRenderer.getWidth(styled(text, font));
    }

    private Text styled(String text, Font font) {
        Identifier id = Identifier.of("aetherialock", font.file + "_" + fontVariant);
        return Text.literal(text).setStyle(net.minecraft.text.Style.EMPTY.withFont(new StyleSpriteSource.Font(id)));
    }
}
