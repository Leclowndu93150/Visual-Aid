package com.leclowndu93150.visualaid.module;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ModuleRegistry {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("visualaid.json");
    private static final Map<String, AidModule> MODULES = new LinkedHashMap<>();

    public static void register(AidModule module) {
        MODULES.put(module.id(), module);
    }

    public static List<AidModule> getModules() {
        return new ArrayList<>(MODULES.values());
    }

    public static AidModule getModule(String id) {
        return MODULES.get(id);
    }

    public static <T extends AidModule> T getModule(String id, Class<T> type) {
        AidModule m = MODULES.get(id);
        if (type.isInstance(m)) {
            return type.cast(m);
        }
        return null;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String json = Files.readString(CONFIG_PATH);
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            for (AidModule module : MODULES.values()) {
                if (root.has(module.id())) {
                    module.deserialize(root.getAsJsonObject(module.id()));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (AidModule module : MODULES.values()) {
            root.add(module.id(), module.serialize());
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(root));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
