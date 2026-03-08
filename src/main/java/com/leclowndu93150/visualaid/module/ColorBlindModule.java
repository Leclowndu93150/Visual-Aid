package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class ColorBlindModule implements AidModule {
    public boolean enabled = false;
    public ColorBlindMode mode = ColorBlindMode.NONE;
    public boolean applyToWorld = true;
    public boolean applyToMenus = true;

    @Override
    public String id() { return "color_blind"; }

    @Override
    public String name() { return "Color Blind"; }

    @Override
    public String description() { return "Daltonization filters that shift colors to help distinguish them for protanopia, deuteranopia, tritanopia, and achromatopsia"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .cycle("Mode", mode, ColorBlindMode.values(), v -> { mode = v; ModuleRegistry.save(); })
               .toggle("Apply to World", applyToWorld, v -> { applyToWorld = v; ModuleRegistry.save(); })
               .toggle("Apply to Menus", applyToMenus, v -> { applyToMenus = v; ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("mode", mode.name());
        json.addProperty("applyToWorld", applyToWorld);
        json.addProperty("applyToMenus", applyToMenus);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("mode")) {
            try { mode = ColorBlindMode.valueOf(json.get("mode").getAsString()); } catch (Exception ignored) {}
        }
        if (json.has("applyToWorld")) applyToWorld = json.get("applyToWorld").getAsBoolean();
        if (json.has("applyToMenus")) applyToMenus = json.get("applyToMenus").getAsBoolean();
    }

    public enum ColorBlindMode {
        NONE, PROTANOPIA, DEUTERANOPIA, TRITANOPIA, ACHROMATOPSIA
    }
}
