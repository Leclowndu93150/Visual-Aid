package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class HitboxModule implements AidModule {
    public boolean enabled = false;
    public int hitboxColor = 0xFFFF0000;
    public int hitboxAlpha = 255;
    public float lineWidth = 2.0f;
    public boolean showEyeLevel = true;
    public int eyeLevelColor = 0xFFFF8800;
    public float eyeLineWidth = 2.0f;
    public boolean showViewDirection = true;
    public int viewDirColor = 0xFF0000FF;
    public boolean showInvisible = false;
    public int range = 64;
    public EntityGlowModule.EntityFilter filter = EntityGlowModule.EntityFilter.ALL;

    @Override
    public String id() { return "hitbox"; }

    @Override
    public String name() { return "Hitboxes"; }

    @Override
    public String description() { return "Always-on entity hitbox display with custom color and thickness"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .colorPicker("Hitbox Color", hitboxColor & 0xFFFFFF, v -> { hitboxColor = (hitboxAlpha << 24) | v; ModuleRegistry.save(); }, null)
               .intSlider("Hitbox Alpha", hitboxAlpha, 0, 255, v -> { hitboxAlpha = v; hitboxColor = (v << 24) | (hitboxColor & 0xFFFFFF); ModuleRegistry.save(); })
               .slider("Line Width", lineWidth, 1.0f, 10.0f, v -> { lineWidth = v; ModuleRegistry.save(); })
               .toggle("Show Eye Level", showEyeLevel, v -> { showEyeLevel = v; ModuleRegistry.save(); })
               .colorPicker("Eye Level Color", eyeLevelColor & 0xFFFFFF, v -> { eyeLevelColor = 0xFF000000 | v; ModuleRegistry.save(); }, null)
               .slider("Eye Line Width", eyeLineWidth, 1.0f, 10.0f, v -> { eyeLineWidth = v; ModuleRegistry.save(); })
               .toggle("Show View Direction", showViewDirection, v -> { showViewDirection = v; ModuleRegistry.save(); })
               .colorPicker("View Dir Color", viewDirColor & 0xFFFFFF, v -> { viewDirColor = 0xFF000000 | v; ModuleRegistry.save(); }, null)
               .toggle("Show Invisible", showInvisible, v -> { showInvisible = v; ModuleRegistry.save(); })
               .intSlider("Range", range, 4, 128, v -> { range = v; ModuleRegistry.save(); })
               .cycle("Filter", filter, EntityGlowModule.EntityFilter.values(), v -> { filter = v; ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("hitboxColor", hitboxColor);
        json.addProperty("hitboxAlpha", hitboxAlpha);
        json.addProperty("lineWidth", lineWidth);
        json.addProperty("showEyeLevel", showEyeLevel);
        json.addProperty("eyeLevelColor", eyeLevelColor);
        json.addProperty("eyeLineWidth", eyeLineWidth);
        json.addProperty("showViewDirection", showViewDirection);
        json.addProperty("viewDirColor", viewDirColor);
        json.addProperty("showInvisible", showInvisible);
        json.addProperty("range", range);
        json.addProperty("filter", filter.name());
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("hitboxColor")) hitboxColor = json.get("hitboxColor").getAsInt();
        if (json.has("hitboxAlpha")) hitboxAlpha = json.get("hitboxAlpha").getAsInt();
        if (json.has("lineWidth")) lineWidth = json.get("lineWidth").getAsFloat();
        if (json.has("showEyeLevel")) showEyeLevel = json.get("showEyeLevel").getAsBoolean();
        if (json.has("eyeLevelColor")) eyeLevelColor = json.get("eyeLevelColor").getAsInt();
        if (json.has("eyeLineWidth")) eyeLineWidth = json.get("eyeLineWidth").getAsFloat();
        if (json.has("showViewDirection")) showViewDirection = json.get("showViewDirection").getAsBoolean();
        if (json.has("viewDirColor")) viewDirColor = json.get("viewDirColor").getAsInt();
        if (json.has("showInvisible")) showInvisible = json.get("showInvisible").getAsBoolean();
        if (json.has("range")) range = json.get("range").getAsInt();
        if (json.has("filter")) {
            try { filter = EntityGlowModule.EntityFilter.valueOf(json.get("filter").getAsString()); } catch (Exception ignored) {}
        }
    }
}
