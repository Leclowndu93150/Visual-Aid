package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class FovModule implements AidModule {
    public boolean enabled = false;
    public int fovOverride = 90;

    @Override
    public String id() { return "fov"; }

    @Override
    public String name() { return "FOV"; }

    @Override
    public String description() { return "Lock the field of view to a fixed value"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .intSlider("FOV", fovOverride, 10, 180, v -> { fovOverride = v; ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("fovOverride", fovOverride);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("fovOverride")) fovOverride = json.get("fovOverride").getAsInt();
    }
}
