package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class DayModule extends TextModule {
    public DayModule() {
        super("Jour", "Compteur de jours du monde", false, 130, 68);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.world == null) return "Jour -";
        return "Jour " + (mc.world.getTimeOfDay() / 24000L);
    }
}
