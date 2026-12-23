package com.aetheria.lock.ui;

import org.joml.Matrix3x2f;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.input.AbstractInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** A button drawn in the Aetheria style; keeps vanilla mouse, keyboard, sound and narration behaviour. */
final class AetheriaButton extends ClickableWidget {
    private final Painter.Style style;
    private final Consumer<AbstractInput> action;
    private final Layout layout;
    private final int designX, designY, designWidth, designHeight, delay;
    private float hover;
    private long lastFrame;

    AetheriaButton(Layout layout, Painter.Style style, Text label, int x, int y, int width, int height,
                   int delay, Consumer<AbstractInput> action) {
        super(layout.toGui(x), layout.toGui(y), layout.toGui(width), layout.toGui(height), label);
        this.layout = layout;
        this.style = style;
        this.action = action;
        this.designX = x;
        this.designY = y;
        this.designWidth = width;
        this.designHeight = height;
        this.delay = delay;
    }

    @Override
    protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float step = lastFrame == 0 ? 0 : Math.min(1f, (now - lastFrame) / 120f);
        lastFrame = now;
        float target = isHovered() ? 1f : 0f;
        hover += Math.max(-step, Math.min(step, target - hover));

        float in = Painter.ease(AetheriaMenu.age(), delay);
        context.getMatrices().pushMatrix();
        ((Matrix3x2f) context.getMatrices()).scale(layout.scale(), layout.scale());
        Painter.button(new GameCanvas(context, AetheriaMenu.pixelsPerUnit()), style, getMessage().getString(),
                designX, designY + Math.round((1 - in) * 14), designWidth, designHeight,
                hover, isFocused(), active, in);
        context.getMatrices().popMatrix();
    }

    @Override
    public void onClick(Click click, boolean doubled) {
        action.accept(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!active || !visible || !input.isEnterOrSpace()) return false;
        playDownSound(MinecraftClient.getInstance().getSoundManager());
        action.accept(input);
        return true;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
