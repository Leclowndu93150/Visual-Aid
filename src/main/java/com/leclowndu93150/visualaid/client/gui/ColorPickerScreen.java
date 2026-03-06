package com.leclowndu93150.visualaid.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public class ColorPickerScreen extends Screen {
    private final Screen parent;
    private int currentColor;
    private final Consumer<Integer> callback;

    private EditBox hexInput;
    private float hue = 0f;
    private float saturation = 1f;
    private float bright = 1f;
    private boolean draggingPalette = false;
    private boolean draggingHue = false;

    private static final int PALETTE_SIZE = 128;
    private static final int HUE_BAR_WIDTH = 20;
    private static final int GAP = 8;
    private static final int PRESET_COL_SIZE = 18;

    private static final int[] PRESETS = {
        0xFF0000, 0x00FF00, 0x0000FF, 0xFFFF00, 0xFF00FF, 0x00FFFF,
        0xFFFFFF, 0x000000, 0xFF8800, 0x88FF00, 0x0088FF, 0xFF0088
    };

    private DynamicTexture paletteTexture;
    private DynamicTexture hueTexture;
    private Identifier paletteTextureId;
    private Identifier hueTextureId;
    private float cachedHue = -1f;

    public ColorPickerScreen(Screen parent, String label, int color, Consumer<Integer> callback) {
        super(Component.literal("Color: " + label));
        this.parent = parent;
        this.currentColor = color & 0xFFFFFF;
        this.callback = callback;
        fromRGB(currentColor);
    }

    @Override
    protected void init() {
        int startY = 30;
        int paletteX = getPaletteX();
        int hueBarX = paletteX + PALETTE_SIZE + GAP;
        int rightPanelX = hueBarX + HUE_BAR_WIDTH + GAP + 4;

        hexInput = new EditBox(this.font, rightPanelX, startY + 30, 70, 18, Component.literal("Hex"));
        hexInput.setMaxLength(6);
        hexInput.setValue(String.format("%06X", currentColor & 0xFFFFFF));
        hexInput.setResponder(s -> {
            try {
                currentColor = Integer.parseInt(s, 16) & 0xFFFFFF;
                fromRGB(currentColor);
            } catch (NumberFormatException ignored) {}
        });
        addRenderableWidget(hexInput);

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            callback.accept(currentColor);
            onClose();
        }).bounds(rightPanelX, startY + 54, 70, 20).build());

        int presetStartY = startY + 82;
        int col = 0;
        int row = 0;
        for (int preset : PRESETS) {
            int pc = preset;
            int px = rightPanelX + col * PRESET_COL_SIZE;
            int py = presetStartY + row * PRESET_COL_SIZE;
            addRenderableWidget(Button.builder(Component.literal(""), b -> {
                currentColor = pc;
                fromRGB(currentColor);
                hexInput.setValue(String.format("%06X", currentColor & 0xFFFFFF));
            }).bounds(px, py, 16, 16).build());
            col++;
            if (col >= 4) {
                col = 0;
                row++;
            }
        }

        if (paletteTexture == null) {
            paletteTexture = new DynamicTexture("visualaid_palette", PALETTE_SIZE, PALETTE_SIZE, false);
            paletteTextureId = Identifier.fromNamespaceAndPath("visualaid", "dynamic/palette");
            minecraft.getTextureManager().register(paletteTextureId, paletteTexture);
        }
        if (hueTexture == null) {
            NativeImage hueImage = new NativeImage(1, PALETTE_SIZE, false);
            for (int py = 0; py < PALETTE_SIZE; py++) {
                float h = py / (float) PALETTE_SIZE;
                hueImage.setPixel(0, py, 0xFF000000 | hsbToRgb(h, 1.0f, 1.0f));
            }
            hueTexture = new DynamicTexture(() -> "visualaid_hue", hueImage);
            hueTextureId = Identifier.fromNamespaceAndPath("visualaid", "dynamic/hue");
            minecraft.getTextureManager().register(hueTextureId, hueTexture);
        }
        rebuildPaletteTexture();
    }

    private int getPaletteX() {
        int totalWidth = PALETTE_SIZE + GAP + HUE_BAR_WIDTH + GAP + 4 + 4 * PRESET_COL_SIZE;
        return (this.width - totalWidth) / 2;
    }

    private void rebuildPaletteTexture() {
        if (cachedHue == hue) return;
        cachedHue = hue;
        NativeImage pixels = paletteTexture.getPixels();
        if (pixels == null) return;
        for (int px = 0; px < PALETTE_SIZE; px++) {
            for (int py = 0; py < PALETTE_SIZE; py++) {
                float s = px / (float) PALETTE_SIZE;
                float b = 1.0f - py / (float) PALETTE_SIZE;
                pixels.setPixel(px, py, 0xFF000000 | hsbToRgb(hue, s, b));
            }
        }
        paletteTexture.upload();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (this.minecraft != null && this.minecraft.level != null) {
            graphics.fill(0, 0, this.width, this.height, 0xE0101018);
        } else {
            super.renderBackground(graphics, mouseX, mouseY, delta);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        int startY = 30;
        int paletteX = getPaletteX();
        int hueBarX = paletteX + PALETTE_SIZE + GAP;
        int rightPanelX = hueBarX + HUE_BAR_WIDTH + GAP + 4;

        rebuildPaletteTexture();

        graphics.blit(RenderPipelines.GUI_TEXTURED, paletteTextureId,
                paletteX, startY, 0, 0, PALETTE_SIZE, PALETTE_SIZE, PALETTE_SIZE, PALETTE_SIZE);

        int selX = paletteX + (int)(saturation * PALETTE_SIZE);
        int selY = startY + (int)((1 - bright) * PALETTE_SIZE);
        graphics.fill(selX - 2, selY - 2, selX + 3, selY + 3, 0xFFFFFFFF);
        graphics.fill(selX - 1, selY - 1, selX + 2, selY + 2, 0xFF000000 | currentColor);

        graphics.blit(RenderPipelines.GUI_TEXTURED, hueTextureId,
                hueBarX, startY, 0, 0, HUE_BAR_WIDTH, PALETTE_SIZE, 1, PALETTE_SIZE);

        int hueY = startY + (int)(hue * PALETTE_SIZE);
        graphics.fill(hueBarX - 1, hueY - 1, hueBarX + HUE_BAR_WIDTH + 1, hueY + 2, 0xFFFFFFFF);

        graphics.fill(rightPanelX - 1, startY - 1, rightPanelX + 25, startY + 25, 0xFFFFFFFF);
        graphics.fill(rightPanelX, startY, rightPanelX + 24, startY + 24, 0xFF000000 | currentColor);

        int presetStartY = startY + 82;
        int col = 0;
        int row = 0;
        for (int preset : PRESETS) {
            int px = rightPanelX + col * PRESET_COL_SIZE;
            int py = presetStartY + row * PRESET_COL_SIZE;
            graphics.fill(px + 1, py + 1, px + 15, py + 15, 0xFF000000 | preset);
            col++;
            if (col >= 4) {
                col = 0;
                row++;
            }
        }

        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFE0E0E0);

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        int startY = 30;
        int paletteX = getPaletteX();
        int hueBarX = paletteX + PALETTE_SIZE + GAP;

        if (mx >= paletteX && mx < paletteX + PALETTE_SIZE && my >= startY && my < startY + PALETTE_SIZE) {
            draggingPalette = true;
            updateFromPalette(mx, my, paletteX, startY);
            return true;
        }
        if (mx >= hueBarX && mx < hueBarX + HUE_BAR_WIDTH && my >= startY && my < startY + PALETTE_SIZE) {
            draggingHue = true;
            updateFromHueBar(my, startY);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        double mx = event.x();
        double my = event.y();
        int startY = 30;
        int paletteX = getPaletteX();

        if (draggingPalette) {
            updateFromPalette(mx, my, paletteX, startY);
            return true;
        }
        if (draggingHue) {
            updateFromHueBar(my, startY);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingPalette = false;
        draggingHue = false;
        return super.mouseReleased(event);
    }

    private void updateFromPalette(double mx, double my, int paletteX, int startY) {
        saturation = (float) Math.clamp((mx - paletteX) / PALETTE_SIZE, 0, 1);
        bright = 1.0f - (float) Math.clamp((my - startY) / PALETTE_SIZE, 0, 1);
        syncColor();
    }

    private void updateFromHueBar(double my, int startY) {
        hue = (float) Math.clamp((my - startY) / PALETTE_SIZE, 0, 1);
        syncColor();
    }

    private void syncColor() {
        currentColor = hsbToRgb(hue, saturation, bright);
        if (hexInput != null) {
            hexInput.setValue(String.format("%06X", currentColor));
        }
    }

    private void fromRGB(int rgb) {
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;

        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;

        bright = max;
        saturation = max == 0 ? 0 : delta / max;

        if (delta == 0) {
            hue = 0;
        } else if (max == r) {
            hue = ((g - b) / delta % 6) / 6f;
        } else if (max == g) {
            hue = ((b - r) / delta + 2) / 6f;
        } else {
            hue = ((r - g) / delta + 4) / 6f;
        }
        if (hue < 0) hue += 1f;
    }

    private static int hsbToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1 - Math.abs((h * 6) % 2 - 1));
        float m = v - c;
        float r, g, b;
        int sector = (int)(h * 6) % 6;
        switch (sector) {
            case 0 -> { r = c; g = x; b = 0; }
            case 1 -> { r = x; g = c; b = 0; }
            case 2 -> { r = 0; g = c; b = x; }
            case 3 -> { r = 0; g = x; b = c; }
            case 4 -> { r = x; g = 0; b = c; }
            default -> { r = c; g = 0; b = x; }
        }
        int ri = (int)((r + m) * 255);
        int gi = (int)((g + m) * 255);
        int bi = (int)((b + m) * 255);
        return (ri << 16) | (gi << 8) | bi;
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void removed() {
        if (paletteTextureId != null && minecraft != null) {
            minecraft.getTextureManager().release(paletteTextureId);
        }
        if (hueTextureId != null && minecraft != null) {
            minecraft.getTextureManager().release(hueTextureId);
        }
        paletteTexture = null;
        hueTexture = null;
    }
}
