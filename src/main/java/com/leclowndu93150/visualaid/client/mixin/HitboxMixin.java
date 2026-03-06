package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.EntityGlowModule;
import com.leclowndu93150.visualaid.module.HitboxModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugRenderer.class)
public class HitboxMixin {
    @Inject(method = "emitGizmos", at = @At("TAIL"))
    private void visualaid$renderHitboxes(Frustum frustum, double camX, double camY, double camZ, float partialTicks, CallbackInfo ci) {
        HitboxModule module = ModuleRegistry.getModule("hitbox", HitboxModule.class);
        if (module == null || !module.isEnabled()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;

        GizmoStyle style = GizmoStyle.stroke(module.hitboxColor, module.lineWidth);

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.getCameraEntity() && mc.options.getCameraType() == CameraType.FIRST_PERSON) continue;
            if (!frustum.isVisible(entity.getBoundingBox())) continue;
            if (!matchesFilter(entity, module.filter)) continue;
            if (!module.showInvisible && entity.isInvisible()) continue;
            if (mc.player.distanceTo(entity) > module.range) continue;

            Vec3 pos = entity.getPosition(partialTicks);
            Vec3 offset = pos.subtract(entity.position());
            AABB box = entity.getBoundingBox().move(offset);

            Gizmos.cuboid(box, style);

            if (module.showEyeLevel && entity instanceof LivingEntity) {
                GizmoStyle eyeStyle = GizmoStyle.stroke(module.eyeLevelColor, module.eyeLineWidth);
                float eyeHeight = entity.getEyeHeight();
                Gizmos.cuboid(
                        new AABB(box.minX, box.minY + eyeHeight - 0.01, box.minZ, box.maxX, box.minY + eyeHeight + 0.01, box.maxZ),
                        eyeStyle
                );
            }

            if (module.showViewDirection) {
                Vec3 eyePos = pos.add(0, entity.getEyeHeight(), 0);
                Vec3 viewVec = entity.getViewVector(partialTicks);
                Gizmos.arrow(eyePos, eyePos.add(viewVec.scale(2.0)), module.viewDirColor);
            }
        }
    }

    private static boolean matchesFilter(Entity entity, EntityGlowModule.EntityFilter filter) {
        return switch (filter) {
            case ALL -> true;
            case HOSTILE -> entity instanceof Monster;
            case PASSIVE -> entity instanceof Animal;
            case PLAYERS -> entity instanceof Player;
        };
    }
}
