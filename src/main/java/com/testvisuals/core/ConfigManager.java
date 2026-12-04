package com.testvisuals.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final ConfigManager INSTANCE = new ConfigManager();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path configPath;

    private ConfigManager() {
        this.configPath = FabricLoader.getInstance().getConfigDir().resolve("testvisuals.json");
    }

    public static ConfigManager getInstance() {
        return INSTANCE;
    }

    public void save() {
        JsonObject root = new JsonObject();
        JsonObject modulesJson = new JsonObject();

        for (Module module : ModuleManager.getInstance().getModules()) {
            JsonObject modObj = new JsonObject();
            modObj.addProperty("enabled", module.isEnabled());
            modObj.addProperty("keybind", module.getKeybind());

            JsonObject settingsObj = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof BooleanSetting bs) {
                    settingsObj.addProperty(bs.getName(), bs.isEnabled());
                } else if (setting instanceof NumberSetting ns) {
                    settingsObj.addProperty(ns.getName(), ns.getValue());
                } else if (setting instanceof ModeSetting ms) {
                    settingsObj.addProperty(ms.getName(), ms.getValue());
                } else if (setting instanceof ColorSetting cs) {
                    JsonObject colorObj = new JsonObject();
                    colorObj.addProperty("argb", cs.getRawColor());
                    colorObj.addProperty("rainbow", cs.isRainbow());
                    settingsObj.add(cs.getName(), colorObj);
                }
            }
            modObj.add("settings", settingsObj);
            modulesJson.add(module.getName(), modObj);
        }

        root.add("modules", modulesJson);

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!Files.exists(configPath)) {
            return;
        }

        try {
            String raw = Files.readString(configPath, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(raw);
            if (!parsed.isJsonObject()) return;

            JsonObject root = parsed.getAsJsonObject();
            if (!root.has("modules") || !root.get("modules").isJsonObject()) return;

            JsonObject modulesJson = root.getAsJsonObject("modules");
            for (Module module : ModuleManager.getInstance().getModules()) {
                if (!modulesJson.has(module.getName())) continue;
                JsonObject modObj = modulesJson.getAsJsonObject(module.getName());

                if (modObj.has("keybind")) {
                    module.setKeybind(modObj.get("keybind").getAsInt());
                }
                if (modObj.has("enabled")) {
                    module.setEnabled(modObj.get("enabled").getAsBoolean());
                }

                if (modObj.has("settings") && modObj.get("settings").isJsonObject()) {
                    JsonObject settingsObj = modObj.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (!settingsObj.has(setting.getName())) continue;
                        JsonElement val = settingsObj.get(setting.getName());

                        if (setting instanceof BooleanSetting bs && val.isJsonPrimitive()) {
                            bs.setValue(val.getAsBoolean());
                        } else if (setting instanceof NumberSetting ns && val.isJsonPrimitive()) {
                            ns.setValue(val.getAsDouble());
                        } else if (setting instanceof ModeSetting ms && val.isJsonPrimitive()) {
                            ms.setValue(val.getAsString());
                        } else if (setting instanceof ColorSetting cs && val.isJsonObject()) {
                            JsonObject colorObj = val.getAsJsonObject();
                            if (colorObj.has("argb")) {
                                cs.setValue(colorObj.get("argb").getAsInt());
                            }
                            if (colorObj.has("rainbow")) {
                                cs.setRainbow(colorObj.get("rainbow").getAsBoolean());
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
