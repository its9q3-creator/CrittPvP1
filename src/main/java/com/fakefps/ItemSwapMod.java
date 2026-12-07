package com.fakefps;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ToolItem;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class ItemSwapMod implements ClientModInitializer {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PACK_NAME = "CrittPvP-Items";
    private static final Set<String> HELD = Set.of(
            "stick", "blaze_rod", "breeze_rod", "bone", "mace", "fishing_rod");

    public static KeyBinding openKey;
    private static final Map<String, String> swaps = new LinkedHashMap<>();

    public static Path imagesDir() {
        return FabricLoader.getInstance().getConfigDir().resolve("crittpvp_images");
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("crittpvp_items.json");
    }

    private static Path packDir() {
        return FabricLoader.getInstance().getGameDir().resolve("resourcepacks").resolve(PACK_NAME);
    }

    public static Map<String, String> swaps() {
        return swaps;
    }

    @Override
    public void onInitializeClient() {
        loadSwaps();
        try {
            Files.createDirectories(imagesDir());
        } catch (IOException ignored) {}

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.crittpvp.items", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.crittpvp"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new ItemSwapScreen());
                }
            }
        });
    }

    private static void loadSwaps() {
        try {
            if (Files.exists(configFile())) {
                Map<String, String> m = GSON.fromJson(Files.readString(configFile()),
                        new TypeToken<Map<String, String>>() {}.getType());
                if (m != null) {
                    swaps.clear();
                    swaps.putAll(m);
                }
            }
        } catch (Exception ignored) {}
    }

    private static void saveSwaps() {
        try {
            Files.writeString(configFile(), GSON.toJson(swaps));
        } catch (IOException ignored) {}
    }

    public static List<String> images() {
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(imagesDir())) {
            s.map(p -> p.getFileName().toString())
                    .filter(n -> n.toLowerCase().endsWith(".png"))
                    .sorted()
                    .forEach(out::add);
        } catch (IOException ignored) {}
        return out;
    }

    private static String safe(String name) {
        return name.toLowerCase().replaceAll("\\.png$", "").replaceAll("[^a-z0-9_-]", "_");
    }

    public static String apply(MinecraftClient client, String item, String source) {
        item = item.trim().toLowerCase();
        if (!Registries.ITEM.containsId(Identifier.of("minecraft", item))) return "Unknown item: " + item;

        if (source.startsWith("mc:")) {
            String other = source.substring(3);
            if (!Registries.ITEM.containsId(Identifier.of("minecraft", other))) return "Unknown item: " + other;
            if (client.getResourceManager()
                    .getResource(Identifier.of("minecraft", "textures/item/" + other + ".png")).isEmpty()) {
                return "No flat texture for " + other;
            }
        } else if (source.startsWith("img:")) {
            String file = source.substring(4);
            if (file.contains("/") || file.contains("\\") || file.contains("..")) return "Bad image name";
            if (!Files.exists(imagesDir().resolve(file))) return "Image not found";
        } else {
            return "Bad source";
        }

        swaps.put(item, source);
        saveSwaps();
        String r = rebuild(client);
        return r.equals("OK") ? "Applied: " + item : r;
    }

    public static String remove(MinecraftClient client, String item) {
        item = item.trim().toLowerCase();
        if (swaps.remove(item) == null) return "Nothing to remove";
        saveSwaps();
        String r = rebuild(client);
        return r.equals("OK") ? "Removed: " + item : r;
    }

    private static void deleteDir(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        try (Stream<Path> w = Files.walk(dir)) {
            w.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.delete(p);
                } catch (IOException ignored) {}
            });
        }
    }

    private static String rebuild(MinecraftClient client) {
        try {
            deleteDir(packDir());
            Path models = packDir().resolve("assets/minecraft/models/item");
            Path tex = packDir().resolve("assets/crittpvp/textures/item");
            Files.createDirectories(models);
            Files.createDirectories(tex);
            Files.writeString(packDir().resolve("pack.mcmeta"),
                    "{\"pack\":{\"pack_format\":34,\"description\":\"CrittPvP items\"}}");

            for (Map.Entry<String, String> e : swaps.entrySet()) {
                String item = e.getKey();
                String src = e.getValue();
                String texId;
                if (src.startsWith("mc:")) {
                    texId = "minecraft:item/" + src.substring(3);
                } else {
                    String file = src.substring(4);
                    Path from = imagesDir().resolve(file);
                    if (!Files.exists(from)) continue;
                    String name = safe(file);
                    Files.copy(from, tex.resolve(name + ".png"), StandardCopyOption.REPLACE_EXISTING);
                    texId = "crittpvp:item/" + name;
                }
                Item it = Registries.ITEM.get(Identifier.of("minecraft", item));
                String parent = (it instanceof ToolItem || HELD.contains(item))
                        ? "minecraft:item/handheld" : "minecraft:item/generated";
                Files.writeString(models.resolve(item + ".json"),
                        "{\"parent\":\"" + parent + "\",\"textures\":{\"layer0\":\"" + texId + "\"}}");
            }
        } catch (IOException ex) {
            return "Error: " + ex.getMessage();
        }
        reload(client);
        return "OK";
    }

    private static void reload(MinecraftClient client) {
        ResourcePackManager mgr = client.getResourcePackManager();
        mgr.scanPacks();
        String id = "file/" + PACK_NAME;
        if (!mgr.getEnabledIds().contains(id)) {
            mgr.enable(id);
            client.options.refreshResourcePacks(mgr);
        } else {
            client.reloadResources();
        }
    }
}
