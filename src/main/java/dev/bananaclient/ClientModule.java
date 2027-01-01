package dev.bananaclient;

/** Base class for toggleable client-side features. */
public class ClientModule {
    private final String name;
    private final String category;
    private final String description;
    private boolean enabled;

    public ClientModule(String name, String category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    public String name() { return name; }
    public String category() { return category; }
    public String description() { return description; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    protected void onEnable() {}
    protected void onDisable() {}
}
