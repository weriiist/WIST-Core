package com.wist.core.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wist.core.WistCoreClient;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void wist$noHurtCam(PoseStack matrices, float tickDelta, CallbackInfo ci) {
        if (WistCoreClient.CONFIG != null && WistCoreClient.CONFIG.noHurtCam) {
            ci.cancel();
        }
    }
}
