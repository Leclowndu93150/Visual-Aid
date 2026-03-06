package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public class GuiContrastModule implements AidModule {
    public boolean enabled = false;
    public ContrastMode mode = ContrastMode.NONE;

    @Override
    public String id() { return "gui_contrast"; }

    @Override
    public String name() { return "GUI Contrast"; }

    @Override
    public String description() { return "Shader-based display filters for menu screens: dark mode, high contrast, blue light reduction, and extra brightness"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .cycle("Mode", mode, ContrastMode.values(), v -> { mode = v; ModuleRegistry.save(); });
    }

    public String getShaderId() {
        return switch (mode) {
            case NONE -> null;
            case HIGH_CONTRAST -> "gui_high_contrast";
            case DARK_MODE -> "gui_dark_mode";
            case LOW_BLUE -> "gui_low_blue";
            case EXTRA_BRIGHT -> "gui_extra_bright";
        };
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("mode", mode.name());
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("mode")) {
            try { mode = ContrastMode.valueOf(json.get("mode").getAsString()); } catch (Exception ignored) {}
        }
    }

    public enum ContrastMode {
        NONE, HIGH_CONTRAST, DARK_MODE, LOW_BLUE, EXTRA_BRIGHT;

        @Override
        public String toString() {
            return switch (this) {
                case NONE -> "NONE";
                case HIGH_CONTRAST -> "HIGH_CONTRAST";
                case DARK_MODE -> "DARK_MODE";
                case LOW_BLUE -> "LOW_BLUE";
                case EXTRA_BRIGHT -> "EXTRA_BRIGHT";
            };
        }
    }
}
