package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class FoodModule extends TextModule {
    public FoodModule() {
        super("Faim", "Faim et saturation", false, 130, 116);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.player == null) return "Faim -";
        int food = mc.player.getHungerManager().getFoodLevel();
        float sat = mc.player.getHungerManager().getSaturationLevel();
        return String.format(Locale.ROOT, "Faim %d | Sat %.1f", food, sat);
    }
}
