package com.claudeclient.module.modules;

import com.claudeclient.module.CombatTracker;
import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class ReachModule extends TextModule {
    public ReachModule() {
        super("Reach", "Distance de ta dernière attaque", false, 250, 4);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return "Reach: " + CombatTracker.reachText();
    }
}
