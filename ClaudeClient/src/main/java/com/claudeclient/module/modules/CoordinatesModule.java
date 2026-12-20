package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public class CoordinatesModule extends TextModule {
    public CoordinatesModule() {
        super("Coordonnees", "Affiche X / Y / Z", 4, 52);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.player == null) return "XYZ: -";
        int x = MathHelper.floor(mc.player.getX());
        int y = MathHelper.floor(mc.player.getY());
        int z = MathHelper.floor(mc.player.getZ());
        return "XYZ: " + x + " / " + y + " / " + z;
    }
}
