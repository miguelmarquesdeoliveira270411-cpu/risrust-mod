package dev.prisrust.mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Menu no estilo "Ajustes do macOS": janela de vidro com interruptores. */
final class Menu extends Screen {
    private static final String[] NAMES = {"FPS", "Ping", "Coordenadas", "Teclas na tela", "Zoom (C)", "CPS", "Relógio", "Direção", "Armadura", "Tempo de jogo", "Sombras", "Animações",
            "Efeitos de poção", "Velocidade", "Memória RAM", "Item na mão", "Totens", "Aviso de vida", "Anel na mira", "Cor arco-íris"};
    private static final int PAGE = 12;
    private int tab;
    private static final String[] CHOICES = {"Cor", "Vidro", "Zoom", "Farm"};
    private static final String[][] VALUES = {{"Azul", "Roxo", "Rosa", "Verde"}, {"Claro", "Médio", "Escuro", "Sólido"}, {"2x", "4x", "8x"}, {"1/s", "2/s", "3/s", "4/s", "5/s", "6/s", "7/s"}};
    private static final int W = 320, ROW = 22, H = 34 + ROW * 6 + ROW + 12, CELL = (W - 20) / 2;
    private final long opened = System.currentTimeMillis();
    private final float[] knob = new float[NAMES.length];

    Menu() {
        super(Component.literal("prisRust"));
        for (int i = 0; i < knob.length; i++) knob[i] = get(i) ? 1 : 0;
    }

    private static boolean get(int i) {
        Config c = PrisMod.config;
        return switch (i) {
            case 0 -> c.fps; case 1 -> c.ping; case 2 -> c.coords; case 3 -> c.keys; case 4 -> c.zoom; case 5 -> c.cps;
            case 6 -> c.clock; case 7 -> c.facing; case 8 -> c.armor; case 9 -> c.session; case 10 -> c.shadow; case 11 -> c.animations;
            case 12 -> c.effects; case 13 -> c.speed; case 14 -> c.memory; case 15 -> c.held; case 16 -> c.totems; case 17 -> c.lowHealth; case 18 -> c.crosshair; default -> c.rainbow;
        };
    }

    private static void flip(int i) {
        Config c = PrisMod.config;
        switch (i) {
            case 0 -> c.fps = !c.fps;
            case 1 -> c.ping = !c.ping;
            case 2 -> c.coords = !c.coords;
            case 3 -> c.keys = !c.keys;
            case 4 -> c.zoom = !c.zoom;
            case 5 -> c.cps = !c.cps;
            case 6 -> c.clock = !c.clock;
            case 7 -> c.facing = !c.facing;
            case 8 -> c.armor = !c.armor;
            case 9 -> c.session = !c.session;
            case 10 -> c.shadow = !c.shadow;
            case 11 -> c.animations = !c.animations;
            case 12 -> c.effects = !c.effects;
            case 13 -> c.speed = !c.speed;
            case 14 -> c.memory = !c.memory;
            case 15 -> c.held = !c.held;
            case 16 -> c.totems = !c.totems;
            case 17 -> c.lowHealth = !c.lowHealth;
            case 18 -> c.crosshair = !c.crosshair;
            default -> c.rainbow = !c.rainbow;
        }
        c.save();
    }

    private static int value(int i) {
        Config c = PrisMod.config;
        return Math.floorMod(i == 0 ? c.accent : i == 1 ? c.opacity : i == 2 ? c.zoomLevel : c.farmCps - 1, VALUES[i].length);
    }

    private static void next(int i) {
        Config c = PrisMod.config;
        int v = (value(i) + 1) % VALUES[i].length;
        if (i == 0) c.accent = v; else if (i == 1) c.opacity = v; else if (i == 2) c.zoomLevel = v; else c.farmCps = v + 1;
        c.save();
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        float t = PrisMod.config.animations ? Math.min(1f, (System.currentTimeMillis() - opened) / 180f) : 1f;
        int x = left(), y = top() + Math.round((1 - t) * (1 - t) * 24);
        Glass.panel(g, x, y, W, H, 18);
        Glass.round(g, x + 12, y + 12, 8, 8, 4, 0xFFFF5F57);
        Glass.round(g, x + 24, y + 12, 8, 8, 4, 0xFFFEBC2E);
        Glass.round(g, x + 36, y + 12, 8, 8, 4, 0xFF28C840);
        g.drawString(font, "prisRust", x + (W - font.width("prisRust")) / 2, y + 12, 0xFFF5F5F7, false);
        // Abas no canto direito da barra.
        for (int p = 0; p < 2; p++) {
            int tx = x + W - 104 + p * 50;
            Glass.round(g, tx, y + 8, 46, 16, 7, tab == p ? Glass.accent() : 0x28FFFFFF);
            String label = p == 0 ? "HUD" : "Mais";
            g.drawString(font, label, tx + (46 - font.width(label)) / 2, y + 12, 0xFFF5F5F7, false);
        }
        for (int i = tab * PAGE; i < Math.min(NAMES.length, (tab + 1) * PAGE); i++) {
            int slot = i - tab * PAGE;
            int cx = x + 8 + (slot % 2) * (CELL + 4), cy = y + 30 + (slot / 2) * ROW;
            Glass.round(g, cx, cy, CELL, ROW - 3, 9, inside(mouseX, mouseY, cx, cy, CELL, ROW - 3) ? 0x38FFFFFF : 0x18FFFFFF);
            g.drawString(font, NAMES[i], cx + 8, cy + 6, 0xFFF5F5F7, false);
            float goal = get(i) ? 1 : 0;
            knob[i] = PrisMod.config.animations ? knob[i] + (goal - knob[i]) * Math.min(1f, delta * 0.6f) : goal;
            int sx = cx + CELL - 34;
            Glass.round(g, sx, cy + 3, 28, 14, 7, get(i) ? Glass.accent() : 0xFF48484A);
            Glass.round(g, sx + 1 + Math.round(knob[i] * 14), cy + 4, 12, 12, 6, 0xFFFFFFFF);
        }
        for (int i = 0; i < CHOICES.length; i++) {
            int cw = (W - 28) / 4, cx = x + 8 + i * (cw + 4), cy = y + 34 + ROW * 6;
            Glass.round(g, cx, cy, cw, ROW - 2, 7, inside(mouseX, mouseY, cx, cy, cw, ROW - 2) ? Glass.accent() : 0x28FFFFFF);
            String label = CHOICES[i] + ": " + VALUES[i][value(i)];
            g.drawString(font, label, cx + (cw - font.width(label)) / 2, cy + 6, 0xFFF5F5F7, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x = left(), y = top();
        if (event.button() == 0) {
            if (inside(event.x(), event.y(), x + 10, y + 10, 12, 12)) {
                onClose();
                return true;
            }
            for (int p = 0; p < 2; p++) {
                if (inside(event.x(), event.y(), x + W - 104 + p * 50, y + 8, 46, 16)) {
                    tab = p;
                    return true;
                }
            }
            for (int i = tab * PAGE; i < Math.min(NAMES.length, (tab + 1) * PAGE); i++) {
                int slot = i - tab * PAGE;
                if (inside(event.x(), event.y(), x + 8 + (slot % 2) * (CELL + 4), y + 30 + (slot / 2) * ROW, CELL, ROW - 3)) {
                    flip(i);
                    return true;
                }
            }
            for (int i = 0; i < CHOICES.length; i++) {
                int cw = (W - 28) / 4;
                if (inside(event.x(), event.y(), x + 8 + i * (cw + 4), y + 34 + ROW * 6, cw, ROW - 2)) {
                    next(i);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
