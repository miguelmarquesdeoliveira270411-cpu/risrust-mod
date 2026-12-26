package dev.prisrust.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean fps = true, ping = true, coords = true, keys = true, zoom = true;
    public boolean effects = true, speed = false, memory = false, held = true, totems = true, lowHealth = true, crosshair = false, rainbow = false;
    public boolean cps = true, clock = true, facing = true, armor = true, session = false, shadow = true, animations = true;
    /** 0..3: cor de destaque, opacidade do vidro e força do zoom. */
    public int accent = 0, opacity = 2, zoomLevel = 1;
    public int farmCps = 5;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("prisrust.json"); }

    static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(file()), Config.class);
            if (c != null) return c;
        } catch (IOException | RuntimeException ignored) {
            // Primeira vez ou arquivo ruim: usa o padrão.
        }
        return new Config();
    }

    void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("prisRust: não salvei as opções: " + e.getMessage());
        }
    }
}
