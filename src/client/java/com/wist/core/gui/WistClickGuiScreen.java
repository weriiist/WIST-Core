package com.wist.core.gui;

import com.wist.core.WistCoreClient;
import com.wist.core.config.WistConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class WistClickGuiScreen extends Screen {
    private enum Tab {
        VISUALS("Visuals"),
        HUD("HUD"),
        UTILITIES("Utilities"),
        CONFIGS("Configs");

        final String title;
        Tab(String title) { this.title = title; }
    }

    private record ModuleEntry(String name, String desc, BooleanSupplier getter, Consumer<Boolean> setter) {}

    private Tab activeTab = Tab.VISUALS;
    private EditBox configKeyBox;
    private String configStatus = "";

    private static final int[] ACCENT_PRESETS = {
        0x9333EA, // WIST Purple
        0xEC4899, // Neon Pink
        0x3B82F6, // Electric Blue
        0x10B981, // Emerald
        0xF59E0B, // Amber
        0xEF4444  // Crimson
    };

    public WistClickGuiScreen() {
        super(Component.literal("WIST Core"));
    }

    @Override
    protected void init() {
        int guiW = Math.min(680, this.width - 40);
        int guiH = Math.min(410, this.height - 40);
        int left = (this.width - guiW) / 2;
        int top = (this.height - guiH) / 2;

        configKeyBox = new EditBox(this.font, left + 165, top + 135, guiW - 190, 22, Component.literal("Ключ конфига"));
        configKeyBox.setMaxLength(4096);
        configKeyBox.setVisible(activeTab == Tab.CONFIGS);
        this.addRenderableWidget(configKeyBox);
    }

    private List<ModuleEntry> getModulesForTab(WistConfig cfg) {
        List<ModuleEntry> list = new ArrayList<>();
        switch (activeTab) {
            case VISUALS -> {
                list.add(new ModuleEntry("Custom Hitboxes", "Шейдерные хитбоксы (инвиз только с бронёй)", () -> cfg.customHitboxes, v -> cfg.customHitboxes = v));
                list.add(new ModuleEntry("HitColor", "Кастомный цвет и стиль подсветки удара", () -> cfg.hitColor, v -> cfg.hitColor = v));
                list.add(new ModuleEntry("NoHurtCam", "Отключает тряску камеры при получении урона", () -> cfg.noHurtCam, v -> cfg.noHurtCam = v));
                list.add(new ModuleEntry("FullBright", "Максимальная яркость в темноте и шахтах", () -> cfg.fullBright, v -> cfg.fullBright = v));
            }
            case HUD -> {
                list.add(new ModuleEntry("Dynamic Island", "Островок сверху: FPS, трек, текст и громкость", () -> cfg.dynamicIsland, v -> cfg.dynamicIsland = v));
                list.add(new ModuleEntry("Custom Scoreboard", "Скорборд сервера с перетаскиванием и масштабом", () -> cfg.customScoreboard, v -> cfg.customScoreboard = v));
                list.add(new ModuleEntry("Keystrokes", "Клавиши WASD + LMB/RMB и счётчик CPS", () -> cfg.keystrokes, v -> cfg.keystrokes = v));
                list.add(new ModuleEntry("ArmorHUD", "Прочность брони и левой руки в цифрах", () -> cfg.armorHud, v -> cfg.armorHud = v));
                list.add(new ModuleEntry("PotionHUD", "Таймеры активных зелий в бою", () -> cfg.potionHud, v -> cfg.potionHud = v));
                list.add(new ModuleEntry("Coords & Dir", "Координаты XYZ и сторона света", () -> cfg.coordsHud, v -> cfg.coordsHud = v));
            }
            case UTILITIES -> {
                list.add(new ModuleEntry("ToggleSprint", "Автоматический бег без удержания Ctrl", () -> cfg.toggleSprint, v -> cfg.toggleSprint = v));
                list.add(new ModuleEntry("Smooth Zoom", "Плавное приближение камеры по клавише C", () -> cfg.smoothZoom, v -> cfg.smoothZoom = v));
                list.add(new ModuleEntry("AutoRespawn", "Мгновенное возрождение без экрана смерти", () -> cfg.autoRespawn, v -> cfg.autoRespawn = v));
                list.add(new ModuleEntry("ShulkerPreview", "Просмотр содержимого шалкера в инвентаре", () -> cfg.shulkerPreview, v -> cfg.shulkerPreview = v));
                list.add(new ModuleEntry("SoundMuffler", "Приглушение громких взрывов и порталов", () -> cfg.soundMuffler, v -> cfg.soundMuffler = v));
                list.add(new ModuleEntry("PingTab & [W]", "Числовой пинг и метка WIST в Tab", () -> cfg.pingTab, v -> cfg.pingTab = v));
            }
            default -> {}
        }
        return list;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0x8805030A);

        WistConfig cfg = WistCoreClient.CONFIG;
        int guiW = Math.min(680, this.width - 40);
        int guiH = Math.min(410, this.height - 40);
        int left = (this.width - guiW) / 2;
        int top = (this.height - guiH) / 2;

        // Главное окно
        WistRender.drawStyledCard(g, left, top, guiW, guiH, cfg, false);

        // Левая боковая панель
        int sideW = 145;
        WistRender.drawStyledCard(g, left + 8, top + 8, sideW, guiH - 16, cfg, false);

        g.drawString(this.font, "WIST CORE", left + 22, top + 22, 0xFFFFFFFF, true);
        g.drawString(this.font, "26.3 • FABRIC", left + 22, top + 34, WistRender.withAlpha(cfg.accentColor, 255), false);

        // Вкладки слева
        int tabY = top + 62;
        for (Tab t : Tab.values()) {
            boolean isSel = (t == activeTab);
            WistRender.drawStyledCard(g, left + 16, tabY, sideW - 16, 26, cfg, isSel);
            g.drawString(this.font, t.title, left + 26, tabY + 9, isSel ? 0xFFFFFFFF : 0xFFBBBBCC, false);
            tabY += 32;
        }

        // Карточка профиля игрока снизу слева
        String playerName = Minecraft.getInstance().getUser().getName();
        WistRender.drawStyledCard(g, left + 16, top + guiH - 48, sideW - 16, 32, cfg, true);
        g.drawString(this.font, playerName, left + 24, top + guiH - 41, 0xFFFFFFFF, false);
        g.drawString(this.font, "WIST User", left + 24, top + guiH - 29, 0xFFC084FC, false);

        // Верхняя панель стилей и цветов (единая для всего клиента)
        int contentX = left + sideW + 18;
        int contentW = guiW - sideW - 26;
        WistRender.drawStyledCard(g, contentX, top + 8, contentW, 44, cfg, false);
        g.drawString(this.font, "Стиль:", contentX + 12, top + 16, 0xFFCCCCCC, false);

        int styleX = contentX + 52;
        for (WistConfig.VisualStyle st : WistConfig.VisualStyle.values()) {
            boolean sel = (cfg.style == st);
            int bw = this.font.width(st.label) + 14;
            WistRender.drawStyledCard(g, styleX, top + 12, bw, 18, cfg, sel);
            g.drawString(this.font, st.label, styleX + 7, top + 17, sel ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            styleX += bw + 6;
        }

        // Палитра цветов акцента
        g.drawString(this.font, "Цвет:", contentX + 12, top + 35, 0xFFCCCCCC, false);
        int colX = contentX + 52;
        for (int preset : ACCENT_PRESETS) {
            g.fill(colX, top + 34, colX + 14, top + 44, 0xFF000000 | preset);
            if ((cfg.accentColor & 0xFFFFFF) == preset) {
                g.fill(colX - 1, top + 33, colX + 15, top + 34, 0xFFFFFFFF);
                g.fill(colX - 1, top + 44, colX + 15, top + 45, 0xFFFFFFFF);
            }
            colX += 20;
        }

        // Основная область контента
        int bodyY = top + 60;
        if (activeTab == Tab.CONFIGS) {
            WistRender.drawStyledCard(g, contentX, bodyY, contentW, guiH - 68, cfg, false);
            g.drawString(this.font, "Обмен конфигами по ключу (Share Key)", contentX + 14, bodyY + 14, 0xFFFFFFFF, true);
            g.drawString(this.font, "Скопируй свой ключ для друга или вставь ключ друга ниже:", contentX + 14, bodyY + 30, 0xFFBBBBCC, false);

            // Кнопка: Скопировать мой ключ
            WistRender.drawStyledCard(g, contentX + 14, bodyY + 48, 185, 24, cfg, true);
            g.drawString(this.font, "Скопировать мой ключ", contentX + 26, bodyY + 56, 0xFFFFFFFF, false);

            // Кнопка: Импортировать ключ из поля
            WistRender.drawStyledCard(g, contentX + 14, bodyY + 106, 185, 24, cfg, true);
            g.drawString(this.font, "Применить ключ из поля", contentX + 24, bodyY + 114, 0xFFFFFFFF, false);

            if (!configStatus.isEmpty()) {
                g.drawString(this.font, configStatus, contentX + 14, bodyY + 142, 0xFF6EE7B7, false);
            }
        } else {
            List<ModuleEntry> modules = getModulesForTab(cfg);
            int cols = 2;
            int gap = 10;
            int cardW = (contentW - gap) / cols;
            int cardH = 54;

            for (int i = 0; i < modules.size(); i++) {
                ModuleEntry mod = modules.get(i);
                int col = i % cols;
                int row = i / cols;
                int cx = contentX + col * (cardW + gap);
                int cy = bodyY + row * (cardH + gap);
                boolean enabled = mod.getter.getAsBoolean();

                WistRender.drawStyledCard(g, cx, cy, cardW, cardH, cfg, enabled);
                g.drawString(this.font, mod.name, cx + 12, cy + 11, 0xFFFFFFFF, true);
                g.drawString(this.font, enabled ? "ВКЛ" : "ВЫКЛ", cx + cardW - 36, cy + 11, enabled ? 0xFF6EE7B7 : 0xFF888899, false);

                String shortDesc = this.font.plainSubstrByWidth(mod.desc, cardW - 24);
                g.drawString(this.font, shortDesc, cx + 12, cy + 30, 0xFFAAAAAA, false);
            }
        }

        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            WistConfig cfg = WistCoreClient.CONFIG;
            int guiW = Math.min(680, this.width - 40);
            int guiH = Math.min(410, this.height - 40);
            int left = (this.width - guiW) / 2;
            int top = (this.height - guiH) / 2;
            int sideW = 145;

            // Клик по вкладкам
            int tabY = top + 62;
            for (Tab t : Tab.values()) {
                if (inside(mouseX, mouseY, left + 16, tabY, sideW - 16, 26)) {
                    activeTab = t;
                    if (configKeyBox != null) configKeyBox.setVisible(t == Tab.CONFIGS);
                    return true;
                }
                tabY += 32;
            }

            // Клик по стилям
            int contentX = left + sideW + 18;
            int contentW = guiW - sideW - 26;
            int styleX = contentX + 52;
            for (WistConfig.VisualStyle st : WistConfig.VisualStyle.values()) {
                int bw = this.font.width(st.label) + 14;
                if (inside(mouseX, mouseY, styleX, top + 12, bw, 18)) {
                    cfg.style = st;
                    cfg.save();
                    return true;
                }
                styleX += bw + 6;
            }

            // Клик по палитре цветов
            int colX = contentX + 52;
            for (int preset : ACCENT_PRESETS) {
                if (inside(mouseX, mouseY, colX, top + 34, 14, 10)) {
                    cfg.accentColor = preset;
                    cfg.save();
                    return true;
                }
                colX += 20;
            }

            int bodyY = top + 60;
            if (activeTab == Tab.CONFIGS) {
                if (inside(mouseX, mouseY, contentX + 14, bodyY + 48, 185, 24)) {
                    String key = cfg.exportKey();
                    Minecraft.getInstance().keyboardHandler.setClipboard(key);
                    if (configKeyBox != null) configKeyBox.setValue(key);
                    configStatus = "Ключ скопирован в буфер обмена!";
                    return true;
                }
                if (inside(mouseX, mouseY, contentX + 14, bodyY + 106, 185, 24) && configKeyBox != null) {
                    WistConfig imported = WistConfig.importKey(configKeyBox.getValue());
                    if (imported != null) {
                        WistCoreClient.CONFIG = imported;
                        configStatus = "Конфиг успешно применён!";
                    } else {
                        configStatus = "Ошибка: неверный формат ключа WIST-...";
                    }
                    return true;
                }
            } else {
                List<ModuleEntry> modules = getModulesForTab(cfg);
                int cols = 2;
                int gap = 10;
                int cardW = (contentW - gap) / cols;
                int cardH = 54;

                for (int i = 0; i < modules.size(); i++) {
                    ModuleEntry mod = modules.get(i);
                    int col = i % cols;
                    int row = i / cols;
                    int cx = contentX + col * (cardW + gap);
                    int cy = bodyY + row * (cardH + gap);

                    if (inside(mouseX, mouseY, cx, cy, cardW, cardH)) {
                        mod.setter.accept(!mod.getter.getAsBoolean());
                        cfg.save();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
