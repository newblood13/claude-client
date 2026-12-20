package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class FpsModule extends TextModule {
    public FpsModule() {
        super("FPS", "Affiche tes images par seconde", 4, 4);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return mc.getCurrentFps() + " FPS";
    }
}
