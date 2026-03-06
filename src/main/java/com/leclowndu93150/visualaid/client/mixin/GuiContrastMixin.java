package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.ColorBlindModule;
import com.leclowndu93150.visualaid.module.GuiContrastModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiRenderer.class)
public class GuiContrastMixin {
    @Unique private static final Identifier BLUR_POST_CHAIN_ID = Identifier.withDefaultNamespace("blur");

    @Unique private TextureTarget visualaid$guiTarget;
    @Unique private boolean visualaid$guiEffectsActiveThisFrame;
    @Unique private Identifier visualaid$contrastShaderId;
    @Unique private Identifier visualaid$colorBlindShaderId;

    @Inject(method = "render", at = @At("HEAD"))
    private void visualaid$setupGuiTarget(GpuBufferSlice fogBuffer, CallbackInfo ci) {
        this.visualaid$guiEffectsActiveThisFrame = false;
        this.visualaid$contrastShaderId = null;
        this.visualaid$colorBlindShaderId = null;

        Minecraft minecraft = Minecraft.getInstance();
        if (!minecraft.isGameLoadFinished()) {
            return;
        }

        if (minecraft.screen == null && minecraft.getOverlay() == null) {
            return;
        }

        GuiContrastModule guiContrastModule = ModuleRegistry.getModule("gui_contrast", GuiContrastModule.class);
        if (guiContrastModule != null && guiContrastModule.isEnabled() && guiContrastModule.mode != GuiContrastModule.ContrastMode.NONE) {
            String shaderId = guiContrastModule.getShaderId();
            if (shaderId != null) {
                this.visualaid$contrastShaderId = Identifier.fromNamespaceAndPath("visualaid", shaderId);
            }
        }

        ColorBlindModule colorBlindModule = ModuleRegistry.getModule("color_blind", ColorBlindModule.class);
        if (colorBlindModule != null
            && colorBlindModule.isEnabled()
            && colorBlindModule.mode != ColorBlindModule.ColorBlindMode.NONE
            && colorBlindModule.applyToMenus) {
            this.visualaid$colorBlindShaderId = Identifier.fromNamespaceAndPath("visualaid", colorBlindModule.mode.name().toLowerCase());
        }

        if (this.visualaid$contrastShaderId == null && this.visualaid$colorBlindShaderId == null) {
            return;
        }

        this.visualaid$guiEffectsActiveThisFrame = true;

        RenderTarget mainRenderTarget = minecraft.getMainRenderTarget();
        if (this.visualaid$guiTarget == null) {
            this.visualaid$guiTarget = new TextureTarget("visualaid_gui_contrast", mainRenderTarget.width, mainRenderTarget.height, true);
        } else if (this.visualaid$guiTarget.width != mainRenderTarget.width || this.visualaid$guiTarget.height != mainRenderTarget.height) {
            this.visualaid$guiTarget.resize(mainRenderTarget.width, mainRenderTarget.height);
        }

        CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
        GpuTexture colorTexture = this.visualaid$guiTarget.getColorTexture();
        GpuTexture depthTexture = this.visualaid$guiTarget.getDepthTexture();
        if (colorTexture != null && depthTexture != null) {
            commandEncoder.clearColorAndDepthTextures(colorTexture, 0, depthTexture, 1.0);
        }
    }

    @ModifyArg(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/GuiRenderer;executeDrawRange(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/buffers/GpuBuffer;Lcom/mojang/blaze3d/vertex/VertexFormat$IndexType;II)V"
        ),
        index = 1
    )
    private RenderTarget visualaid$redirectGuiDrawTarget(RenderTarget mainTarget) {
        if (this.visualaid$guiEffectsActiveThisFrame && this.visualaid$guiTarget != null) {
            return this.visualaid$guiTarget;
        }

        return mainTarget;
    }

    @Redirect(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/CommandEncoder;clearDepthTexture(Lcom/mojang/blaze3d/textures/GpuTexture;D)V"
        )
    )
    private void visualaid$redirectDepthClear(CommandEncoder instance, GpuTexture originalDepthTexture, double clearDepth) {
        if (this.visualaid$guiEffectsActiveThisFrame && this.visualaid$guiTarget != null && this.visualaid$guiTarget.getDepthTexture() != null) {
            instance.clearDepthTexture(this.visualaid$guiTarget.getDepthTexture(), clearDepth);
            return;
        }

        instance.clearDepthTexture(originalDepthTexture, clearDepth);
    }

    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;processBlurEffect()V"))
    private void visualaid$redirectBlur(GameRenderer gameRenderer) {
        if (this.visualaid$guiEffectsActiveThisFrame && this.visualaid$guiTarget != null) {
            PostChain postChain = Minecraft.getInstance().getShaderManager().getPostChain(BLUR_POST_CHAIN_ID, LevelTargetBundle.MAIN_TARGETS);
            if (postChain != null) {
                CrossFrameResourcePool resourcePool = ((GameRendererAccessor)gameRenderer).visualaid$getResourcePool();
                postChain.process(this.visualaid$guiTarget, resourcePool);
            }
            return;
        }

        gameRenderer.processBlurEffect();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void visualaid$applyGuiContrastAndComposite(GpuBufferSlice fogBuffer, CallbackInfo ci) {
        if (!this.visualaid$guiEffectsActiveThisFrame || this.visualaid$guiTarget == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        CrossFrameResourcePool resourcePool = ((GameRendererAccessor)minecraft.gameRenderer).visualaid$getResourcePool();

        if (this.visualaid$colorBlindShaderId != null) {
            PostChain colorBlindChain = minecraft.getShaderManager().getPostChain(this.visualaid$colorBlindShaderId, LevelTargetBundle.MAIN_TARGETS);
            if (colorBlindChain != null) {
                colorBlindChain.process(this.visualaid$guiTarget, resourcePool);
            }
        }

        if (this.visualaid$contrastShaderId != null) {
            PostChain contrastChain = minecraft.getShaderManager().getPostChain(this.visualaid$contrastShaderId, LevelTargetBundle.MAIN_TARGETS);
            if (contrastChain != null) {
                contrastChain.process(this.visualaid$guiTarget, resourcePool);
            }
        }

        RenderTarget mainRenderTarget = minecraft.getMainRenderTarget();
        if (mainRenderTarget.getColorTextureView() != null) {
            this.visualaid$guiTarget.blitAndBlendToTexture(mainRenderTarget.getColorTextureView());
        }
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void visualaid$closeGuiTarget(CallbackInfo ci) {
        if (this.visualaid$guiTarget != null) {
            this.visualaid$guiTarget.destroyBuffers();
            this.visualaid$guiTarget = null;
        }
    }
}
