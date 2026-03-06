package com.leclowndu93150.visualaid.module;

import com.google.gson.JsonObject;
import com.leclowndu93150.visualaid.client.gui.WidgetBuilder;
import net.minecraft.client.gui.GuiGraphics;

public class CrosshairModule implements AidModule {
    public boolean enabled = false;
    public int color = 0xFF00FF00;
    public int alpha = 255;
    public int size = 5;
    public int thickness = 2;
    public int gap = 3;
    public CrosshairShape shape = CrosshairShape.CROSS;
    public boolean centerDot = false;
    public int dotSize = 1;
    public boolean outline = true;
    public int outlineColor = 0xFF000000;
    public int outlineThickness = 1;
    public boolean tStyle = false;
    public boolean topLine = true;

    @Override
    public String id() { return "crosshair"; }

    @Override
    public String name() { return "Crosshair"; }

    @Override
    public String description() { return "CS2-style crosshair with outline, gap, T-shape, alpha, and per-arm control"; }

    @Override
    public boolean isEnabled() { return enabled; }

    @Override
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    @Override
    public void buildSettings(WidgetBuilder builder) {
        builder.toggle("Enabled", enabled, v -> { enabled = v; ModuleRegistry.save(); })
               .cycle("Shape", shape, CrosshairShape.values(), v -> { shape = v; ModuleRegistry.save(); })
               .colorPicker("Color", color & 0xFFFFFF, v -> { color = packColor(v); ModuleRegistry.save(); }, null)
               .intSlider("Alpha", alpha, 0, 255, v -> { alpha = v; color = packColor(color & 0xFFFFFF); ModuleRegistry.save(); })
               .intSlider("Size (arm length)", size, 1, 30, v -> { size = v; ModuleRegistry.save(); })
               .intSlider("Thickness", thickness, 1, 6, v -> { thickness = v; ModuleRegistry.save(); })
               .intSlider("Gap", gap, 0, 20, v -> { gap = v; ModuleRegistry.save(); })
               .toggle("Center Dot", centerDot, v -> { centerDot = v; ModuleRegistry.save(); })
               .intSlider("Dot Size", dotSize, 1, 4, v -> { dotSize = v; ModuleRegistry.save(); })
               .toggle("Outline", outline, v -> { outline = v; ModuleRegistry.save(); })
               .colorPicker("Outline Color", outlineColor & 0xFFFFFF, v -> { outlineColor = 0xFF000000 | v; ModuleRegistry.save(); }, null)
               .intSlider("Outline Thickness", outlineThickness, 1, 3, v -> { outlineThickness = v; ModuleRegistry.save(); })
               .toggle("T-Style (no top)", tStyle, v -> { tStyle = v; ModuleRegistry.save(); })
               .toggle("Show Top Line", topLine, v -> { topLine = v; ModuleRegistry.save(); });
    }

    private int packColor(int rgb) {
        return (alpha << 24) | (rgb & 0xFFFFFF);
    }

    private int getColor() {
        return (alpha << 24) | (color & 0xFFFFFF);
    }

    public void renderCrosshair(GuiGraphics g, int cx, int cy) {
        if (!enabled) return;
        int col = getColor();
        int oc = outlineColor;
        int ot = outlineThickness;

        switch (shape) {
            case CROSS -> renderCross(g, cx, cy, col, oc, ot);
            case DOT -> renderDotShape(g, cx, cy, col, oc, ot);
            case CIRCLE -> renderCircle(g, cx, cy, col, oc, ot);
            case DIAMOND -> renderDiamond(g, cx, cy, col, oc, ot);
            case ARROW -> renderArrow(g, cx, cy, col, oc, ot);
        }

        if (centerDot) {
            int ds = dotSize;
            if (outline) {
                g.fill(cx - ds - ot, cy - ds - ot, cx + ds + 1 + ot, cy + ds + 1 + ot, oc);
            }
            g.fill(cx - ds, cy - ds, cx + ds + 1, cy + ds + 1, col);
        }
    }

    private void renderCross(GuiGraphics g, int cx, int cy, int col, int oc, int ot) {
        int ht = thickness / 2;
        int armLen = size;

        if (!tStyle && topLine) {
            drawArm(g, cx - ht, cy - gap - armLen, cx + ht + 1, cy - gap, col, oc, ot);
        }
        drawArm(g, cx - ht, cy + gap + 1, cx + ht + 1, cy + gap + 1 + armLen, col, oc, ot);
        drawArm(g, cx - gap - armLen, cy - ht, cx - gap, cy + ht + 1, col, oc, ot);
        drawArm(g, cx + gap + 1, cy - ht, cx + gap + 1 + armLen, cy + ht + 1, col, oc, ot);
    }

    private void renderDotShape(GuiGraphics g, int cx, int cy, int col, int oc, int ot) {
        int ds = thickness + 1;
        if (outline) {
            g.fill(cx - ds - ot, cy - ds - ot, cx + ds + 1 + ot, cy + ds + 1 + ot, oc);
        }
        g.fill(cx - ds, cy - ds, cx + ds + 1, cy + ds + 1, col);
    }

