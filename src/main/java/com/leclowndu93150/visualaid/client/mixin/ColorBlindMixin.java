package com.leclowndu93150.visualaid.client.mixin;

import com.leclowndu93150.visualaid.module.ColorBlindModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class ColorBlindMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"))
    private void visualaid$applyColorBlindWorld(CallbackInfo ci) {
        ColorBlindModule module = ModuleRegistry.getModule("color_blind", ColorBlindModule.class);
        if (module == null || !module.isEnabled() || module.mode == ColorBlindModule.ColorBlindMode.NONE) return;
        if (!module.applyToWorld) return;
        if (this.minecraft.level == null) return;
        applyWorldShader(module);
    }

    private void applyWorldShader(ColorBlindModule module) {
        if (!this.minecraft.isGameLoadFinished()) return;
        Identifier shaderId = Identifier.fromNamespaceAndPath("visualaid", module.mode.name().toLowerCase());
        PostChain postChain = this.minecraft.getShaderManager().getPostChain(shaderId, LevelTargetBundle.MAIN_TARGETS);
        if (postChain != null) {
            postChain.process(this.minecraft.getMainRenderTarget(), this.resourcePool);
        }
    }
}
