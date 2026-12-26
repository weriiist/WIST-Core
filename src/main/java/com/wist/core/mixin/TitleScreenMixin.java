package com.wist.core.mixin;

import com.wist.core.WistCoreClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void wist$replaceTitleScreen(CallbackInfo ci) {
        MinecraftClient.getInstance().setScreen(new WistCoreClient.WistTitleScreen());
        ci.cancel();
    }
}
