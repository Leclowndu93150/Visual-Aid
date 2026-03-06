package com.leclowndu93150.visualaid.client.gui;

import com.leclowndu93150.visualaid.module.AidModule;
import com.leclowndu93150.visualaid.module.CrosshairModule;
import com.leclowndu93150.visualaid.module.ModuleRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class VisualAidScreen extends Screen {
    private final @Nullable Screen parent;
    private static String lastSelectedModuleId = null;
    private AidModule selectedModule;
    private int scrollOffset = 0;
    private int contentHeight = 0;
    private final List<AbstractWidget> sidebarWidgets = new ArrayList<>();
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();

    private static final int SIDEBAR_WIDTH = 130;
    private static final int TAB_HEIGHT = 24;
    private static final int HEADER_HEIGHT = 28;
    private static final int PADDING = 10;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int CONTENT_TOP = HEADER_HEIGHT + 30;

    private static final int BG_DARK = 0xE0101018;
    private static final int SIDEBAR_BG = 0xE0181822;
    private static final int ACCENT = 0xFF4A9EFF;
    private static final int TAB_SELECTED = 0xFF2A2A3A;
    private static final int TAB_HOVER = 0xFF1E1E2E;
    private static final int DIVIDER = 0xFF333340;

    public VisualAidScreen(@Nullable Screen parent) {
        super(Component.literal("VisualAid"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<AidModule> modules = ModuleRegistry.getModules();
        if (selectedModule == null) {
            if (lastSelectedModuleId != null) {
                selectedModule = ModuleRegistry.getModule(lastSelectedModuleId);
            }
            if (selectedModule == null && !modules.isEmpty()) {
                selectedModule = modules.getFirst();
            }
        }
        rebuild();
    }

    @Override
    protected void rebuildWidgets() {
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        sidebarWidgets.clear();
        contentWidgets.clear();

        List<AidModule> modules = ModuleRegistry.getModules();
        int tabY = HEADER_HEIGHT + 4;
        for (AidModule module : modules) {
            AidModule m = module;
            String prefix = module.isEnabled() ? "[+] " : "[-] ";
            Button tabBtn = Button.builder(Component.literal(prefix + module.name()), b -> {
                selectedModule = m;
                lastSelectedModuleId = m.id();
                scrollOffset = 0;
                rebuild();
            }).bounds(4, tabY, SIDEBAR_WIDTH - 8, TAB_HEIGHT).build();
            addRenderableWidget(tabBtn);
            sidebarWidgets.add(tabBtn);
            tabY += TAB_HEIGHT + 2;
        }

        if (selectedModule != null) {
            int contentX = SIDEBAR_WIDTH + PADDING + 5;
            int contentW = this.width - SIDEBAR_WIDTH - PADDING * 2 - 10 - SCROLLBAR_WIDTH;
            int contentY = CONTENT_TOP - scrollOffset;

            WidgetBuilder builder = new WidgetBuilder(contentX, contentY, contentW, this::rebuild) {
                @Override
                public WidgetBuilder colorPicker(String label, int color, Consumer<Integer> setter, VisualAidScreen screen) {
                    return super.colorPicker(label, color, setter, VisualAidScreen.this);
                }
            };
            selectedModule.buildSettings(builder);

            contentHeight = builder.getY() - contentY;

            for (AbstractWidget w : builder.getWidgets()) {
                addRenderableWidget(w);
                contentWidgets.add(w);
            }
        }

        int viewHeight = this.height - CONTENT_TOP;
        if (contentHeight > 0 && scrollOffset > contentHeight - viewHeight) {
            scrollOffset = Math.max(0, contentHeight - viewHeight);
        }
    }

    public void openColorPicker(String label, int color, Consumer<Integer> callback) {
        if (minecraft != null) {
            minecraft.setScreen(new ColorPickerScreen(this, label, color, callback));
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (this.minecraft != null && this.minecraft.level != null) {
            graphics.fill(0, 0, this.width, this.height, BG_DARK);
        } else {
            super.renderBackground(graphics, mouseX, mouseY, delta);
            graphics.fill(0, 0, this.width, this.height, 0xC0000000);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);

        graphics.fill(0, 0, SIDEBAR_WIDTH, this.height, SIDEBAR_BG);
        graphics.fill(SIDEBAR_WIDTH, 0, SIDEBAR_WIDTH + 1, this.height, DIVIDER);

        graphics.fill(0, 0, this.width, HEADER_HEIGHT, 0xFF0C0C16);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 9, ACCENT);

        List<AidModule> modules = ModuleRegistry.getModules();
        int tabY = HEADER_HEIGHT + 4;
        for (AidModule module : modules) {
            boolean selected = module == selectedModule;
            boolean hovered = mouseX >= 0 && mouseX < SIDEBAR_WIDTH && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT;
            if (selected) {
                graphics.fill(0, tabY, SIDEBAR_WIDTH, tabY + TAB_HEIGHT, TAB_SELECTED);
                graphics.fill(0, tabY, 3, tabY + TAB_HEIGHT, ACCENT);
            } else if (hovered) {
                graphics.fill(0, tabY, SIDEBAR_WIDTH, tabY + TAB_HEIGHT, TAB_HOVER);
            }
            tabY += TAB_HEIGHT + 2;
        }

        for (AbstractWidget w : sidebarWidgets) {
            w.render(graphics, mouseX, mouseY, delta);
        }

        if (selectedModule != null) {
            int descY = HEADER_HEIGHT + 6;
            int descX = SIDEBAR_WIDTH + PADDING + 5;
            int maxWidth = this.width - descX - PADDING;
            List<FormattedCharSequence> lines = this.font.split(Component.literal(selectedModule.description()), maxWidth);
            for (FormattedCharSequence line : lines) {
                graphics.drawString(this.font, line, descX, descY, 0xFF888899);
                descY += this.font.lineHeight + 1;
            }
        }

        graphics.enableScissor(SIDEBAR_WIDTH + 1, CONTENT_TOP, this.width, this.height);
        for (AbstractWidget w : contentWidgets) {
            w.render(graphics, mouseX, mouseY, delta);
        }
        graphics.disableScissor();

        renderScrollbar(graphics);

        if (selectedModule instanceof CrosshairModule cm && cm.isEnabled()) {
            cm.renderPreview(graphics, this.width - 40, this.height - 40);
        }
    }

    private void renderScrollbar(GuiGraphics graphics) {
        int viewHeight = this.height - CONTENT_TOP;
        if (contentHeight <= viewHeight || contentHeight <= 0) return;

        int scrollbarX = this.width - SCROLLBAR_WIDTH - 2;

        graphics.fill(scrollbarX, CONTENT_TOP, scrollbarX + SCROLLBAR_WIDTH, CONTENT_TOP + viewHeight, 0x40FFFFFF);

        int thumbHeight = Math.max(20, (int)((float) viewHeight / contentHeight * viewHeight));
        int maxScroll = contentHeight - viewHeight;
        int thumbY = CONTENT_TOP + (int)((float) scrollOffset / maxScroll * (viewHeight - thumbHeight));

        graphics.fill(scrollbarX, thumbY, scrollbarX + SCROLLBAR_WIDTH, thumbY + thumbHeight, 0xAAFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double hAmount, double vAmount) {
        if (mouseX > SIDEBAR_WIDTH) {
            int viewHeight = this.height - CONTENT_TOP;
            int maxScroll = Math.max(0, contentHeight - viewHeight);
            scrollOffset = Math.clamp(scrollOffset - (int)(vAmount * 20), 0, maxScroll);
            rebuild();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, hAmount, vAmount);
    }

    @Override
    public void onClose() {
        ModuleRegistry.save();
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
