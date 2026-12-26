package com.wist.core;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.session.Session;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WistCoreClient implements ClientModInitializer {
    public static final String MOD_ID = "wistcore";

    @Override
    public void onInitializeClient() {
        System.out.println("[WIST Core] Ultra-Optimized Client Core initialized!");
    }

    public static Path getLauncherDir() {
        String appData = System.getenv("APPDATA");
        if (appData != null && !appData.isEmpty()) {
            return Path.of(appData, "WIST-Launcher");
        }
        return Path.of(System.getProperty("user.home"), "WIST-Launcher");
    }

    public static void renderWistBackground(DrawContext ctx, int width, int height) {
        ctx.fillGradient(0, 0, width, height, 0xFF090712, 0xFF150B29);
        ctx.fill(0, 0, width, 2, 0xFF9333EA);
    }

    public static class WistTitleScreen extends Screen {
        public WistTitleScreen() {
            super(Text.literal("WIST Client"));
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            int cy = this.height / 2;
            int btnW = 220;
            int btnH = 22;

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Singleplayer"), b ->
                    MinecraftClient.getInstance().setScreen(new SelectWorldScreen(this))
            ).dimensions(cx - btnW / 2, cy - 48, btnW, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Multiplayer"), b ->
                    MinecraftClient.getInstance().setScreen(new MultiplayerScreen(this))
            ).dimensions(cx - btnW / 2, cy - 22, btnW, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("WIST Accounts"), b ->
                    MinecraftClient.getInstance().setScreen(new WistAccountScreen(this))
            ).dimensions(cx - btnW / 2, cy + 4, 108, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("WIST Mods"), b ->
                    MinecraftClient.getInstance().setScreen(new WistModMenuScreen(this))
            ).dimensions(cx + 2, cy + 4, 108, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("WIST Keybinds"), b ->
                    MinecraftClient.getInstance().setScreen(new WistKeybindScreen(this))
            ).dimensions(cx - btnW / 2, cy + 30, 108, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Options"), b ->
                    MinecraftClient.getInstance().setScreen(new OptionsScreen(this, MinecraftClient.getInstance().options))
            ).dimensions(cx + 2, cy + 30, 108, btnH).build());

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Quit Game"), b ->
                    MinecraftClient.getInstance().scheduleStop()
            ).dimensions(cx - btnW / 2, cy + 58, btnW, btnH).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            int cy = this.height / 2;

            ctx.fill(cx - 125, cy - 95, cx + 125, cy + 90, 0x880D091A);
            ctx.drawBorder(cx - 125, cy - 95, 250, 185, 0x66A855F7);

            ctx.drawCenteredTextWithShadow(this.textRenderer, "WIST CLIENT", cx, cy - 82, 0xE9D5FF);
            String user = MinecraftClient.getInstance().getSession().getUsername();
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Profile: " + user + " | Instant RP", cx, cy - 68, 0xC084FC);

            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistAccountScreen extends Screen {
        private final Screen parent;
        private TextFieldWidget nickField;
        private String status = "";

        public WistAccountScreen(Screen parent) {
            super(Text.literal("WIST Accounts"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            nickField = new TextFieldWidget(this.textRenderer, cx - 110, 46, 150, 20, Text.literal("Username"));
            nickField.setMaxLength(16);
            this.addSelectableChild(nickField);

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Login"), b -> {
                String name = nickField.getText().trim();
                if (name.length() >= 3) {
                    switchSession(name);
                    status = "Active: " + name;
                }
            }).dimensions(cx + 46, 46, 64, 20).build());

            List<String> saved = loadLauncherAccounts();
            int y = 78;
            for (String acc : saved) {
                if (y > this.height - 55) break;
                this.addDrawableChild(ButtonWidget.builder(Text.literal("Nick: " + acc), b -> {
                    switchSession(acc);
                    status = "Switched to: " + acc;
                }).dimensions(cx - 110, y, 220, 20).build());
                y += 24;
            }

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b ->
                    MinecraftClient.getInstance().setScreen(parent)
            ).dimensions(cx - 60, this.height - 32, 120, 20).build());
        }

        private void switchSession(String username) {
            UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
            Session next = new Session(username, uuid, "0", Optional.empty(), Optional.empty(), Session.AccountType.LEGACY);
            ((com.wist.core.mixin.MinecraftClientMixin) MinecraftClient.getInstance()).wist$setSession(next);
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
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            ctx.drawCenteredTextWithShadow(this.textRenderer, "WIST ACCOUNT SWITCHER", this.width / 2, 16, 0xE9D5FF);
            ctx.drawCenteredTextWithShadow(this.textRenderer, status, this.width / 2, 30, 0x6EE7B7);
            nickField.render(ctx, mouseX, mouseY, delta);
            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistKeybindScreen extends Screen {
        private final Screen parent;
        private TextFieldWidget searchField;
        private KeyBinding selectedBinding = null;
        private final List<KeyBinding> filtered = new ArrayList<>();

        public WistKeybindScreen(Screen parent) {
            super(Text.literal("WIST Keybinds"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int cx = this.width / 2;
            searchField = new TextFieldWidget(this.textRenderer, cx - 120, 36, 240, 20, Text.literal("Search..."));
            searchField.setChangedListener(s -> rebuildButtons());
            this.addSelectableChild(searchField);
            rebuildButtons();
        }

        private void rebuildButtons() {
            this.clearChildren();
            this.addSelectableChild(searchField);
            filtered.clear();
            String q = searchField.getText().toLowerCase(Locale.ROOT).trim();
            for (KeyBinding kb : MinecraftClient.getInstance().options.allKeys) {
                String label = Text.translatable(kb.getTranslationKey()).getString();
                if (q.isEmpty() || label.toLowerCase(Locale.ROOT).contains(q)) {
                    filtered.add(kb);
                }
            }

            int cx = this.width / 2;
            int y = 64;
            for (int i = 0; i < Math.min(filtered.size(), 8); i++) {
                KeyBinding kb = filtered.get(i);
                String keyName = selectedBinding == kb ? "> Press key <" : kb.getBoundKeyLocalizedText().getString();
                this.addDrawableChild(ButtonWidget.builder(Text.literal(keyName), b -> {
                    selectedBinding = kb;
                    rebuildButtons();
                }).dimensions(cx + 45, y, 95, 20).build());
                y += 23;
            }

            this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b ->
                    MinecraftClient.getInstance().setScreen(parent)
            ).dimensions(cx - 60, this.height - 30, 120, 20).build());
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (selectedBinding != null) {
                if (keyCode == 256) {
                    selectedBinding.setBoundKey(InputUtil.UNKNOWN_KEY);
                } else {
                    selectedBinding.setBoundKey(InputUtil.fromKeyCode(keyCode, scanCode));
                }
                KeyBinding.updateKeysByCode();
                MinecraftClient.getInstance().options.write();
                selectedBinding = null;
                rebuildButtons();
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            ctx.drawCenteredTextWithShadow(this.textRenderer, "WIST KEYBIND MANAGER", cx, 14, 0xE9D5FF);
            searchField.render(ctx, mouseX, mouseY, delta);

            int y = 70;
            for (int i = 0; i < Math.min(filtered.size(), 8); i++) {
                KeyBinding kb = filtered.get(i);
                String label = Text.translatable(kb.getTranslationKey()).getString();
                ctx.drawTextWithShadow(this.textRenderer, label, cx - 140, y, 0xE9D5FF);
                y += 23;
            }
            super.render(ctx, mouseX, mouseY, delta);
        }
    }

    public static class WistModMenuScreen extends Screen {
        private final Screen parent;
        private final List<ModContainer> mods = new ArrayList<>();

        public WistModMenuScreen(Screen parent) {
            super(Text.literal("WIST Mods"));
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
            this.addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b ->
                    MinecraftClient.getInstance().setScreen(parent)
            ).dimensions(cx - 60, this.height - 32, 120, 20).build());
        }

        @Override
        public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
            renderWistBackground(ctx, this.width, this.height);
            int cx = this.width / 2;
            ctx.drawCenteredTextWithShadow(this.textRenderer, "WIST MODS (" + mods.size() + ")", cx, 16, 0xE9D5FF);

            int y = 42;
            for (int i = 0; i < Math.min(mods.size(), 10); i++) {
                ModContainer m = mods.get(i);
                String line = "- " + m.getMetadata().getName() + " (" + m.getMetadata().getVersion().getFriendlyString() + ")";
                ctx.drawTextWithShadow(this.textRenderer, line, cx - 140, y, 0xFFFFFF);
                y += 18;
            }
            super.render(ctx, mouseX, mouseY, delta);
        }
    }
}
