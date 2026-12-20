package com.claudeclient.module;

import com.claudeclient.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class Module {
    private final String name;
    private final String description;
    private final boolean hud;
    private boolean enabled;
    private int x;
    private int y;

    protected Module(String name, String description, boolean enabledByDefault, boolean hud, int x, int y) {
        this.name = name;
        this.description = description;
        this.enabled = enabledByDefault;
        this.hud = hud;
        this.x = x;
        this.y = y;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isHud() { return hud; }
    public boolean isEnabled() { return enabled; }
    public int getX() { return x; }
    public int getY() { return y; }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
        ConfigManager.save();
    }

    /** Charge l'état depuis la config, sans déclencher onEnable/onDisable. */
    public void loadState(boolean enabled) {
        this.enabled = enabled;
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
    public void render(DrawContext ctx, MinecraftClient mc) {}

    public int getWidth(MinecraftClient mc) { return 0; }
    public int getHeight(MinecraftClient mc) { return 0; }
}
