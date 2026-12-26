package dev.prisrust.mod;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import java.util.Locale;

/**
 * Auto-clique só para farm: apenas em mobs, só no Spot Games ou em mundo local.
 * Desliga sozinho perto de qualquer sinal de combate entre jogadores.
 */
final class Farm {
    static boolean on;
    private static long next;

    private static boolean allowed(Minecraft mc) {
        if (mc.isLocalServer()) return true;
        var server = mc.getCurrentServer();
        if (server == null) return false;
        String host = server.ip.toLowerCase(Locale.ROOT).split(":")[0];
        return host.equals("spotgames.net") || host.endsWith(".spotgames.net");
    }

    static void toggle(Minecraft mc) {
        if (!on && !allowed(mc)) {
            say(mc, "Auto farm só funciona no Spot Games ou em mundo local.");
            return;
        }
        on = !on;
        say(mc, on ? "Auto farm ligado (só mobs)." : "Auto farm desligado.");
    }

    private static void stop(Minecraft mc, String why) {
        on = false;
        say(mc, "Auto farm desligado: " + why);
    }

    private static void say(Minecraft mc, String text) {
        if (mc.player != null) mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(text), true);
    }

    static void tick(Minecraft mc) {
        if (!on) return;
        if (mc.player == null || mc.level == null || mc.gameMode == null || !allowed(mc)) { on = false; return; }
        if (mc.screen != null) { stop(mc, "uma tela foi aberta"); return; }
        var damage = mc.player.getLastDamageSource();
        if (damage != null && damage.getEntity() instanceof Player) { stop(mc, "um jogador te atacou"); return; }
        if (!(mc.hitResult instanceof EntityHitResult hit)) return;
        if (hit.getEntity() instanceof Player) { stop(mc, "mira em um jogador"); return; }
        if (!(hit.getEntity() instanceof Mob mob) || !mob.isAlive()) return;
        long now = System.currentTimeMillis();
        if (now < next) return;
        next = now + 1000 / Math.max(1, Math.min(7, PrisMod.config.farmCps));
        mc.gameMode.attack(mc.player, mob);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }
}
