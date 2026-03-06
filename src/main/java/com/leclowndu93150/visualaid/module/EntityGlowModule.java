package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class EntityGlowModule implements AidModule {
    public boolean enabled = false;
    public int glowColor = 0xFFFFFF;
    public EntityFilter filter = EntityFilter.ALL;
    public boolean seeThroughWalls = false;
    public int glowRange = 64;

    @Override
    public String id() { return "entity_glow"; }

    @Override
    public String name() { return "Entity Glow"; }

    @Override
    public String description() { return "Applies a client-side glowing outline to entities, making them easier to spot"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .colorPicker("Glow Color", glowColor, v -> { glowColor = v; ModuleRegistry.save(); }, null)
               .cycle("Filter", filter, EntityFilter.values(), v -> { filter = v; ModuleRegistry.save(); })
               .toggle("See Through Walls", seeThroughWalls, v -> { seeThroughWalls = v; ModuleRegistry.save(); })
               .intSlider("Glow Range", glowRange, 4, 128, v -> { glowRange = v; ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("glowColor", glowColor);
        json.addProperty("filter", filter.name());
        json.addProperty("seeThroughWalls", seeThroughWalls);
        json.addProperty("glowRange", glowRange);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("glowColor")) glowColor = json.get("glowColor").getAsInt();
        if (json.has("filter")) {
            try { filter = EntityFilter.valueOf(json.get("filter").getAsString()); } catch (Exception ignored) {}
        }
        if (json.has("seeThroughWalls")) seeThroughWalls = json.get("seeThroughWalls").getAsBoolean();
        if (json.has("glowRange")) glowRange = json.get("glowRange").getAsInt();
    }

    public enum EntityFilter {
        ALL, HOSTILE, PASSIVE, PLAYERS
    }
}
