package dev.bananaclient;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/** Registry and persistence for Bananaclient modules. */
public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static final Path CONFIG_FILE =
            Path.of("config", "bananaclient.properties");

    private ModuleRegistry() {}

    public static void registerDefaults() {
        MODULES.clear();

        // Combat
        add("aim_assist", "Aim Assist", "Combat", "Optional aim assistance.", false);
        add("auto_clicker", "Auto Clicker", "Combat", "Automated clicking.", false);
        add("trigger_bot", "Trigger Bot", "Combat", "Attacks when a target is under the crosshair.", false);
        add("crystal_aura", "Crystal Aura", "Combat", "Crystal combat automation.", false);

        // Movement
        add("freecam", "Freecam", "Movement", "Detached camera movement. Game logic is not implemented yet.", false);
        add("flight", "Flight", "Movement", "Client movement feature. Server rules still apply.", false);
        add("speed", "Speed", "Movement", "Movement speed feature.", false);
        add("step", "Step", "Movement", "Step-height feature.", false);
        add("auto_sprint", "Auto Sprint", "Movement", "Automatically maintains sprinting.", false);

        // Render
        add("esp", "ESP", "Render", "Highlights entities through the world. Renderer is not implemented yet.", false);
        add("xray", "X-Ray", "Render", "Ore visibility feature. Renderer is not implemented yet.", false);
        add("tracers", "Tracers", "Render", "Draws lines to entities. Renderer is not implemented yet.", false);
        add("storage_esp", "Storage ESP", "Render", "Highlights nearby storage blocks.", false);
        add("fullbright", "Max Brightness", "Render", "Sets Minecraft's brightness option to its maximum.", true, ClientModule.Effect.MAX_BRIGHTNESS);
        add("no_vignette", "No Vignette", "Render", "Disables the vanilla screen vignette.", true, ClientModule.Effect.NO_VIGNETTE);
        add("no_darkness", "Reduce Darkness", "Render", "Sets the vanilla darkness-effect scale to zero.", true, ClientModule.Effect.REDUCE_DARKNESS);

        // Player
        add("auto_eat", "Auto Eat", "Player", "Automatically eats when hunger is low.", false);
        add("auto_totem", "Auto Totem", "Player", "Automatically manages the offhand totem.", false);
        add("auto_respawn", "Auto Respawn", "Player", "Automatically respawns after death.", false);
        add("anti_hunger", "Anti Hunger", "Player", "Hunger and movement optimization.", false);

        // World
        add("scaffold", "Scaffold", "World", "Places blocks beneath the player.", false);
        add("nuker", "Nuker", "World", "Breaks selected nearby blocks.", false);
        add("auto_mine", "Auto Mine", "World", "Mining automation.", false);
        add("chest_stealer", "Chest Stealer", "World", "Inventory transfer helper.", false);

        // Misc
        add("auto_reconnect", "Auto Reconnect", "Misc", "Reconnects after a disconnect.", false);
        add("auto_gg", "Auto GG", "Misc", "Sends a configurable end-of-game message.", false);
        add("anti_afk", "Anti AFK", "Misc", "Idle prevention utility.", false);
        add("better_chat", "Better Chat", "Misc", "Chat quality-of-life features.", false);

        // HUD
        add("coordinates", "Coordinates", "HUD", "Displays player coordinates on the HUD.", false);
        add("fps", "FPS", "HUD", "Displays frames per second on the HUD.", false);
        add("array_list", "ArrayList", "HUD", "Lists enabled modules on the HUD.", false);
        add("watermark", "Watermark", "HUD", "Displays the Bananaclient watermark.", false);

        // Client
        add("notifications", "Notifications", "Client", "Shows module state notifications.", false);
        add("sounds", "Toggle Sounds", "Client", "Plays a sound when modules are toggled.", false);
        add("profiles", "Profiles", "Client", "Configuration profile manager.", false);

        load();
    }

    private static void add(String id, String name, String category, String description, boolean implemented) {
        add(id, name, category, description, implemented, ClientModule.Effect.NONE);
    }

    private static void add(
            String id,
            String name,
            String category,
            String description,
            boolean implemented,
            ClientModule.Effect effect
    ) {
        MODULES.add(new ClientModule(id, name, category, description, implemented, effect));
    }

    public static ClientModule get(String id) {
        return MODULES.stream()
                .filter(module -> module.id().equalsIgnoreCase(id)
                        || module.name().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public static List<ClientModule> all() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<ClientModule> inCategory(String category) {
        return MODULES.stream()
                .filter(module -> module.category().equalsIgnoreCase(category))
                .toList();
    }

    public static long enabledCount() {
        return MODULES.stream().filter(ClientModule::isEnabled).count();
    }

    public static void save() {
        Properties properties = new Properties();
        for (ClientModule module : MODULES) {
            if (module.isImplemented()) {
                properties.setProperty("module." + module.id(), Boolean.toString(module.isEnabled()));
            }
        }

        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG_FILE)) {
                properties.store(output, "Bananaclient settings");
            }
        } catch (IOException exception) {
            BananaClient.LOGGER.error("Could not save Bananaclient configuration", exception);
        }
    }

    private static void load() {
        if (!Files.exists(CONFIG_FILE)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(CONFIG_FILE)) {
            properties.load(input);
            for (ClientModule module : MODULES) {
                if (!module.isImplemented()) continue;
                boolean enabled = Boolean.parseBoolean(
                        properties.getProperty("module." + module.id(), "false")
                );
                module.restoreEnabled(enabled);
            }
        } catch (IOException exception) {
            BananaClient.LOGGER.error("Could not load Bananaclient configuration", exception);
        }
    }

    public static void reset() {
        for (ClientModule module : MODULES) {
            if (module.isImplemented()) module.setEnabled(false);
        }
        try {
            Files.deleteIfExists(CONFIG_FILE);
        } catch (IOException exception) {
            BananaClient.LOGGER.error("Could not reset Bananaclient configuration", exception);
        }
    }
}
