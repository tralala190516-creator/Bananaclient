package dev.bananaclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Bananaclient click GUI for Minecraft 26.2.
 * 26.2 uses GuiGraphicsExtractor and extractRenderState instead of GuiGraphics/render.
 */
public final class BananaclientScreen extends Screen {
    public BananaclientScreen() {
        super(Component.literal("Bananaclient"));
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int left = (this.width - buttonWidth) / 2;
        int top = this.height / 2 - 35;

        addModuleButton("ESP", left, top);
        addModuleButton("X-Ray", left, top + 28);
        addModuleButton("Freecam", left, top + 56);

        addRenderableWidget(Button.builder(
                Component.literal("Close"),
                button -> onClose()
        ).bounds(left, top + 94, buttonWidth, 20).build());
    }

    private void addModuleButton(String moduleName, int x, int y) {
        ClientModule module = ModuleRegistry.get(moduleName);
        if (module == null) return;

        addRenderableWidget(Button.builder(moduleLabel(module), button -> {
            module.setEnabled(!module.isEnabled());
            button.setMessage(moduleLabel(module));
        }).bounds(x, y, 220, 20).build());
    }

    private static Component moduleLabel(ClientModule module) {
        return Component.literal(
                module.name() + ": " + (module.isEnabled() ? "ON" : "OFF")
        );
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2 - 66, 0xFFFF55FF);
        graphics.centeredText(this.font,
                Component.literal("Right Shift  |  Toggle modules below"),
                this.width / 2, this.height / 2 - 51, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
