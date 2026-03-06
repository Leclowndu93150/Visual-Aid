package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class BrightnessModule implements AidModule {
    public boolean enabled = false;
    public float entityBrightness = 0.0f;
    public float worldBrightness = 0.0f;
    public boolean fullBright = false;

    @Override
    public String id() { return "brightness"; }

    @Override
    public String name() { return "Brightness"; }

    @Override
    public String description() { return "Control entity and world brightness independently for better visibility"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .toggle("Full Bright", fullBright, v -> { fullBright = v; ModuleRegistry.save(); })
               .slider("Entity Brightness", entityBrightness, 0.0f, 1.0f, v -> { entityBrightness = v; ModuleRegistry.save(); })
               .slider("World Brightness", worldBrightness, 0.0f, 15.0f, v -> { worldBrightness = v; ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("entityBrightness", entityBrightness);
        json.addProperty("worldBrightness", worldBrightness);
        json.addProperty("fullBright", fullBright);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("entityBrightness")) entityBrightness = json.get("entityBrightness").getAsFloat();
        if (json.has("worldBrightness")) worldBrightness = json.get("worldBrightness").getAsFloat();
        if (json.has("fullBright")) fullBright = json.get("fullBright").getAsBoolean();
    }
}
