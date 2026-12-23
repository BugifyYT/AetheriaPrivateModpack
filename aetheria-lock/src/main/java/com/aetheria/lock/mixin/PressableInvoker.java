package com.aetheria.lock.mixin;

import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.input.AbstractInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the redesigned buttons run a vanilla button's own action. */
@Mixin(PressableWidget.class)
public interface PressableInvoker {
    @Invoker("onPress")
    void aetheria$press(AbstractInput input);
}
