package com.claudeclient;

import com.claudeclient.module.Module;
import com.claudeclient.module.ModuleManager;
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

    private ConfigManager() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (Module m : ModuleManager.getAll()) {
                if (!root.has(m.getName())) continue;
                JsonObject o = root.getAsJsonObject(m.getName());
                if (o.has("enabled")) m.loadState(o.get("enabled").getAsBoolean());
                if (o.has("x") && o.has("y")) m.setPosition(o.get("x").getAsInt(), o.get("y").getAsInt());
            }
        } catch (Exception e) {
            ClaudeClient.LOGGER.error("Impossible de lire la config", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.getAll()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("x", m.getX());
            o.addProperty("y", m.getY());
            root.add(m.getName(), o);
        }
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            ClaudeClient.LOGGER.error("Impossible d'écrire la config", e);
        }
    }
}
