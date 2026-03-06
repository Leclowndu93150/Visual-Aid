package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.FovModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class FovMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visualaid$modifyFov(Camera camera, float partialTicks, boolean applyEffects, CallbackInfoReturnable<Float> cir) {
        FovModule module = ModuleRegistry.getModule("fov", FovModule.class);
        if (module == null || !module.isEnabled()) return;
        cir.setReturnValue((float) module.fovOverride);
    }
}
