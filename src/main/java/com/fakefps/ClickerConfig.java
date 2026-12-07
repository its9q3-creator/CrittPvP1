package com.fakefps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClickerConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("crittpvp.json");

    public int onKey = -1;
    public int offKey = -1;
    public int delayKey = -1;
    public int hitboxKey = -1;
    public int delay = 100;
    public int aim = 300;
    public int hitbox = 100;

    public static ClickerConfig load() {
        try {
            if (Files.exists(PATH)) {
                ClickerConfig c = GSON.fromJson(Files.readString(PATH), ClickerConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        return new ClickerConfig();
    }

    public void save() {
        try {
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException ignored) {}
    }
  }
