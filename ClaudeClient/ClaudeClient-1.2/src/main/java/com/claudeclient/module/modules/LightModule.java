package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

public class LightModule extends TextModule {
    public LightModule() {
        super("Lumière", "Niveau de lumière à ta position", false, 250, 52);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) return "Lumière: -";
        BlockPos pos = mc.player.getBlockPos();
        int block = mc.world.getLightLevel(LightType.BLOCK, pos);
        int sky = mc.world.getLightLevel(LightType.SKY, pos);
        return "Lumière: bloc " + block + " | ciel " + sky;
    }
}
