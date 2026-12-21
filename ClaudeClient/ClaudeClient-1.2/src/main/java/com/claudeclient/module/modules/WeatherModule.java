package com.claudeclient.module.modules;

import com.claudeclient.module.Category;
import com.claudeclient.module.Module;
import com.claudeclient.setting.ChoiceSetting;
import net.minecraft.client.MinecraftClient;

/** Change la météo affichée côté client (visuel seulement, le serveur n'est pas touché). */
public class WeatherModule extends Module {
    private static final String[] NAMES = {"Clair", "Pluie", "Orage"};

    private final ChoiceSetting weather = addChoice("Météo", NAMES, 0);

    public WeatherModule() {
        super("Météo", "Choisis la météo affichée (visuel seulement)", Category.VISUAL, false, false, 0, 0);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) return;
        int w = weather.getIndex();
        mc.world.setRainGradient(w == 0 ? 0f : 1f);
        mc.world.setThunderGradient(w == 2 ? 1f : 0f);
    }

    @Override
    public void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        mc.world.setRainGradient(mc.world.getLevelProperties().isRaining() ? 1f : 0f);
        mc.world.setThunderGradient(mc.world.getLevelProperties().isThundering() ? 1f : 0f);
    }
}
