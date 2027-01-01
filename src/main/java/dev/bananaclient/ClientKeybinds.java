package dev.bananaclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * Keybinds appear under Options -> Controls -> Key Binds -> Bananaclient.
 * Right Shift opens the Bananaclient GUI.
 */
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
                InputConstants.KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        toggleEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_esp",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_J,
                CATEGORY
        ));

        toggleXray = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_xray",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_X,
                CATEGORY
        ));

        toggleFreecam = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bananaclient.toggle_freecam",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_F,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new BananaclientScreen());
                }
            }

            while (toggleEsp.consumeClick()) toggleModule("ESP");
            while (toggleXray.consumeClick()) toggleModule("X-Ray");
            while (toggleFreecam.consumeClick()) toggleModule("Freecam");
        });
    }

    private static void toggleModule(String name) {
        ClientModule module = ModuleRegistry.get(name);
        if (module == null) {
            BananaClient.LOGGER.warn("Could not find module: {}", name);
            return;
        }

        module.setEnabled(!module.isEnabled());
        BananaClient.LOGGER.info("{}: {}", module.name(),
                module.isEnabled() ? "ON" : "OFF");
    }
}
