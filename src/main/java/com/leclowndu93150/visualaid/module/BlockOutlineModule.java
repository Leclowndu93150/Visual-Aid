package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class BlockOutlineModule implements AidModule {
    public boolean enabled = false;
    public int outlineColor = 0xFF00FF00;
    public float outlineWidth = 3.0f;
    public boolean fillFaces = false;
    public int fillColor = 0x4000FF00;
    public int fillAlpha = 64;
    public int outlineAlpha = 255;

    @Override
    public String id() { return "block_outline"; }

    @Override
    public String name() { return "Block Outline"; }

    @Override
    public String description() { return "Customize the block selection outline color, width, and optional face fill"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .colorPicker("Outline Color", outlineColor & 0xFFFFFF, v -> { outlineColor = (outlineAlpha << 24) | v; ModuleRegistry.save(); }, null)
               .intSlider("Outline Alpha", outlineAlpha, 0, 255, v -> { outlineAlpha = v; outlineColor = (v << 24) | (outlineColor & 0xFFFFFF); ModuleRegistry.save(); })
               .slider("Outline Width", outlineWidth, 1.0f, 10.0f, v -> { outlineWidth = v; ModuleRegistry.save(); })
               .toggle("Fill Faces", fillFaces, v -> { fillFaces = v; ModuleRegistry.save(); })
               .colorPicker("Fill Color", fillColor & 0xFFFFFF, v -> { fillColor = (fillAlpha << 24) | v; ModuleRegistry.save(); }, null)
               .intSlider("Fill Alpha", fillAlpha, 0, 255, v -> { fillAlpha = v; fillColor = (v << 24) | (fillColor & 0xFFFFFF); ModuleRegistry.save(); });
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("outlineColor", outlineColor);
        json.addProperty("outlineWidth", outlineWidth);
        json.addProperty("fillFaces", fillFaces);
        json.addProperty("fillColor", fillColor);
        json.addProperty("fillAlpha", fillAlpha);
        json.addProperty("outlineAlpha", outlineAlpha);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("outlineColor")) outlineColor = json.get("outlineColor").getAsInt();
        if (json.has("outlineWidth")) outlineWidth = json.get("outlineWidth").getAsFloat();
        if (json.has("fillFaces")) fillFaces = json.get("fillFaces").getAsBoolean();
        if (json.has("fillColor")) fillColor = json.get("fillColor").getAsInt();
        if (json.has("fillAlpha")) fillAlpha = json.get("fillAlpha").getAsInt();
        if (json.has("outlineAlpha")) outlineAlpha = json.get("outlineAlpha").getAsInt();
    }
}
