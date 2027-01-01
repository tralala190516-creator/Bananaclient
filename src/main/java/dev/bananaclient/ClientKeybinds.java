package dev.bananaclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** Keybinds for the Bananaclient Click GUI and quick module toggles. */
public final class ClientKeybinds {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath(BananaClient.MOD_ID, "main")
            );

    private static KeyMapping openGui;
    private static KeyMapping toggleEsp;
    private static KeyMapping toggleXray;
    private static KeyMapping toggleFreecam;

    private ClientKeybinds() {}

    public static void register() {
        openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        toggleEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_esp",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                CATEGORY
        ));

        toggleXray = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_xray",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                CATEGORY
        ));

        toggleFreecam = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_freecam",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new BananaclientScreen());
                }
            }

            while (toggleEsp.consumeClick()) toggleModule("esp");
            while (toggleXray.consumeClick()) toggleModule("xray");
            while (toggleFreecam.consumeClick()) toggleModule("freecam");
        });
    }

    private static void toggleModule(String id) {
        ClientModule module = ModuleRegistry.get(id);
        if (module == null) return;

        if (!module.isImplemented()) {
            BananaClient.LOGGER.info("{} is listed as planned; its gameplay implementation is not ready yet.", module.name());
            return;
        }

        module.setEnabled(!module.isEnabled());
    }
}
