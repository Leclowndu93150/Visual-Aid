package com.leclowndu93150.visualaid.client.gui;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WidgetBuilder {
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final int x;
    private final int startY;
    private final int width;
    private final Runnable rebuild;
    private int y;

    private static final int WIDGET_HEIGHT = 20;
    private static final int SPACING = 24;

    public WidgetBuilder(int x, int y, int width, Runnable rebuild) {
        this.x = x;
        this.startY = y;
        this.y = y;
        this.width = width;
        this.rebuild = rebuild;
    }

    public int getX() { return x; }
    public int getStartY() { return startY; }
    public int getWidth() { return width; }

    public WidgetBuilder toggle(String label, boolean value, Consumer<Boolean> setter) {
        String state = value ? "ON" : "OFF";
        Button btn = Button.builder(Component.literal(label + ": " + state), b -> {
            setter.accept(!value);
            rebuild.run();
        }).bounds(x, y, width, WIDGET_HEIGHT).build();
        widgets.add(btn);
        y += SPACING;
        return this;
    }

    public WidgetBuilder slider(String label, float value, float min, float max, Consumer<Float> setter) {
        VisualAidSlider slider = new VisualAidSlider(x, y, width, WIDGET_HEIGHT, label, value, min, max, setter);
        widgets.add(slider);
        y += SPACING;
        return this;
    }

    public WidgetBuilder intSlider(String label, int value, int min, int max, Consumer<Integer> setter) {
        float normalized = (value - min) / (float)(max - min);
        VisualAidSlider slider = new VisualAidSlider(x, y, width, WIDGET_HEIGHT, label, normalized, 0.0f, 1.0f, v -> {
            setter.accept(Math.round(min + v * (max - min)));
        }) {
            @Override
            protected String formatValue(float val) {
                return String.valueOf(Math.round(min + val * (max - min)));
            }
        };
        widgets.add(slider);
        y += SPACING;
        return this;
    }

    public WidgetBuilder colorPicker(String label, int color, Consumer<Integer> setter, VisualAidScreen screen) {
        if (screen == null) {
            Button btn = Button.builder(
                    Component.literal(label + ": #" + String.format("%06X", color & 0xFFFFFF)),
                    b -> {}
            ).bounds(x, y, width, WIDGET_HEIGHT).build();
            widgets.add(btn);
        } else {
            Button btn = Button.builder(
                    Component.literal(label + ": #" + String.format("%06X", color & 0xFFFFFF)),
                    b -> screen.openColorPicker(label, color, c -> {
                        setter.accept(c);
                        rebuild.run();
                    })
            ).bounds(x, y, width, WIDGET_HEIGHT)
             .tooltip(Tooltip.create(Component.literal("Click to open color picker")))
             .build();
            widgets.add(btn);
        }
        y += SPACING;
        return this;
    }

    public <E extends Enum<E>> WidgetBuilder cycle(String label, E value, E[] values, Consumer<E> setter) {
        Button btn = Button.builder(Component.literal(label + ": " + value.name()), b -> {
            int next = (value.ordinal() + 1) % values.length;
            setter.accept(values[next]);
            rebuild.run();
        }).bounds(x, y, width, WIDGET_HEIGHT).build();
        widgets.add(btn);
        y += SPACING;
        return this;
    }

    public WidgetBuilder label(String text) {
        Button btn = Button.builder(Component.literal(text), b -> {}).bounds(x, y, width, WIDGET_HEIGHT).build();
        btn.active = false;
        widgets.add(btn);
        y += SPACING;
        return this;
    }

    public List<AbstractWidget> getWidgets() {
        return widgets;
    }

    public int getY() {
        return y;
    }
}