    private void renderCircle(GuiGraphics g, int cx, int cy, int col, int oc, int ot) {
        int r = size + gap;
        for (int angle = 0; angle < 360; angle += 3) {
            double rad = Math.toRadians(angle);
            int px = cx + (int)(Math.cos(rad) * r);
            int py = cy + (int)(Math.sin(rad) * r);
            if (outline) {
                g.fill(px - ot, py - ot, px + thickness + ot, py + thickness + ot, oc);
            }
            g.fill(px, py, px + thickness, py + thickness, col);
        }
    }

    private void renderDiamond(GuiGraphics g, int cx, int cy, int col, int oc, int ot) {
        int r = size + gap;
        int[][] points = {
            {cx, cy - r}, {cx + r, cy}, {cx, cy + r}, {cx - r, cy}
        };
        for (int i = 0; i < 4; i++) {
            int x0 = points[i][0], y0 = points[i][1];
            int x1 = points[(i + 1) % 4][0], y1 = points[(i + 1) % 4][1];
            int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
            for (int s = 0; s <= steps; s++) {
                int px = x0 + (x1 - x0) * s / Math.max(steps, 1);
                int py = y0 + (y1 - y0) * s / Math.max(steps, 1);
                if (outline) {
                    g.fill(px - ot, py - ot, px + thickness + ot, py + thickness + ot, oc);
                }
                g.fill(px, py, px + thickness, py + thickness, col);
            }
        }
    }

    private void renderArrow(GuiGraphics g, int cx, int cy, int col, int oc, int ot) {
        int ht = thickness / 2;
        int armLen = size;
        drawArm(g, cx - ht, cy - gap - armLen, cx + ht + 1, cy - gap, col, oc, ot);
        int wingLen = armLen / 2;
        for (int i = 0; i <= wingLen; i++) {
            int wy = cy - gap - armLen + i;
            int lx = cx - i - 1;
            int rx = cx + i + 1;
            if (outline) {
                g.fill(lx - ot, wy - ot, lx + thickness + ot, wy + thickness + ot, oc);
                g.fill(rx - ot, wy - ot, rx + thickness + ot, wy + thickness + ot, oc);
            }
            g.fill(lx, wy, lx + thickness, wy + thickness, col);
            g.fill(rx, wy, rx + thickness, wy + thickness, col);
        }
    }

    private void drawArm(GuiGraphics g, int x0, int y0, int x1, int y1, int col, int oc, int ot) {
        if (outline) {
            g.fill(x0 - ot, y0 - ot, x1 + ot, y1 + ot, oc);
        }
        g.fill(x0, y0, x1, y1, col);
    }

    public void renderPreview(GuiGraphics g, int cx, int cy) {
        g.fill(cx - 30, cy - 30, cx + 30, cy + 30, 0x80000000);
        renderCrosshair(g, cx, cy);
    }

    @Override
    public JsonObject serialize() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("color", color);
        json.addProperty("alpha", alpha);
        json.addProperty("size", size);
        json.addProperty("thickness", thickness);
        json.addProperty("gap", gap);
        json.addProperty("shape", shape.name());
        json.addProperty("centerDot", centerDot);
        json.addProperty("dotSize", dotSize);
        json.addProperty("outline", outline);
        json.addProperty("outlineColor", outlineColor);
        json.addProperty("outlineThickness", outlineThickness);
        json.addProperty("tStyle", tStyle);
        json.addProperty("topLine", topLine);
        return json;
    }

    @Override
    public void deserialize(JsonObject json) {
        enabled = json.has("enabled") && json.get("enabled").getAsBoolean();
        if (json.has("color")) color = json.get("color").getAsInt();
        if (json.has("alpha")) alpha = json.get("alpha").getAsInt();
        if (json.has("size")) size = json.get("size").getAsInt();
        if (json.has("thickness")) thickness = json.get("thickness").getAsInt();
        if (json.has("gap")) gap = json.get("gap").getAsInt();
        if (json.has("shape")) {
            try { shape = CrosshairShape.valueOf(json.get("shape").getAsString()); } catch (Exception ignored) {}
        }
        if (json.has("centerDot")) centerDot = json.get("centerDot").getAsBoolean();
        if (json.has("dotSize")) dotSize = json.get("dotSize").getAsInt();
        if (json.has("outline")) outline = json.get("outline").getAsBoolean();
        if (json.has("outlineColor")) outlineColor = json.get("outlineColor").getAsInt();
        if (json.has("outlineThickness")) outlineThickness = json.get("outlineThickness").getAsInt();
        if (json.has("tStyle")) tStyle = json.get("tStyle").getAsBoolean();
        if (json.has("topLine")) topLine = json.get("topLine").getAsBoolean();
    }

    public enum CrosshairShape {
        CROSS, DOT, CIRCLE, DIAMOND, ARROW
    }
}
