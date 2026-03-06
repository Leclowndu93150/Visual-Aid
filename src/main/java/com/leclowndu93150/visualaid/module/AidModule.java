package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;

public interface AidModule {
    String id();

    String name();

    String description();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    void buildSettings(WidgetBuilder builder);

    default void onTick() {}

    JsonObject serialize();

    void deserialize(JsonObject json);
}
