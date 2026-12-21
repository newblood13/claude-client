package com.claudeclient.module.modules;

import com.claudeclient.module.ClickTracker;
import com.claudeclient.module.TextModule;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;

public class CpsModule extends TextModule {
    private final BoolSetting showRight = addBool("Afficher le clic droit", true);

    public CpsModule() {
        super("CPS", "Clics par seconde (gauche | droit)", 4, 20);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (showRight.get()) return ClickTracker.left() + " | " + ClickTracker.right() + " CPS";
        return ClickTracker.left() + " CPS";
    }
}
