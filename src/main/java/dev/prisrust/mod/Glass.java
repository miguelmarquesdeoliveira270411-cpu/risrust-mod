package dev.prisrust.mod;

import net.minecraft.client.gui.GuiGraphics;

/** Painéis de vidro arredondados, com sombra e borda fina. */
final class Glass {
    static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    static final int[] ACCENTS = {0xFF0A84FF, 0xFFBF5AF2, 0xFFFF375F, 0xFF30D158};
    static final int[] ALPHAS = {0x70, 0xA0, 0xD0, 0xF0};

    static int accent() {
        if (PrisMod.config.rainbow) {
            float hue = (System.currentTimeMillis() % 4000) / 4000f;
            return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.65f, 1f);
        }
        return ACCENTS[Math.floorMod(PrisMod.config.accent, 4)];
    }
    static int glass() { return (ALPHAS[Math.floorMod(PrisMod.config.opacity, 4)] << 24) | 0x1C1C1E; }

    static void panel(GuiGraphics g, int x, int y, int w, int h, int r) {
        if (PrisMod.config.shadow) {
            // Sombra em camadas, mais suave.
            for (int i = 4; i >= 1; i--) round(g, x - i, y - i + 3, w + i * 2, h + i * 2, r + i, 0x0C000000);
        }
        round(g, x - 1, y - 1, w + 2, h + 2, r + 1, 0x30FFFFFF);
        round(g, x, y, w, h, r, glass());
        g.fill(x + r, y, x + w - r, y + 1, 0x40FFFFFF); // brilho no topo
    }
}
