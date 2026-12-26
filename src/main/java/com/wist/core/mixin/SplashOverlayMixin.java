package com.wist.core.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public class SplashOverlayMixin {
    @Shadow @Final private ResourceReload reload;
    @Shadow @Final private boolean reloading;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void wist$skipMojangReloadScreen(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.reloading) {
            if (this.reload.isComplete()) {
                MinecraftClient.getInstance().setOverlay(null);
            } else {
                int w = context.getScaledWindowWidth();
                int progress = (int) (this.reload.getProgress() * 140);
                context.fill(w - 156, 10, w - 10, 32, 0xCC0D091A);
                context.drawBorder(w - 156, 10, 146, 22, 0xAA9333EA);
                context.fill(w - 153, 27, w - 153 + progress, 29, 0xFFD8B4FE);
                context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, "WIST RP...", w - 150, 15, 0xFFFFFF);
            }
            ci.cancel();
        }
    }
}
