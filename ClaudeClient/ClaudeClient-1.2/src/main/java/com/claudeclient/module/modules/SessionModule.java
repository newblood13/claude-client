package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class SessionModule extends TextModule {
    private final long start = System.currentTimeMillis();

    public SessionModule() {
        super("Temps de jeu", "Durée de ta session", false, 130, 100);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        long s = (System.currentTimeMillis() - start) / 1000L;
        return String.format("%02d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60);
    }
}
