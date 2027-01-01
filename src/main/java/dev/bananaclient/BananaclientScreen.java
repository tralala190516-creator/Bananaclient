package dev.bananaclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Small starter click-GUI for toggling the registered modules. */
public final class BananaclientScreen extends Screen {
    public BananaclientScreen() {
        super(Component.literal("Bananaclient"));
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int left = (this.width - buttonWidth) / 2;
        int top = this.height / 2 - 45;

        addModuleButton("ESP", left, top);
        addModuleButton("X-Ray", left, top + 28);
        addModuleButton("Freecam", left, top + 56);

        addRenderableWidget(Button.builder(
                Component.literal("Close"),
                button -> onClose()
        ).bounds(left, top + 96, buttonWidth, 20).build());
    }

    private void addModuleButton(String moduleName, int x, int y) {
        ClientModule module = ModuleRegistry.get(moduleName);
        if (module == null) return;

        Button button = Button.builder(moduleLabel(module), pressed -> {
            module.setEnabled(!module.isEnabled());
            pressed.setMessage(moduleLabel(module));
        }).bounds(x, y, 220, 20).build();

        addRenderableWidget(button);
    }

    private static Component moduleLabel(ClientModule module) {
        return Component.literal(
                module.name() + ": " + (module.isEnabled() ? "ON" : "OFF")
        );
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 78, 0xFFFF55);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
