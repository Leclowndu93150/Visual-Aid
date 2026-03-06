package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.BrightnessModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityBrightnessMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void visualaid$boostEntityBrightness(T entity, S state, float partialTick, CallbackInfo ci) {
        BrightnessModule module = ModuleRegistry.getModule("brightness", BrightnessModule.class);
        if (module == null || !module.isEnabled() || module.entityBrightness <= 0) return;

        int blockLight = state.lightCoords & 0xFFFF;
        int skyLight = (state.lightCoords >> 16) & 0xFFFF;

        int maxLight = (int)(module.entityBrightness * 240);
        blockLight = Math.max(blockLight, maxLight);
        skyLight = Math.max(skyLight, maxLight);

        state.lightCoords = blockLight | (skyLight << 16);
    }
}
