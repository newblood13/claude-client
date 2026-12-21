package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

import java.util.Locale;

public class CoordinatesModule extends TextModule {
    private final BoolSetting decimals = addBool("Afficher les décimales", false);

    public CoordinatesModule() {
        super("Coordonnées", "Affiche X / Y / Z", 4, 52);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.player == null) return "XYZ: -";
        if (decimals.get()) {
            return String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
        }
        int x = MathHelper.floor(mc.player.getX());
        int y = MathHelper.floor(mc.player.getY());
        int z = MathHelper.floor(mc.player.getZ());
        return "XYZ: " + x + " / " + y + " / " + z;
    }
}
