package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.BlockOutlineModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class BlockOutlineMixin {
    @Inject(method = "renderHitOutline", at = @At("HEAD"), cancellable = true)
    private void visualaid$customOutline(PoseStack poseStack, VertexConsumer builder, double camX, double camY, double camZ, BlockOutlineRenderState state, int color, float width, CallbackInfo ci) {
        BlockOutlineModule module = ModuleRegistry.getModule("block_outline", BlockOutlineModule.class);
        if (module == null || !module.isEnabled()) return;

        ci.cancel();

        BlockPos pos = state.pos();
        VoxelShape shape = state.shape();

        ShapeRenderer.renderShape(
                poseStack, builder, shape,
                pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ,
                module.outlineColor, module.outlineWidth
        );
    }

    @Inject(method = "renderBlockOutline", at = @At("TAIL"))
    private void visualaid$fillFaces(MultiBufferSource.BufferSource bufferSource, PoseStack poseStack, boolean onlyTranslucentBlocks, net.minecraft.client.renderer.state.LevelRenderState levelRenderState, CallbackInfo ci) {
        BlockOutlineModule module = ModuleRegistry.getModule("block_outline", BlockOutlineModule.class);
        if (module == null || !module.isEnabled() || !module.fillFaces) return;

        BlockOutlineRenderState state = levelRenderState.blockOutlineRenderState;
        if (state == null) return;
        if (state.isTranslucent() != onlyTranslucentBlocks) return;

        BlockPos pos = state.pos();
        VoxelShape shape = state.shape();
        net.minecraft.world.phys.Vec3 camPos = levelRenderState.cameraRenderState.pos;
        double offX = pos.getX() - camPos.x();
        double offY = pos.getY() - camPos.y();
        double offZ = pos.getZ() - camPos.z();

        VertexConsumer fill = bufferSource.getBuffer(RenderTypes.debugFilledBox());
        PoseStack.Pose pose = poseStack.last();
        int fillColor = module.fillColor;

        shape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
            float fx1 = (float)(x1 + offX), fy1 = (float)(y1 + offY), fz1 = (float)(z1 + offZ);
            float fx2 = (float)(x2 + offX), fy2 = (float)(y2 + offY), fz2 = (float)(z2 + offZ);

            fill.addVertex(pose, fx1, fy1, fz1).setColor(fillColor);
            fill.addVertex(pose, fx1, fy2, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy1, fz1).setColor(fillColor);

            fill.addVertex(pose, fx1, fy1, fz2).setColor(fillColor);
            fill.addVertex(pose, fx2, fy1, fz2).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz2).setColor(fillColor);
            fill.addVertex(pose, fx1, fy2, fz2).setColor(fillColor);

            fill.addVertex(pose, fx1, fy1, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy1, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy1, fz2).setColor(fillColor);
            fill.addVertex(pose, fx1, fy1, fz2).setColor(fillColor);

            fill.addVertex(pose, fx1, fy2, fz1).setColor(fillColor);
            fill.addVertex(pose, fx1, fy2, fz2).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz2).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz1).setColor(fillColor);

            fill.addVertex(pose, fx1, fy1, fz1).setColor(fillColor);
            fill.addVertex(pose, fx1, fy1, fz2).setColor(fillColor);
            fill.addVertex(pose, fx1, fy2, fz2).setColor(fillColor);
            fill.addVertex(pose, fx1, fy2, fz1).setColor(fillColor);

            fill.addVertex(pose, fx2, fy1, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz1).setColor(fillColor);
            fill.addVertex(pose, fx2, fy2, fz2).setColor(fillColor);
            fill.addVertex(pose, fx2, fy1, fz2).setColor(fillColor);
        });

        bufferSource.endLastBatch();
    }
}
