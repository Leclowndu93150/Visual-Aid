package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.EntityGlowModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class EntityGlowMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("RETURN"), cancellable = true)
    private void visualaid$forceGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        EntityGlowModule module = ModuleRegistry.getModule("entity_glow", EntityGlowModule.class);
        if (module == null || !module.isEnabled()) return;

        boolean shouldGlow = switch (module.filter) {
            case ALL -> true;
            case HOSTILE -> entity instanceof Monster;
            case PASSIVE -> entity instanceof Animal;
            case PLAYERS -> entity instanceof Player;
        };

        if (shouldGlow) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                if (mc.player.distanceTo(entity) > module.glowRange) {
                    return;
                }
                if (!module.seeThroughWalls && !mc.player.hasLineOfSight(entity, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, entity.getEyeY())) {
                    return;
                }
            }
            cir.setReturnValue(true);
        }
    }
}
