package com.claudeclient.module.modules;

import com.claudeclient.module.TextModule;
import net.minecraft.client.MinecraftClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateModule extends TextModule {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public DateModule() {
        super("Date", "Affiche la date du jour", false, 250, 68);
    }

    @Override
    protected String getText(MinecraftClient mc) {
        return LocalDate.now().format(FORMAT);
    }
}
