package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

import java.util.Locale;

public class SpeedModule extends TextModule {
    private double lastX;
    private double lastZ;
    private boolean hasLast;
    private double speed;

    public SpeedModule() {
        super("Vitesse", "Ta vitesse en blocs par seconde", false, 130, 52);
    }

    @Override
    public void onEnable() {
        hasLast = false;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        double x = mc.player.getX();
        double z = mc.player.getZ();
        if (hasLast) {
            double dx = x - lastX;
            double dz = z - lastZ;
            speed = Math.sqrt(dx * dx + dz * dz) * 20.0;
        }
        lastX = x;
        lastZ = z;
        hasLast = true;
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return String.format(Locale.ROOT, "%.1f blocs/s", speed);
    }
}
