package com.wist.core.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class WistConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("wist-core.json");

    public enum VisualStyle {
        GLASS("Стекло"),
        MATTE("Матовый"),
        NEON("Неон WIST"),
        MINIMAL("Минимализм");

        public final String label;
        VisualStyle(String label) { this.label = label; }
    }

    public VisualStyle style = VisualStyle.GLASS;
    public int accentColor = 0x9333EA;

    // Visuals
    public boolean noHurtCam = true;
    public boolean fullBright = true;
    public boolean customHitboxes = true;
    public boolean hitColor = true;
    public int hitColorRgb = 0xC084FC;
    public int hitColorAlpha = 110;
    public int hitboxColorRgb = 0xA855F7;

    // HUD
    public boolean dynamicIsland = true;
    public boolean customScoreboard = true;
    public float scoreboardScale = 1.0f;
    public float scoreboardX = -1f;
    public float scoreboardY = -1f;
    public boolean keystrokes = true;
    public boolean armorHud = true;
    public boolean potionHud = true;
    public boolean coordsHud = true;
    public boolean sessionTimer = false;

    // Utilities
    public boolean toggleSprint = true;
    public boolean smoothZoom = true;
    public boolean autoRespawn = false;
    public boolean shulkerPreview = true;
    public boolean soundMuffler = false;
    public boolean pingTab = true;

    public static WistConfig load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = Files.readString(CONFIG_PATH, StandardCharsets.UTF_8);
                WistConfig cfg = GSON.fromJson(json, WistConfig.class);
                if (cfg != null) return cfg;
            }
        } catch (Exception ignored) {}
        WistConfig fresh = new WistConfig();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }

    public String exportKey() {
        String raw = GSON.toJson(this);
        String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        return "WIST-" + encoded;
    }

    public static WistConfig importKey(String key) {
        if (key == null) return null;
        String clean = key.trim();
        if (clean.startsWith("WIST-")) clean = clean.substring(5);
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(clean);
            String json = new String(decoded, StandardCharsets.UTF_8);
            WistConfig cfg = GSON.fromJson(json, WistConfig.class);
            if (cfg != null) {
                cfg.save();
                return cfg;
            }
        } catch (Exception ignored) {}
        return null;
    }
}
