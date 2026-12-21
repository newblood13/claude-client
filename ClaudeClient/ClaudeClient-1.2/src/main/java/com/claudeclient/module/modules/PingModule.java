package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

public class PingModule extends TextModule {
    public PingModule() {
        super("Ping", "Affiche ta latence en ms", 4, 36);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        int ping = 0;
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        if (handler != null && mc.player != null) {
            PlayerListEntry entry = handler.getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        return ping + " ms";
    }
}
