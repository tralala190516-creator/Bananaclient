package dev.bananaclient;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Bananaclient Click GUI: category navigation, module list, module details,
 * keybind reference, and configuration controls.
 */
public final class BananaclientScreen extends Screen {
    private static final String[] CATEGORIES = {
            "Combat", "Movement", "Render", "Player",
            "World", "Misc", "HUD", "Client", "Keybinds", "Config"
    };
    private static final int PAGE_SIZE = 6;

    private String selectedCategory = "Render";
    private ClientModule selectedModule;
    private int page;

    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;
    private int contentX;
    private int contentWidth;

    public BananaclientScreen() {
        super(Component.literal("Bananaclient"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(680, this.width - 24);
        panelHeight = Math.min(420, this.height - 24);
        panelX = (this.width - panelWidth) / 2;
        panelY = (this.height - panelHeight) / 2;
        contentX = panelX + 154;
        contentWidth = panelWidth - 170;

        addRenderableWidget(Button.builder(Component.literal("X"), button -> onClose())
                .bounds(panelX + panelWidth - 34, panelY + 10, 22, 20).build());

        if (selectedModule != null) {
            buildDetailsView();
            return;
        }

        int categoryY = panelY + 58;
        for (String category : CATEGORIES) {
            final String target = category;
            addRenderableWidget(Button.builder(
                    Component.literal((selectedCategory.equals(category) ? "›  " : "   ") + category),
                    button -> {
                        selectedCategory = target;
                        page = 0;
                        rebuildWidgets();
                    }
            ).bounds(panelX + 10, categoryY, 128, 21).build());
            categoryY += 24;
        }

        if (selectedCategory.equals("Keybinds")) {
            buildKeybindView();
        } else if (selectedCategory.equals("Config")) {
            buildConfigView();
        } else {
            buildModuleList();
        }
    }

    private void buildModuleList() {
        List<ClientModule> modules = ModuleRegistry.inCategory(selectedCategory);
        int pageCount = Math.max(1, (modules.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pageCount - 1));

        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, modules.size());
        int rowY = panelY + 91;

        for (int index = start; index < end; index++) {
            ClientModule module = modules.get(index);
            int y = rowY + (index - start) * 43;

            String toggleLabel = module.isImplemented()
                    ? (module.isEnabled() ? "ON" : "OFF")
                    : "WIP";

            addRenderableWidget(Button.builder(Component.literal(toggleLabel), button -> {
                if (module.isImplemented()) {
                    module.setEnabled(!module.isEnabled());
                    button.setMessage(Component.literal(module.isEnabled() ? "ON" : "OFF"));
                } else {
                    selectedModule = module;
                    rebuildWidgets();
                }
            }).bounds(contentX + contentWidth - 116, y + 3, 48, 20).build());

            addRenderableWidget(Button.builder(Component.literal("Details"), button -> {
                selectedModule = module;
                rebuildWidgets();
            }).bounds(contentX + contentWidth - 62, y + 3, 60, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("<"), button -> {
            page = Math.max(0, page - 1);
            rebuildWidgets();
        }).bounds(contentX + contentWidth - 104, panelY + panelHeight - 34, 28, 20).build());

        addRenderableWidget(Button.builder(Component.literal(">"), button -> {
            page = Math.min(pageCount - 1, page + 1);
            rebuildWidgets();
        }).bounds(contentX + contentWidth - 34, panelY + panelHeight - 34, 28, 20).build());
    }

    private void buildDetailsView() {
        addRenderableWidget(Button.builder(Component.literal("< Back"), button -> {
            selectedModule = null;
            rebuildWidgets();
        }).bounds(contentX, panelY + panelHeight - 34, 74, 20).build());

        if (selectedModule.isImplemented()) {
            addRenderableWidget(Button.builder(
                    Component.literal(selectedModule.isEnabled() ? "Turn OFF" : "Turn ON"),
                    button -> {
                        selectedModule.setEnabled(!selectedModule.isEnabled());
                        rebuildWidgets();
                    }
            ).bounds(contentX + contentWidth - 106, panelY + 116, 100, 22).build());
        }
    }

    private void buildKeybindView() {
        addRenderableWidget(Button.builder(Component.literal("Open Minecraft Controls"), button -> {
            // Key mappings are managed by Minecraft's Controls screen.
            BananaClient.LOGGER.info("Open Options > Controls > Key Binds > Bananaclient to edit keys.");
        }).bounds(contentX, panelY + 272, 190, 22).build());
    }

    private void buildConfigView() {
        addRenderableWidget(Button.builder(Component.literal("Save Config"), button -> {
            ModuleRegistry.save();
            BananaClient.LOGGER.info("Bananaclient config saved.");
        }).bounds(contentX, panelY + 104, 150, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Reset Config"), button -> {
            ModuleRegistry.reset();
            rebuildWidgets();
        }).bounds(contentX, panelY + 134, 150, 22).build());
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        graphics.fill(0, 0, this.width, this.height, 0x99000000);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xF012151D);
        graphics.fill(panelX, panelY, panelX + panelWidth, panelY + 39, 0xFF202633);
        graphics.fill(panelX + 1, panelY + 40, panelX + 143, panelY + panelHeight - 1, 0xFF171B24);
        graphics.fill(panelX + 146, panelY + 48, panelX + panelWidth - 10, panelY + panelHeight - 10, 0xCC0D1118);

        graphics.fill(panelX, panelY + 38, panelX + panelWidth, panelY + 40, 0xFFFFC233);

        graphics.text(this.font, Component.literal("BANANACLIENT"), panelX + 14, panelY + 10, 0xFFFFD34D);
        graphics.text(this.font, Component.literal("FABRIC  •  26.2  •  v0.2.0"), panelX + 150, panelY + 13, 0xFFB5BBC8);
        graphics.text(this.font, Component.literal("ACTIVE  " + ModuleRegistry.enabledCount()), panelX + panelWidth - 125, panelY + 13, 0xFF8DE0A0);

        graphics.text(this.font, Component.literal("CATEGORIES"), panelX + 15, panelY + 46, 0xFF858FA0);

        if (selectedModule != null) {
            drawDetails(graphics);
        } else if (selectedCategory.equals("Keybinds")) {
            drawKeybinds(graphics);
        } else if (selectedCategory.equals("Config")) {
            drawConfig(graphics);
        } else {
            drawModules(graphics);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawModules(GuiGraphicsExtractor graphics) {
        List<ClientModule> modules = ModuleRegistry.inCategory(selectedCategory);
        int pageCount = Math.max(1, (modules.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, modules.size());

        graphics.text(this.font, Component.literal(selectedCategory.toUpperCase()), contentX, panelY + 55, 0xFFFFD34D);
        graphics.text(this.font,
                Component.literal(modules.size() + " modules  •  page " + (page + 1) + "/" + pageCount),
                contentX, panelY + 70, 0xFF9AA4B3);

        for (int index = start; index < end; index++) {
            ClientModule module = modules.get(index);
            int y = panelY + 88 + (index - start) * 43;

            graphics.fill(contentX - 5, y, panelX + panelWidth - 15, y + 36, 0xFF202733);
            graphics.fill(contentX - 5, y, contentX - 2, y + 36,
                    module.isImplemented() ? (module.isEnabled() ? 0xFF64D98A : 0xFF667181) : 0xFFFFC233);

            graphics.text(this.font, Component.literal(module.name()), contentX + 5, y + 5, 0xFFFFFFFF);
            graphics.text(this.font, Component.literal(module.description()), contentX + 5, y + 19, 0xFFADB6C4);

            graphics.text(this.font,
                    Component.literal(module.isImplemented() ? "READY" : "PLANNED"),
                    contentX + contentWidth - 176, y + 12,
                    module.isImplemented() ? 0xFF8DE0A0 : 0xFFFFC66D);
        }

        if (modules.isEmpty()) {
            graphics.text(this.font, Component.literal("No modules in this category yet."),
                    contentX, panelY + 110, 0xFFB5BBC8);
        }

        graphics.text(this.font,
                Component.literal("Modules marked PLANNED are listed in the GUI but their gameplay code is not ready."),
                contentX, panelY + panelHeight - 52, 0xFF8792A2);
    }

    private void drawDetails(GuiGraphicsExtractor graphics) {
        ClientModule module = selectedModule;
        graphics.text(this.font, Component.literal("MODULE DETAILS"), contentX, panelY + 55, 0xFFFFD34D);
        graphics.text(this.font, Component.literal(module.name()), contentX, panelY + 88, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal(module.category()), contentX, panelY + 106, 0xFF9AA4B3);
        graphics.text(this.font, Component.literal(module.description()), contentX, panelY + 142, 0xFFE0E5EC);

        if (module.isImplemented()) {
            graphics.text(this.font,
                    Component.literal("Status: READY  •  " + (module.isEnabled() ? "ENABLED" : "DISABLED")),
                    contentX, panelY + 178, 0xFF8DE0A0);
            graphics.text(this.font, Component.literal("This module changes a real Minecraft client option."),
                    contentX, panelY + 198, 0xFFADB6C4);
        } else {
            graphics.text(this.font, Component.literal("Status: PLANNED / NOT IMPLEMENTED"),
                    contentX, panelY + 178, 0xFFFFC66D);
            graphics.text(this.font, Component.literal("This entry is only a placeholder. It does not change gameplay yet."),
                    contentX, panelY + 198, 0xFFADB6C4);
        }
    }

    private void drawKeybinds(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, Component.literal("KEYBINDS"), contentX, panelY + 55, 0xFFFFD34D);
        graphics.text(this.font, Component.literal("Open Click GUI"), contentX, panelY + 100, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("RIGHT SHIFT"), contentX + 210, panelY + 100, 0xFF8DE0A0);
        graphics.text(this.font, Component.literal("Toggle ESP"), contentX, panelY + 128, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("J"), contentX + 210, panelY + 128, 0xFF8DE0A0);
        graphics.text(this.font, Component.literal("Toggle X-Ray"), contentX, panelY + 156, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("X"), contentX + 210, panelY + 156, 0xFF8DE0A0);
        graphics.text(this.font, Component.literal("Toggle Freecam"), contentX, panelY + 184, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("F"), contentX + 210, panelY + 184, 0xFF8DE0A0);
        graphics.text(this.font, Component.literal("Change these in Options > Controls > Key Binds > Bananaclient."),
                contentX, panelY + 232, 0xFFADB6C4);
    }

    private void drawConfig(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, Component.literal("CONFIGURATION"), contentX, panelY + 55, 0xFFFFD34D);
        graphics.text(this.font, Component.literal("Enabled modules are saved to config/bananaclient.properties."),
                contentX, panelY + 88, 0xFFE0E5EC);
        graphics.text(this.font, Component.literal("Save Config writes the current enabled states."),
                contentX, panelY + 174, 0xFFADB6C4);
        graphics.text(this.font, Component.literal("Reset Config disables implemented modules and removes the file."),
                contentX, panelY + 194, 0xFFADB6C4);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
