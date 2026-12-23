package com.aetheria.lock;

import com.aetheria.lock.mixin.ScreenInvoker;
import com.aetheria.lock.ui.AetheriaMenu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TextContent;
import net.minecraft.text.TranslatableTextContent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

public class AetheriaLockClient implements ClientModInitializer {
    /** True while the hidden Singleplayer / Multiplayer buttons are shown (CTRL+ALT+SHIFT+P toggles it). */
    public static volatile boolean unlocked = false;

    private static boolean chordWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(AetheriaLockClient::pollShortcut);

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof TitleScreen title) {
                AetheriaMenu.rebuild(title);
            } else if (screen instanceof GameMenuScreen pause && !unlocked) {
                rebuildPause(pause);
            }
        });
    }

    private static void pollShortcut(MinecraftClient client) {
        long window = GLFW.glfwGetCurrentContext();
        if (window == 0L) return;
        boolean chord = down(window, GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL)
                && down(window, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT)
                && down(window, GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT)
                && down(window, GLFW.GLFW_KEY_P, GLFW.GLFW_KEY_P);
        boolean pressed = chord && !chordWasDown; // act once per press, not once per tick
        chordWasDown = chord;
        if (!pressed) return;

        Screen screen = client.currentScreen;
        if (!(screen instanceof TitleScreen) && !(screen instanceof ConnectScreen)) return;
        unlocked = !unlocked;
        if (screen instanceof TitleScreen) client.setScreen(new TitleScreen());
    }

    private static boolean down(long window, int left, int right) {
        return GLFW.glfwGetKey(window, left) == GLFW.GLFW_PRESS || GLFW.glfwGetKey(window, right) == GLFW.GLFW_PRESS;
    }

    public static String key(ClickableWidget widget) {
        TextContent content = widget.getMessage().getContent();
        return content instanceof TranslatableTextContent translatable ? translatable.getKey() : "";
    }

    private static void rebuildPause(GameMenuScreen pause) {
        ScreenInvoker screen = (ScreenInvoker) pause;
        for (ClickableWidget widget : new ArrayList<>(Screens.getButtons(pause))) {
            String key = key(widget);
            if (!key.equals("menu.returnToMenu") && !key.equals("menu.disconnect")) continue;
            int x = widget.getX(), y = widget.getY(), w = widget.getWidth(), h = widget.getHeight();
            screen.aetheria$remove(widget);
            screen.aetheria$add(ButtonWidget.builder(Text.literal("Exit Game"),
                    button -> MinecraftClient.getInstance().scheduleStop()).dimensions(x, y, w, h).build());
        }
    }
}
