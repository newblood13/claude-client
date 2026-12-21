package com.claudeclient.module;

import com.claudeclient.ConfigManager;
import com.claudeclient.setting.BoolSetting;
import com.claudeclient.setting.ChoiceSetting;
import com.claudeclient.setting.NumberSetting;
import com.claudeclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    private final Category category;
    private final boolean hud;
    private final List<Setting> settings = new ArrayList<>();
    private final NumberSetting scale;
    private boolean enabled;
    private int x;
    private int y;

    protected Module(String name, String description, Category category,
                     boolean enabledByDefault, boolean hud, int x, int y) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = enabledByDefault;
        this.hud = hud;
        this.x = x;
        this.y = y;
        this.scale = hud ? addNumber("Échelle", 1.0, 0.5, 2.0, 0.1) : null;
    }

    /* ---------- Options ---------- */

    protected BoolSetting addBool(String settingName, boolean defaultValue) {
        BoolSetting s = new BoolSetting(settingName, defaultValue);
        settings.add(s);
        return s;
    }

    protected NumberSetting addNumber(String settingName, double defaultValue, double min, double max, double step) {
        NumberSetting s = new NumberSetting(settingName, defaultValue, min, max, step);
        settings.add(s);
        return s;
    }

    protected ChoiceSetting addChoice(String settingName, String[] options, int defaultIndex) {
        ChoiceSetting s = new ChoiceSetting(settingName, options, defaultIndex);
        settings.add(s);
        return s;
    }

    public List<Setting> getSettings() {
        return settings;
    }

    /* ---------- Infos ---------- */

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isHud() { return hud; }
    public boolean isEnabled() { return enabled; }
    public int getX() { return x; }
    public int getY() { return y; }

    public double getScale() {
        return scale == null ? 1.0 : scale.get();
    }

    public void setScale(double value) {
        if (scale != null) scale.set(value);
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /* ---------- Activation ---------- */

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

    /** Faux pour la page « Options Claude » (pas d'interrupteur ON/OFF). */
    public boolean isToggleable() { return true; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
    public void render(DrawContext ctx, MinecraftClient mc) {}

    /** Dessiné à chaque image par-dessus le jeu, sans déplacement ni échelle (viseur, liste Tab...). */
    public void renderAlways(DrawContext ctx, MinecraftClient mc) {}

    /** Taille avant mise à l'échelle. */
    public int getWidth(MinecraftClient mc) { return 0; }
    public int getHeight(MinecraftClient mc) { return 0; }

    public int getScaledWidth(MinecraftClient mc) {
        return (int) Math.ceil(getWidth(mc) * getScale());
    }

    public int getScaledHeight(MinecraftClient mc) {
        return (int) Math.ceil(getHeight(mc) * getScale());
    }
}
