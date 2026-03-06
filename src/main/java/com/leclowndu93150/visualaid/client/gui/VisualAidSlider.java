package com.leclowndu93150.visualaid.client.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class VisualAidSlider extends AbstractSliderButton {
    private final String label;
    private final float min;
    private final float max;
    private final Consumer<Float> setter;

    public VisualAidSlider(int x, int y, int width, int height, String label, float value, float min, float max, Consumer<Float> setter) {
        super(x, y, width, height, Component.empty(), (value - min) / (max - min));
        this.label = label;
        this.min = min;
        this.max = max;
        this.setter = setter;
        updateMessage();
    }

    @Override
    protected void updateMessage() {
        float val = (float)(this.value * (max - min) + min);
        setMessage(Component.literal(label + ": " + formatValue(val)));
    }

    @Override
    protected void applyValue() {
        float val = (float)(this.value * (max - min) + min);
        setter.accept(val);
    }

    protected String formatValue(float val) {
        return String.format("%.2f", val);
    }
}
