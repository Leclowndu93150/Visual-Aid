package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.EntityGlowModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityGlowColorMixin<T extends Entity, S extends EntityRenderState> {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V",
            at = @At("TAIL"))
    private void visualaid$customGlowColor(T entity, S state, float partialTick, CallbackInfo ci) {
        if (state.outlineColor == 0) return;
        EntityGlowModule module = ModuleRegistry.getModule("entity_glow", EntityGlowModule.class);
        if (module == null || !module.isEnabled()) return;
        state.outlineColor = ARGB.opaque(module.glowColor);
    }
}
