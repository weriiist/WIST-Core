package com.wist.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class WistCoreClient implements ClientModInitializer {
    public static final String MOD_ID = "wistcore";

    @Override
    public void onInitializeClient() {
        System.out.println("[WIST Core 26.3] Ultra-Optimized Client Core initialized!");
    }

    public static Path getLauncherDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isEmpty()) {
            return Path.of(appData, "WIST-Launcher");
        }
        return Path.of(System.getProperty("user.home"), "WIST-Launcher");
    }

    public static void renderWistBackground(GuiGraphics ctx, int width, int height) {
        ctx.fillGradient(0, 0, width, height, 0xFF090712, 0xFF150B29);
        ctx.fill(0, 0, width, 2, 0xFF9333EA);
    }

    public static class WistTitleScreen extends Screen {
        public WistTitleScreen() {
            super(Component.literal("WIST Client"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;
            int btnW = 220;
            int btnH = 22;

            this.addRenderableWidget(Button.builder(Component.literal("Singleplayer"), b ->
                    Minecraft.getInstance().setScreen(new SelectWorldScreen(this))
            ).bounds(cx - btnW / 2, cy - 48, btnW, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("Multiplayer"), b ->
                    Minecraft.getInstance().setScreen(new JoinMultiplayerScreen(this))
            ).bounds(cx - btnW / 2, cy - 22, btnW, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("WIST Accounts"), b ->
                    Minecraft.getInstance().setScreen(new WistAccountScreen(this))
            ).bounds(cx - btnW / 2, cy + 4, 108, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("WIST Mods"), b ->
                    Minecraft.getInstance().setScreen(new WistModMenuScreen(this))
            ).bounds(cx + 2, cy + 4, 108, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("WIST Keybinds"), b ->
                    Minecraft.getInstance().setScreen(new WistKeybindScreen(this))
            ).bounds(cx - btnW / 2, cy + 30, 108, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("Options"), b ->
                    Minecraft.getInstance().setScreen(new OptionsScreen(this, Minecraft.getInstance().options))
            ).bounds(cx + 2, cy + 30, 108, btnH).build());

            this.addRenderableWidget(Button.builder(Component.literal("Quit Game"), b ->
                    Minecraft.getInstance().stop()
            ).bounds(cx - btnW / 2, cy + 58, btnW, btnH).build());
        }

        @Override
        public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            int cy = this.height / 2;

            ctx.fill(cx - 125, cy - 95, cx + 125, cy + 90, 0x880D091A);
            ctx.renderOutline(cx - 125, cy - 95, 250, 185, 0x66A855F7);

            ctx.drawCenteredString(this.font, "WIST CLIENT 26.3", cx, cy - 82, 0xE9D5FF);
            String user = Minecraft.getInstance().getUser().getName();
            ctx.drawCenteredString(this.font, "Profile: " + user + " | Instant RP", cx, cy - 68, 0xC084FC);

            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistAccountScreen extends Screen {
        private final Screen parent;
        private EditBox nickField;
        private String status = "";

        public WistAccountScreen(Screen parent) {
            super(Component.literal("WIST Accounts"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            nickField = new EditBox(this.font, cx - 110, 46, 150, 20, Component.literal("Username"));
            nickField.setMaxLength(16);
            this.addWidget(nickField);

            this.addRenderableWidget(Button.builder(Component.literal("Login"), b -> {
                String name = nickField.getValue().trim();
                if (name.length() >= 3) {
                    switchUser(name);
                    status = "Active: " + name;
                }
            }).bounds(cx + 46, 46, 64, 20).build());

            List<String> saved = loadLauncherAccounts();
            int y = 78;
            for (String acc : saved) {
                if (y > this.height - 55) break;
                this.addRenderableWidget(Button.builder(Component.literal("Nick: " + acc), b -> {
                    switchUser(acc);
                    status = "Switched to: " + acc;
                }).bounds(cx - 110, y, 220, 20).build());
                y += 24;
            }

            this.addRenderableWidget(Button.builder(Component.literal("Back"), b ->
                    Minecraft.getInstance().setScreen(parent)
            ).bounds(cx - 60, this.height - 32, 120, 20).build());
        }

        private void switchUser(String username) {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
            User next = new User(username, uuid, "0", Optional.empty(), Optional.empty());
            ((com.wist.core.mixin.MinecraftMixin) Minecraft.getInstance()).wist$setUser(next);
        }

        private List<String> loadLauncherAccounts() {
            List<String> list = new ArrayList<>();
            try {
                Path cfg = getLauncherDir().resolve("config.json");
                if (Files.exists(cfg)) {
                    JsonObject obj = new Gson().fromJson(Files.readString(cfg), JsonObject.class);
                    JsonArray arr = obj.getAsJsonArray("accounts");
                    if (arr != null) {
                        for (JsonElement el : arr) {
                            list.add(el.getAsJsonObject().get("username").getAsString());
                        }
                    }
                }
            } catch (Exception ignored) {}
            return list;
        }

        @Override
        public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            ctx.drawCenteredString(this.font, "WIST ACCOUNT SWITCHER", this.width / 2, 16, 0xE9D5FF);
            ctx.drawCenteredString(this.font, status, this.width / 2, 30, 0x6EE7B7);
            nickField.render(ctx, mouseX, mouseY, delta);
            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistKeybindScreen extends Screen {
        private final Screen parent;
        private EditBox searchField;
        private KeyMapping selectedBinding = null;
        private final List<KeyMapping> filtered = new ArrayList<>();

        public WistKeybindScreen(Screen parent) {
            super(Component.literal("WIST Keybinds"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            searchField = new EditBox(this.font, cx - 120, 36, 240, 20, Component.literal("Search..."));
            searchField.setResponder(s -> rebuildButtons());
            this.addWidget(searchField);
            rebuildButtons();
        }

        private void rebuildButtons() {
            this.clearWidgets();
            this.addWidget(searchField);
            filtered.clear();
            String q = searchField.getValue().toLowerCase(Locale.ROOT).trim();
            for (KeyMapping kb : Minecraft.getInstance().options.keyMappings) {
                String label = Component.translatable(kb.getName()).getString();
                if (q.isEmpty() || label.toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(kb);
                }
            }

            int cx = this.width / 2;
            int y = 64;
            for (int i = 0; i < Math.min(filtered.size(), 8); i++) {
                KeyMapping kb = filtered.get(i);
                String keyName = selectedBinding == kb ? "> Press key <" : kb.getTranslatedKeyMessage().getString();
                this.addRenderableWidget(Button.builder(Component.literal(keyName), b -> {
                    selectedBinding = kb;
                    rebuildButtons();
                }).bounds(cx + 45, y, 95, 20).build());
                y += 23;
            }

            this.addRenderableWidget(Button.builder(Component.literal("Done"), b ->
                    Minecraft.getInstance().setScreen(parent)
            ).bounds(cx - 60, this.height - 30, 120, 20).build());
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (selectedBinding != null) {
                if (keyCode == 256) {
                    selectedBinding.setKey(InputConstants.UNKNOWN);
                } else {
                    selectedBinding.setKey(InputConstants.getKey(keyCode, scanCode));
                }
                KeyMapping.resetMapping();
                Minecraft.getInstance().options.save();
                selectedBinding = null;
                rebuildButtons();
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            ctx.drawCenteredString(this.font, "WIST KEYBIND MANAGER", cx, 14, 0xE9D5FF);
            searchField.render(ctx, mouseX, mouseY, delta);

            int y = 70;
            for (int i = 0; i < Math.min(filtered.size(), 8); i++) {
                KeyMapping kb = filtered.get(i);
                String label = Component.translatable(kb.getName()).getString();
                ctx.drawString(this.font, label, cx - 140, y, 0xE9D5FF);
                y += 23;
            }
            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistModMenuScreen extends Screen {
        private final Screen parent;
        private final List<ModContainer> mods = new ArrayList<>();

        public WistModMenuScreen(Screen parent) {
            super(Component.literal("WIST Mods"));
            this.parent = parent;
            for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
                String id = mod.getMetadata().getId();
                if (!id.startsWith("fabric-") && !id.equals("java") && !id.equals("minecraft")) {
                    mods.add(mod);
                }
            }
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            this.addRenderableWidget(Button.builder(Component.literal("Close"), b ->
                    Minecraft.getInstance().setScreen(parent)
            ).bounds(cx - 60, this.height - 32, 120, 20).build());
        }

        @Override
        public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            ctx.drawCenteredString(this.font, "WIST MODS (" + mods.size() + ")", cx, 16, 0xE9D5FF);

            int y = 42;
            for (int i = 0; i < Math.min(mods.size(), 10); i++) {
                ModContainer m = mods.get(i);
                String line = "- " + m.getMetadata().getName() + " (" + m.getMetadata().getVersion().getFriendlyString() + ")";
                ctx.drawString(this.font, line, cx - 140, y, 0xFFFFFF);
                y += 18;
            }
            super.render(ctx, mouseX, mouseY, delta);
        }
    }
}
