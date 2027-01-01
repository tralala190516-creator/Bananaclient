package dev.bananaclient;

import net.minecraft.client.Minecraft;

/**
 * One Bananaclient feature.
 *
 * READY modules apply a real client option. Planned modules are deliberately
 * marked as unavailable until their game logic has been implemented.
 */
public final class ClientModule {
    public enum Effect {
        NONE,
        MAX_BRIGHTNESS,
        NO_VIGNETTE,
        REDUCE_DARKNESS
    }

    private final String id;
    private final String name;
    private final String category;
    private final String description;
    private final boolean implemented;
    private final Effect effect;

    private boolean enabled;
    private Double previousDouble;
    private Boolean previousBoolean;

    public ClientModule(
            String id,
            String name,
            String category,
            String description,
            boolean implemented,
            Effect effect
    ) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.implemented = implemented;
        this.effect = effect;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String category() { return category; }
    public String description() { return description; }
    public boolean isImplemented() { return implemented; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (!implemented || enabled == value) return;

        enabled = value;
        applyEffect(value);
        ModuleRegistry.save();
    }

    private void applyEffect(boolean turnOn) {
        Minecraft minecraft = Minecraft.getInstance();

        switch (effect) {
            case MAX_BRIGHTNESS -> {
                if (turnOn) {
                    previousDouble = minecraft.options.gamma().get();
                    minecraft.options.gamma().set(1.0);
                } else if (previousDouble != null) {
                    minecraft.options.gamma().set(previousDouble);
                    previousDouble = null;
                }
            }
            case NO_VIGNETTE -> {
                if (turnOn) {
                    previousBoolean = minecraft.options.vignette().get();
                    minecraft.options.vignette().set(false);
                } else if (previousBoolean != null) {
                    minecraft.options.vignette().set(previousBoolean);
                    previousBoolean = null;
                }
            }
            case REDUCE_DARKNESS -> {
                if (turnOn) {
                    previousDouble = minecraft.options.darknessEffectScale().get();
                    minecraft.options.darknessEffectScale().set(0.0);
                } else if (previousDouble != null) {
                    minecraft.options.darknessEffectScale().set(previousDouble);
                    previousDouble = null;
                }
            }
            case NONE -> {
                // Planned module: UI entry only, no game effect is claimed.
            }
        }

        minecraft.options.save();
    }

    /** Used when loading a saved enabled state after the client has started. */
    void restoreEnabled(boolean value) {
        if (!implemented || enabled == value) return;
        enabled = value;
        applyEffect(value);
    }
}
