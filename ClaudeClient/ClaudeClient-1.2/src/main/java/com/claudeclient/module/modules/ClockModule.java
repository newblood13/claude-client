package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import com.claudeclient.setting.BoolSetting;
import net.minecraft.client.MinecraftClient;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClockModule extends TextModule {
    private final BoolSetting h24 = addBool("Format 24h", true);
    private final BoolSetting seconds = addBool("Afficher les secondes", false);

    public ClockModule() {
        super("Horloge", "Affiche l'heure réelle", false, 130, 20);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        String pattern;
        if (h24.get()) pattern = seconds.get() ? "HH:mm:ss" : "HH:mm";
        else pattern = seconds.get() ? "hh:mm:ss a" : "hh:mm a";
        return LocalTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }
}
