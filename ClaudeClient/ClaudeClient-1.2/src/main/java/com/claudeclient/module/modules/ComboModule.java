package com.claudeclient.module.modules;

import com.claudeclient.module.CombatTracker;
import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class ComboModule extends TextModule {
    public ComboModule() {
        super("Combo", "Coups enchaînés sans être touché", false, 250, 20);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return "Combo: " + CombatTracker.combo();
    }
}
