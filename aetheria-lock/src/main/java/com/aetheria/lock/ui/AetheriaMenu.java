package com.aetheria.lock.ui;

import org.joml.Matrix3x2f;

import com.aetheria.lock.AetheriaLockClient;
import com.aetheria.lock.mixin.PressableInvoker;
import com.aetheria.lock.mixin.ScreenInvoker;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.input.AbstractInput;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Rebuilds the vanilla title screen as the Aetheria launcher's home screen. */
public final class AetheriaMenu {
    private static final String MINECRAFT_VERSION = "1.21.11";
    private static final String SERVER_ADDRESS = "aetheria.gleeze.com";

    private static TitleScreen current;
    private static Layout layout;
    private static String info = "";
    private static Supplier<SkinTextures> skin;
    private static long openedAt;
    private static boolean multiplayerBlocked;

    private AetheriaMenu() {
    }

    static long age() {
        return System.currentTimeMillis() - openedAt;
    }

    static float pixelsPerUnit() {
        return (float) (layout.scale() * MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    public static void rebuild(TitleScreen title) {
        MinecraftClient client = MinecraftClient.getInstance();
        ScreenInvoker screen = (ScreenInvoker) title;
        current = title;
        layout = Layout.of(title.width, title.height, client.getWindow().getScaleFactor());
        info = LauncherInfo.line(client.runDirectory, MINECRAFT_VERSION);
        skin = client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false);
        if (openedAt == 0) openedAt = System.currentTimeMillis(); // entrance plays once per launch

        Map<String, ClickableWidget> vanilla = new HashMap<>();
        List<ClickableWidget> others = new ArrayList<>();
        for (ClickableWidget widget : new ArrayList<>(Screens.getButtons(title))) {
            String key = AetheriaLockClient.key(widget);
            switch (key) {
                case "menu.singleplayer", "menu.multiplayer", "menu.online", "menu.quit", "menu.options",
                        "options.language", "options.accessibility", "title.credits" -> {
                    vanilla.put(key, widget);
                    screen.aetheria$remove(widget);
                }
                default -> others.add(widget); // added by another mod: keep it
            }
        }

        // Bottom row: Play (direct Aetheria connection), [Singleplayer, Multiplayer], Exit Game
        int x = 56;
        int y = layout.buttonTop();
        ClickableWidget multiplayer = vanilla.get("menu.multiplayer");
        multiplayerBlocked = multiplayer != null && !multiplayer.active;
        AetheriaButton play = new AetheriaButton(layout, Painter.Style.PRIMARY, Text.literal("Play"), x, y, 164, 58, 300,
                input -> connectToAetheria(client, title));
        play.active = !multiplayerBlocked;
        screen.aetheria$add(play);
        x += 180;

        if (AetheriaLockClient.unlocked) {
            for (String key : new String[]{"menu.singleplayer", "menu.multiplayer"}) {
                ClickableWidget original = vanilla.get(key);
                if (original == null) continue;
                AetheriaButton button = new AetheriaButton(layout, Painter.Style.GLASS, original.getMessage(),
                        x, y, 172, 58, 340, input -> press(original, input));
                button.active = original.active;
                screen.aetheria$add(button);
                x += 184;
            }
        }

        ClickableWidget quit = vanilla.get("menu.quit");
        if (quit != null) {
            screen.aetheria$add(new AetheriaButton(layout, Painter.Style.GLASS, Text.literal("Exit Game"),
                    x, y, 148, 58, 380, input -> client.scheduleStop()));
        }

        // Top navigation uses the same bold Hanken font as the updated Home tab.
        GameCanvas measure = new GameCanvas(null, pixelsPerUnit());
        int navX = 68 + measure.textWidth("Home", Canvas.Font.BUTTON) + 29;
        for (String key : new String[]{"menu.options", "options.language", "options.accessibility"}) {
            ClickableWidget original = vanilla.get(key);
            if (original == null) continue;
            Text label = key.equals("menu.options") ? Text.literal("Settings") : original.getMessage();
            int width = measure.textWidth(label.getString(), Canvas.Font.BUTTON);
            screen.aetheria$add(new AetheriaButton(layout, Painter.Style.NAV, label, navX - 8, 8, width + 16, 34, 0,
                    input -> press(original, input)));
            navX += width + 29;
        }

        ClickableWidget credits = vanilla.get("title.credits");
        if (credits != null) {
            int width = measure.textWidth(credits.getMessage().getString(), Canvas.Font.SMALL) + 8;
            screen.aetheria$add(new AetheriaButton(layout, Painter.Style.CREDIT, credits.getMessage(),
                    layout.width() - width - 12, layout.height() - 30, width, 22, 400,
                    input -> press(credits, input)));
        }

        // Buttons from other mods are stacked down the right edge, clear of the new layout.
        int otherY = layout.toGui(70);
        for (ClickableWidget widget : others) {
            widget.setX(title.width - widget.getWidth() - 6);
            widget.setY(otherY);
            otherY += widget.getHeight() + 4;
        }
    }

    /** Runs the vanilla button's own action, so every vanilla check and screen still applies. */
    private static void press(ClickableWidget original, AbstractInput input) {
        if (original instanceof PressableWidget) ((PressableInvoker) original).aetheria$press(input);
    }

    /** Connects directly to the configured Aetheria server when Play is pressed. */
    private static void connectToAetheria(MinecraftClient client, TitleScreen title) {
        ServerInfo server = new ServerInfo("Aetheria", SERVER_ADDRESS, ServerInfo.ServerType.OTHER);
        ConnectScreen.connect(title, client, ServerAddress.parse(SERVER_ADDRESS), server, false, null);
    }

    public static boolean render(TitleScreen title, DrawContext context, int mouseX, int mouseY, float delta) {
        if (title != current || layout == null) return false;
        long time = System.currentTimeMillis();
        long age = age();

        context.getMatrices().pushMatrix();
        ((Matrix3x2f) context.getMatrices()).scale(layout.scale(), layout.scale());
        GameCanvas canvas = new GameCanvas(context, pixelsPerUnit());
        Painter.scene(canvas, layout.width(), layout.height(), time);
        Painter.navigation(canvas, layout.width(), age);
        Painter.hero(canvas, layout, info, age);
        account(context, canvas, age);
        if (multiplayerBlocked) {
            canvas.text("Multiplayer is unavailable for this account.", Canvas.Font.SMALL, 56,
                    layout.buttonTop() + 80, Painter.argb(Painter.GOLD, 1));
        }
        context.getMatrices().popMatrix();

        for (ClickableWidget widget : Screens.getButtons(title)) {
            widget.render(context, mouseX, mouseY, delta);
        }
        return true;
    }

    private static void account(DrawContext context, GameCanvas canvas, long age) {
        float in = Painter.ease(age, 0);
        if (in <= 0.03f) return;
        String name = MinecraftClient.getInstance().getSession().getUsername();
        int textX = layout.width() - 28 - canvas.textWidth(name, Canvas.Font.BODY);
        canvas.text(name, Canvas.Font.BODY, textX, Canvas.Font.BODY.baseline(24), Painter.argb(0xFFFFFF, in));
        if (skin != null) PlayerSkinDrawer.draw(context, skin.get(), textX - 32, 13, 22);
    }
}
