package com.wist.core.gui;

import com.wist.core.config.WistConfig;
import net.minecraft.client.gui.GuiGraphics;

public class WistRender {
    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0xFFFFFF);
    }

    public static void drawStyledCard(GuiGraphics g, int x, int y, int w, int h, WistConfig cfg, boolean active) {
        int accent = cfg.accentColor & 0xFFFFFF;
        int bg;
        int border;

        switch (cfg.style) {
            case GLASS -> {
                bg = active ? withAlpha(accent, 52) : 0x8C100B1C;
                border = active ? withAlpha(accent, 210) : 0x44FFFFFF;
            }
            case MATTE -> {
                bg = active ? 0xE6221538 : 0xE6141020;
                border = active ? withAlpha(accent, 230) : 0x33FFFFFF;
            }
            case NEON -> {
                bg = active ? withAlpha(accent, 70) : 0xA60D0817;
                border = active ? withAlpha(accent, 255) : withAlpha(accent, 110);
            }
            default -> {
                bg = active ? 0xCC1E1430 : 0xB30E0B16;
                border = active ? withAlpha(accent, 180) : 0x22FFFFFF;
            }
        }

        // Основная заливка карточки (скруглённая имитация без лишней нагрузки на GPU)
        g.fill(x + 2, y, x + w - 2, y + h, bg);
        g.fill(x, y + 2, x + 2, y + h - 2, bg);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, bg);

        // Тонкая обводка по периметру
        g.fill(x + 2, y, x + w - 2, y + 1, border);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, border);
        g.fill(x, y + 2, x + 1, y + h - 2, border);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, border);
    }
}
