package com.claudeclient.module.modules;

import com.claudeclient.module.ClickTracker;
import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class CpsModule extends TextModule {
    public CpsModule() {
        super("CPS", "Clics par seconde (gauche | droit)", 4, 20);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return ClickTracker.left() + " | " + ClickTracker.right() + " CPS";
    }
}
