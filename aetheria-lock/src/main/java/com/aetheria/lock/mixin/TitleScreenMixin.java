package com.aetheria.lock.mixin;

import com.aetheria.lock.ui.AetheriaMenu;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the vanilla title rendering (panorama, logo, splash, version text) with the Aetheria scene. */
@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("HEAD"), cancellable = true)
    private void aetheria$render(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (AetheriaMenu.render((TitleScreen) (Object) this, context, mouseX, mouseY, delta)) ci.cancel();
    }
}
