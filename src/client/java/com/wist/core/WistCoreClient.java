package com.wist.core;

import com.mojang.blaze3d.platform.InputConstants;
import com.wist.core.config.WistConfig;
import com.wist.core.gui.WistClickGuiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class WistCoreClient implements ClientModInitializer {
    public static WistConfig CONFIG;
    private static KeyMapping openGuiKey;

    @Override
    public void onInitializeClient() {
        CONFIG = WistConfig.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.wist.open_gui",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "category.wist.core"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new WistClickGuiScreen());
                }
            }

            if (client.player != null && CONFIG != null) {
                if (CONFIG.fullBright) {
                    client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
                }
            }
        });
    }
}
