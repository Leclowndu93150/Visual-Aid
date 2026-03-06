package com.leclowndu93150.visualaid.client;

import com.leclowndu93150.visualaid.client.gui.VisualAidScreen;
import com.leclowndu93150.visualaid.module.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualaidClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("visualaid", "keys")
    );

    public static final KeyMapping OPEN_CONFIG_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("key.visualaid.open_config", GLFW.GLFW_KEY_V, CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        ModuleRegistry.register(new EntityGlowModule());
        ModuleRegistry.register(new BrightnessModule());
        ModuleRegistry.register(new CrosshairModule());
        ModuleRegistry.register(new BlockOutlineModule());
        ModuleRegistry.register(new GuiContrastModule());
        ModuleRegistry.register(new ColorBlindModule());
        ModuleRegistry.register(new HitboxModule());
        ModuleRegistry.register(new FovModule());

        ModuleRegistry.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_CONFIG_KEY.consumeClick()) {
                client.setScreen(new VisualAidScreen(null));
            }
        });
    }
}
