package dev.bananaclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Central registry for client-side modules. */
public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<>();

    private ModuleRegistry() {}

    public static void registerDefaults() {
        MODULES.clear();
        MODULES.add(new ClientModule("ESP", "Render", "Entity highlighting module (implementation pending)."));
        MODULES.add(new ClientModule("X-Ray", "Render", "Ore visibility module (implementation pending)."));
        MODULES.add(new ClientModule("Freecam", "Movement", "Detached camera module (implementation pending)."));
    }

    public static List<ClientModule> all() {
        return Collections.unmodifiableList(MODULES);
    }
}
