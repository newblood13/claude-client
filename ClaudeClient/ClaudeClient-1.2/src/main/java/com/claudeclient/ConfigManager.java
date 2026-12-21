package com.claudeclient;

import com.claudeclient.module.ClientOptions;
import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
import com.claudeclient.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("claudeclient.json");
    private static final String OPTIONS_KEY = "__options";

    private ConfigManager() {}

    private static void loadSettings(Module m, JsonObject s) {
        for (Setting setting : m.getSettings()) {
            if (!s.has(setting.getName())) continue;
            try {
                setting.load(s.get(setting.getName()));
            } catch (Exception ignored) {
                // valeur invalide : on garde la valeur par défaut
            }
        }
    }

    private static JsonObject saveSettings(Module m) {
        JsonObject s = new JsonObject();
        for (Setting setting : m.getSettings()) {
            s.add(setting.getName(), setting.save());
        }
        return s;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            if (root.has(OPTIONS_KEY)) {
                loadSettings(ClientOptions.get(), root.getAsJsonObject(OPTIONS_KEY));
            }

            for (Module m : ModuleManager.getAll()) {
                if (!root.has(m.getName())) continue;
                JsonObject o = root.getAsJsonObject(m.getName());
                if (o.has("enabled")) m.loadState(o.get("enabled").getAsBoolean());
                if (o.has("x") && o.has("y")) m.setPosition(o.get("x").getAsInt(), o.get("y").getAsInt());
                if (o.has("settings")) loadSettings(m, o.getAsJsonObject("settings"));
            }
        } catch (Exception e) {
            ClaudeClient.LOGGER.error("Impossible de lire la config", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.add(OPTIONS_KEY, saveSettings(ClientOptions.get()));
        for (Module m : ModuleManager.getAll()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("x", m.getX());
            o.addProperty("y", m.getY());
            o.add("settings", saveSettings(m));
            root.add(m.getName(), o);
        }
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            ClaudeClient.LOGGER.error("Impossible d'écrire la config", e);
        }
    }
}
