package dev.prisrust.mod;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffectInstance;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

final class Hud {
    static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        Config c = PrisMod.config;
        int y = 8;
        if (c.fps) y = chip(g, mc, y, mc.getFps() + " FPS");
        if (c.ping && mc.getConnection() != null && !mc.isLocalServer()) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = chip(g, mc, y, info.getLatency() + " ms");
        }
        if (c.coords) y = chip(g, mc, y, "X " + mc.player.getBlockX() + "   Y " + mc.player.getBlockY() + "   Z " + mc.player.getBlockZ());
        if (c.facing) y = chip(g, mc, y, facing(mc.player.getYRot()));
        if (c.clock) y = chip(g, mc, y, LocalTime.now().format(CLOCK));
        if (c.session) {
            long s = (System.currentTimeMillis() - START) / 1000;
            y = chip(g, mc, y, String.format("Jogando há %d:%02d", s / 3600, s / 60 % 60));
        }
        if (Farm.on) y = chip(g, mc, y, "Auto farm " + c.farmCps + "/s");
        countClicks(mc);
        if (c.cps) chip(g, mc, y, clicks.size() + " CPS");
        if (c.memory) {
            Runtime r = Runtime.getRuntime();
            y = chip(g, mc, c.cps ? y + 21 : y, "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB") - (c.cps ? 21 : 0);
        }
        int bottom = c.cps ? y + 21 : y;
        if (c.speed) {
            var p = mc.player;
            double v = Math.hypot(p.getX() - p.xOld, p.getZ() - p.zOld) * 20;
            bottom = chip(g, mc, bottom, String.format("%.1f blocos/s", v));
        }
        if (c.totems) {
            int n = count(mc, Items.TOTEM_OF_UNDYING);
            if (n > 0) bottom = chip(g, mc, bottom, "Totens: " + n);
        }
        if (c.held) {
            ItemStack hand = mc.player.getMainHandItem();
            if (!hand.isEmpty()) chip(g, mc, bottom, hand.getHoverName().getString() + " x" + count(mc, hand.getItem()));
        }
        if (c.effects) effects(g, mc);
        if (c.armor) armor(g, mc);
        if (c.lowHealth && mc.player.getHealth() <= 6 && mc.player.isAlive()) warning(g, mc);
        if (c.crosshair) crosshair(g, mc);
        if (c.keys) keys(g, mc);
    }

    private static final long START = System.currentTimeMillis();
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private static boolean wasDown;

    /** Só conta os cliques que você dá; não clica por você. */
    private static void countClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean down = mc.options.keyAttack.isDown();
        if (down && !wasDown) clicks.add(now);
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();
    }

    private static String facing(float yaw) {
        String[] names = {"Sul", "Oeste", "Norte", "Leste"};
        return names[Math.floorMod(Math.round(yaw / 90f), 4)];
    }

    private static int count(Minecraft mc, Item item) {
        var inv = mc.player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(item)) n += s.getCount();
        }
        return n;
    }

    private static void effects(GuiGraphics g, Minecraft mc) {
        int right = mc.getWindow().getGuiScaledWidth() - 8, y = 112;
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            int s = e.getDuration() / 20;
            String text = e.getEffect().value().getDisplayName().getString() + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "")
                    + (e.isInfiniteDuration() ? "" : String.format("  %d:%02d", s / 60, s % 60));
            int w = mc.font.width(text) + 16;
            Glass.panel(g, right - w, y, w, 16, 7);
            g.drawString(mc.font, text, right - w + 8, y + 4, s < 10 && !e.isInfiniteDuration() ? 0xFFFF453A : 0xFFF5F5F7, false);
            y += 21;
        }
    }

    /** Bordas vermelhas pulsando quando a vida está baixa. */
    private static void warning(GuiGraphics g, Minecraft mc) {
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        double pulse = PrisMod.config.animations ? 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 180.0) : 0.7;
        for (int i = 0; i < 12; i++) {
            int color = ((int) ((12 - i) * 9 * pulse) << 24) | 0xFF453A;
            g.fill(i, i, w - i, i + 1, color);
            g.fill(i, h - i - 1, w - i, h - i, color);
            g.fill(i, i + 1, i + 1, h - i - 1, color);
            g.fill(w - i - 1, i + 1, w - i, h - i - 1, color);
        }
    }

    /** Anel colorido em volta da mira normal. */
    private static void crosshair(GuiGraphics g, Minecraft mc) {
        int cx = mc.getWindow().getGuiScaledWidth() / 2, cy = mc.getWindow().getGuiScaledHeight() / 2, color = Glass.accent();
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            int x = cx + (int) Math.round(Math.cos(a) * 8), y = cy + (int) Math.round(Math.sin(a) * 8);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void armor(GuiGraphics g, Minecraft mc) {
        int x = mc.getWindow().getGuiScaledWidth() - 58, y = 8;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack item = mc.player.getItemBySlot(slot);
            if (item.isEmpty()) continue;
            Glass.panel(g, x, y, 50, 20, 7);
            g.renderItem(item, x + 3, y + 2);
            if (item.isDamageableItem()) {
                int left = 100 * (item.getMaxDamage() - item.getDamageValue()) / item.getMaxDamage();
                g.drawString(mc.font, left + "%", x + 23, y + 6, left < 20 ? 0xFFFF453A : 0xFFF5F5F7, false);
            }
            y += 25;
        }
    }

    private static int chip(GuiGraphics g, Minecraft mc, int y, String text) {
        Glass.panel(g, 8, y, mc.font.width(text) + 16, 16, 7);
        g.drawString(mc.font, text, 16, y + 4, 0xFFF5F5F7, false);
        return y + 21;
    }

    private static void keys(GuiGraphics g, Minecraft mc) {
        int x = 8, y = mc.getWindow().getGuiScaledHeight() - 78;
        key(g, mc, mc.options.keyUp, "W", x + 22, y, 20);
        key(g, mc, mc.options.keyLeft, "A", x, y + 22, 20);
        key(g, mc, mc.options.keyDown, "S", x + 22, y + 22, 20);
        key(g, mc, mc.options.keyRight, "D", x + 44, y + 22, 20);
        key(g, mc, mc.options.keyJump, "―", x, y + 44, 64);
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        boolean down = k.isDown();
        Glass.round(g, x, y, w, 20, 6, down ? Glass.accent() : Glass.glass());
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, 0xFFF5F5F7, false);
    }
}
