package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class MemoryModule extends TextModule {
    public MemoryModule() {
        super("Mémoire", "Mémoire utilisée par le jeu", false, 130, 36);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
        long max = rt.maxMemory() / (1024 * 1024);
        return "RAM " + used + " / " + max + " Mo";
    }
}
