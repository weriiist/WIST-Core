package com.wist.core.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
    @Shadow @Final private ReloadInstance reload;
    @Shadow @Final private boolean fadeIn;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void wist$skipMojangReloadScreen(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (this.fadeIn) {
            if (this.reload.isDone()) {
                Minecraft.getInstance().setOverlay(null);
            } else {
                int w = graphics.guiWidth();
                int progress = (int) (this.reload.getActualProgress() * 140);
                graphics.fill(w - 156, 10, w - 10, 32, 0xCC0D091A);
                graphics.renderOutline(w - 156, 10, 146, 22, 0xAA9333EA);
                graphics.fill(w - 153, 27, w - 153 + progress, 29, 0xFFD8B4FE);
                graphics.drawString(Minecraft.getInstance().font, "WIST RP...", w - 150, 15, 0xFFFFFF);
            }
            ci.cancel();
        }
    }
}
