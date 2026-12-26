package dev.prisrust.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class PrisMod implements ClientModInitializer {
    static Config config = new Config();
    private static KeyMapping menu, zoom, farm;
    private static float factor = 1f;
    private static long last = System.nanoTime();

    @Override
    public void onInitializeClient() {
        config = Config.load();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("prisrust", "geral"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.prisrust.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, category));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.prisrust.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        farm = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.prisrust.farm", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("prisrust", "hud"), (graphics, tick) -> Hud.render(graphics));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new Menu());
            while (farm.consumeClick()) Farm.toggle(mc);
            Farm.tick(mc);
        });
    }

    /** 1 = normal; vai suavemente até 0,25 enquanto a tecla está apertada. */
    public static float zoomFactor() {
        long now = System.nanoTime();
        float step = config.animations ? Math.min(1f, (now - last) / 1_000_000_000f * 12f) : 1f;
        last = now;
        float target = config.zoom && zoom != null && zoom.isDown() ? new float[] {0.5f, 0.25f, 0.125f}[Math.floorMod(config.zoomLevel, 3)] : 1f;
        factor += (target - factor) * step;
        return factor;
    }
}
