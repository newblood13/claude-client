package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public class DirectionModule extends TextModule {
    private static final String[] NAMES = {"Sud", "Ouest", "Nord", "Est"};

    private final BoolSetting angle = addBool("Afficher l'angle", true);

    public DirectionModule() {
        super("Direction", "Affiche vers où tu regardes", false, 130, 4);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.player == null) return "-";
        float yaw = mc.player.getYaw();
        float a = ((yaw % 360f) + 360f) % 360f;
        int index = ((int) ((a + 45f) / 90f)) % 4;
        if (!angle.get()) return NAMES[index];
        return NAMES[index] + " (" + Math.round(MathHelper.wrapDegrees(yaw)) + ")";
    }
}
