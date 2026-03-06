package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.BrightnessModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightTexture.class)
public class BrightnessMixin {
    @Redirect(
            method = "updateLightTexture",
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 1)
    )
    private float visualaid$boostGamma(Double gamma) {
        float value = gamma.floatValue();
        BrightnessModule module = ModuleRegistry.getModule("brightness", BrightnessModule.class);
        if (module == null || !module.isEnabled()) return value;
        if (module.fullBright) return 15.0f;
        if (module.worldBrightness <= 0) return value;
        return Math.max(value, module.worldBrightness);
    }
}
