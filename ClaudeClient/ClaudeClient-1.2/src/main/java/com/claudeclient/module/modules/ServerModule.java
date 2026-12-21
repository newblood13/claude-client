package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public class ServerModule extends TextModule {
    public ServerModule() {
        super("Serveur", "Affiche l'adresse du serveur", false, 130, 84);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        ServerInfo info = mc.getCurrentServerEntry();
        if (info == null) return "Solo";
        return info.address;
    }
}
