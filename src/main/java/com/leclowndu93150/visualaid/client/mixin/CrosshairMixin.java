package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.CrosshairModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void visualaid$customCrosshair(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        CrosshairModule module = ModuleRegistry.getModule("crosshair", CrosshairModule.class);
        if (module == null || !module.isEnabled()) return;

        ci.cancel();

        int centerX = graphics.guiWidth() / 2;
        int centerY = graphics.guiHeight() / 2;
        module.renderCrosshair(graphics, centerX, centerY);
    }
}
