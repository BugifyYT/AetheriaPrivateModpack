package com.aetheria.lock.mixin;

import com.aetheria.lock.AetheriaLockClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keeps singleplayer and Realms closed unless the shortcut is active. Multiplayer is always open. */
@Mixin(MinecraftClient.class)
public class MinecraftMixin {
    @ModifyVariable(method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V", at = @At("HEAD"), argsOnly = true)
    private Screen aetheria$redirect(Screen screen) {
        if (AetheriaLockClient.unlocked) return screen;
        if (screen instanceof SelectWorldScreen || screen instanceof CreateWorldScreen || screen instanceof RealmsMainScreen) {
            return new TitleScreen();
        }
        return screen;
    }
}
