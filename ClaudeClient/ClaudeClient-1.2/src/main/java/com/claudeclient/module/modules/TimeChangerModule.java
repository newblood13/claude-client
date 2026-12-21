package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.Module;
import com.claudeclient.setting.ChoiceSetting;
import net.minecraft.client.MinecraftClient;

/** Fige l'heure du jeu côté client (visuel uniquement, le serveur n'est pas touché). */
public class TimeChangerModule extends Module {
    private static final String[] NAMES = {"Jour", "Midi", "Coucher de soleil", "Nuit", "Minuit"};
    private static final long[] TICKS = {1000L, 6000L, 12500L, 13000L, 18000L};

    private final ChoiceSetting time = addChoice("Heure", NAMES, 0);

    public TimeChangerModule() {
        super("Heure du jeu", "Choisis l'heure affichée (visuel seulement)", Category.VISUAL, false, false, 0, 0);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) return;
        mc.world.setTimeOfDay(TICKS[time.getIndex()]);
    }
}
