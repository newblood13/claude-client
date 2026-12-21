package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

public class PlayersModule extends TextModule {
    public PlayersModule() {
        super("Joueurs", "Nombre de joueurs connectés", false, 250, 84);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return "Joueurs: -";
        return "Joueurs: " + mc.getNetworkHandler().getPlayerList().size();
    }
}
